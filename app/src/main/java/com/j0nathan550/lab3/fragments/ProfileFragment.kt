package com.j0nathan550.lab3.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.User
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var profileView: LinearLayout
    private lateinit var editView: LinearLayout
    private lateinit var authView: LinearLayout
    private lateinit var btnAdminPanel: com.google.android.material.button.MaterialButton

    private lateinit var profileUsername: TextView
    private lateinit var profileEmail: TextView
    private lateinit var profileBio: TextView
    private lateinit var profileMessage: TextView

    private lateinit var editUsername: EditText
    private lateinit var editBio: EditText

    private lateinit var authTabs: TabLayout
    private lateinit var authUsername: EditText
    private lateinit var authEmail: EditText
    private lateinit var authPassword: EditText
    private lateinit var btnAuthAction: MaterialButton
    private lateinit var authMessage: TextView

    private var isLoginMode = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        btnAdminPanel = view.findViewById(R.id.btn_admin_panel)
        btnAdminPanel.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AdminFragment())
                .addToBackStack("admin")
                .commit()
        }

        profileView = view.findViewById(R.id.profile_view)
        editView = view.findViewById(R.id.edit_view)
        authView = view.findViewById(R.id.auth_view)

        profileUsername = view.findViewById(R.id.profile_username)
        profileEmail = view.findViewById(R.id.profile_email)
        profileBio = view.findViewById(R.id.profile_bio)
        profileMessage = view.findViewById(R.id.profile_message)

        editUsername = view.findViewById(R.id.edit_username)
        editBio = view.findViewById(R.id.edit_bio)

        authTabs = view.findViewById(R.id.auth_tabs)
        authUsername = view.findViewById(R.id.auth_username)
        authEmail = view.findViewById(R.id.auth_email)
        authPassword = view.findViewById(R.id.auth_password)
        btnAuthAction = view.findViewById(R.id.btn_auth_action)
        authMessage = view.findViewById(R.id.auth_message)

        setupAuthTabs()
        setupButtons(view)

        val user = DataManager.getCurrentUser()
        if (user != null) showProfile(user) else showAuth()
    }

    private fun setupAuthTabs() {
        authTabs.addTab(authTabs.newTab().setText(getString(R.string.tab_login)))
        authTabs.addTab(authTabs.newTab().setText(getString(R.string.tab_register)))

        authTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                isLoginMode = tab.position == 0
                authUsername.visibility = if (isLoginMode) View.GONE else View.VISIBLE
                btnAuthAction.text = if (isLoginMode) getString(R.string.btn_login) else getString(R.string.btn_register)
                authMessage.visibility = View.GONE
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    private fun setupButtons(view: View) {
        btnAuthAction.setOnClickListener {
            val email = authEmail.text.toString().trim()
            val password = authPassword.text.toString()
            if (email.isEmpty() || password.isEmpty()) {
                showAuthMessage(getString(R.string.error_fields_required))
                return@setOnClickListener
            }
            viewLifecycleOwner.lifecycleScope.launch {
                if (isLoginMode) {
                    doLogin(email, password)
                } else {
                    val username = authUsername.text.toString().trim()
                    if (username.isEmpty()) { showAuthMessage(getString(R.string.error_fields_required)); return@launch }
                    doRegister(username, email, password)
                }
            }
        }

        view.findViewById<MaterialButton>(R.id.btn_edit_profile).setOnClickListener {
            val user = DataManager.getCurrentUser() ?: return@setOnClickListener
            editUsername.setText(user.username)
            editBio.setText(user.bio)
            showEdit()
        }

        view.findViewById<MaterialButton>(R.id.btn_logout).setOnClickListener {
            DataManager.saveCurrentUser(null)
            showAuth()
        }

        view.findViewById<MaterialButton>(R.id.btn_save_profile).setOnClickListener {
            val user = DataManager.getCurrentUser() ?: return@setOnClickListener
            val name = editUsername.text.toString().trim().ifEmpty { user.username }
            val bio = editBio.text.toString().trim()
            viewLifecycleOwner.lifecycleScope.launch {
                DataManager.updateUser(user.id, name, bio)
                    .onSuccess { updated ->
                        showProfileMessage(getString(R.string.profile_saved))
                        showProfile(updated)
                    }
                    .onFailure {
                        showProfileMessage("Помилка збереження профілю")
                    }
            }
        }

        view.findViewById<MaterialButton>(R.id.btn_cancel_edit).setOnClickListener {
            DataManager.getCurrentUser()?.let { showProfile(it) }
        }
    }

    private suspend fun doLogin(email: String, password: String) {
        DataManager.loginUser(email, password)
            .onSuccess { user ->
                DataManager.saveCurrentUser(user)
                showProfile(user)
            }
            .onFailure {
                showAuthMessage(getString(R.string.error_wrong_credentials))
            }
    }

    private suspend fun doRegister(username: String, email: String, password: String) {
        DataManager.registerUser(username, email, password)
            .onSuccess {
                showAuthMessage(getString(R.string.register_success))
                authTabs.selectTab(authTabs.getTabAt(0))
            }
            .onFailure {
                showAuthMessage(getString(R.string.error_user_exists))
            }
    }

    private fun showProfile(user: User) {
        authView.visibility = View.GONE
        editView.visibility = View.GONE
        profileView.visibility = View.VISIBLE
        profileUsername.text = user.username
        profileEmail.text = user.email
        profileBio.text = user.bio.ifEmpty { getString(R.string.no_bio) }
        btnAdminPanel.visibility = if (user.isAdmin) View.VISIBLE else View.GONE
    }

    private fun showEdit() {
        authView.visibility = View.GONE
        profileView.visibility = View.GONE
        editView.visibility = View.VISIBLE
    }

    private fun showAuth() {
        profileView.visibility = View.GONE
        editView.visibility = View.GONE
        authView.visibility = View.VISIBLE
        isLoginMode = true
        authTabs.selectTab(authTabs.getTabAt(0))
        authUsername.visibility = View.GONE
        authEmail.setText("")
        authPassword.setText("")
        authMessage.visibility = View.GONE
    }

    private fun showAuthMessage(msg: String) {
        authMessage.text = msg
        authMessage.visibility = View.VISIBLE
    }

    private fun showProfileMessage(msg: String) {
        profileMessage.text = msg
        profileMessage.visibility = View.VISIBLE
    }
}
