package com.j0nathan550.lab3.dialogs

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.j0nathan550.lab3.ApiClient
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.Track
import kotlinx.coroutines.launch

class PlayerBottomSheet : BottomSheetDialogFragment() {

    private lateinit var track: Track
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var seekBar: SeekBar
    private lateinit var btnPlay: MaterialButton
    private lateinit var currentTimeText: TextView
    private lateinit var totalTimeText: TextView

    private val seekRunnable = object : Runnable {
        override fun run() {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    val pos = it.currentPosition / 1000
                    seekBar.progress = pos
                    currentTimeText.text = formatTime(pos)
                    handler.postDelayed(this, 500)
                }
            }
        }
    }

    companion object {
        fun newInstance(track: Track): PlayerBottomSheet {
            return PlayerBottomSheet().apply {
                arguments = Bundle().apply {
                    putInt("id", track.id)
                    putString("title", track.title)
                    putString("artist", track.artist)
                    putString("album", track.album)
                    putString("genre", track.genre)
                    putInt("duration", track.duration)
                    putString("file", track.file)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val args = requireArguments()
        track = Track(
            id = args.getInt("id"),
            title = args.getString("title")!!,
            artist = args.getString("artist")!!,
            album = args.getString("album")!!,
            genre = args.getString("genre")!!,
            duration = args.getInt("duration"),
            file = args.getString("file") ?: ""
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.bottom_sheet_player, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.player_title).text = track.title
        view.findViewById<TextView>(R.id.player_artist).text = track.artist
        view.findViewById<TextView>(R.id.player_album).text = track.album

        seekBar = view.findViewById(R.id.player_seekbar)
        btnPlay = view.findViewById(R.id.btn_play_pause)
        currentTimeText = view.findViewById(R.id.player_current_time)
        totalTimeText = view.findViewById(R.id.player_total_time)

        seekBar.max = track.duration
        totalTimeText.text = track.durationFormatted()

        btnPlay.setOnClickListener {
            if (isPlaying) {
                mediaPlayer?.pause()
                isPlaying = false
                btnPlay.text = "▶"
                handler.removeCallbacks(seekRunnable)
            } else {
                if (mediaPlayer == null) {
                    startStream()
                } else {
                    mediaPlayer?.start()
                    isPlaying = true
                    btnPlay.text = "⏸"
                    handler.post(seekRunnable)
                }
            }
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(p * 1000)
                    currentTimeText.text = formatTime(p)
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        view.findViewById<MaterialButton>(R.id.btn_download).setOnClickListener {
            downloadTrack()
        }

        view.findViewById<MaterialButton>(R.id.btn_add_playlist).setOnClickListener {
            if (DataManager.getCurrentUser() == null) {
                Toast.makeText(requireContext(), getString(R.string.login_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            AddToPlaylistBottomSheet.newInstance(track).show(parentFragmentManager, "add_playlist")
        }

        view.findViewById<MaterialButton>(R.id.btn_show_reviews).setOnClickListener {
            ReviewsBottomSheet.newInstance(track).show(parentFragmentManager, "reviews")
        }
    }

    private fun startStream() {
        if (track.file.isEmpty()) {
            Toast.makeText(requireContext(), "Аудіофайл не знайдено", Toast.LENGTH_SHORT).show()
            return
        }
        val url = ApiClient.BASE_URL.trimEnd('/') + track.file
        btnPlay.text = "…"
        btnPlay.isEnabled = false

        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setDataSource(url)
            mp.setOnPreparedListener { player ->
                btnPlay.isEnabled = true
                isPlaying = true
                btnPlay.text = "⏸"
                seekBar.max = player.duration / 1000
                totalTimeText.text = formatTime(player.duration / 1000)
                player.start()
                handler.post(seekRunnable)
                viewLifecycleOwner.lifecycleScope.launch {
                    DataManager.logEvent("play", track.id, track.title)
                }
            }
            mp.setOnCompletionListener {
                isPlaying = false
                btnPlay.text = "▶"
                btnPlay.isEnabled = true
                handler.removeCallbacks(seekRunnable)
                seekBar.progress = 0
                currentTimeText.text = formatTime(0)
            }
            mp.setOnErrorListener { _, what, extra ->
                btnPlay.isEnabled = true
                btnPlay.text = "▶"
                Toast.makeText(requireContext(), "Помилка відтворення ($what/$extra)\n$url", Toast.LENGTH_LONG).show()
                true
            }
            mp.prepareAsync()
            mediaPlayer = mp
        } catch (e: Exception) {
            btnPlay.isEnabled = true
            btnPlay.text = "▶"
            Toast.makeText(requireContext(), "Помилка: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun downloadTrack() {
        if (track.file.isEmpty()) {
            Toast.makeText(requireContext(), "Аудіофайл не знайдено", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            @Suppress("DEPRECATION")
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 100)
            return
        }
        startDownload()
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        if (requestCode == 100 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startDownload()
        } else {
            Toast.makeText(requireContext(), "Дозвіл відхилено", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startDownload() {
        val url = ApiClient.BASE_URL.trimEnd('/') + track.file
        val fileName = "${track.artist} - ${track.title}.mp3"
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(track.title)
            .setDescription(track.artist)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        val dm = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
        Toast.makeText(requireContext(), "Завантажується: $fileName", Toast.LENGTH_SHORT).show()
        viewLifecycleOwner.lifecycleScope.launch {
            DataManager.logEvent("download", track.id, track.title)
        }
    }

    override fun onDestroyView() {
        handler.removeCallbacks(seekRunnable)
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroyView()
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "$m:${s.toString().padStart(2, '0')}"
    }
}
