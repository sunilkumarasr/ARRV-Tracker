package com.arrv.arrvtracker.Activitys

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.arrv.arrvtracker.databinding.ActivityChangePasswordBinding

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChangePasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupInsets()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnChangePassword.setOnClickListener {
            validateAndSubmit()
        }

        binding.edtConfirmPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                validateAndSubmit()
                true
            } else {
                false
            }
        }
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            val keyboard = insets.getInsets(
                WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, keyboard.bottom)
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun validateAndSubmit() {
        binding.tilCurrentPassword.error = null
        binding.tilNewPassword.error = null
        binding.tilConfirmPassword.error = null

        // Do not trim passwords: spaces may be intentional.
        val currentPassword =
            binding.edtCurrentPassword.text?.toString().orEmpty()

        val newPassword =
            binding.edtNewPassword.text?.toString().orEmpty()

        val confirmPassword =
            binding.edtConfirmPassword.text?.toString().orEmpty()

        when {
            currentPassword.isEmpty() -> {
                binding.tilCurrentPassword.error =
                    "Enter your current password"

                binding.edtCurrentPassword.requestFocus()
            }

            newPassword.isBlank() -> {
                binding.tilNewPassword.error =
                    "Enter a new password"

                binding.edtNewPassword.requestFocus()
            }

            newPassword.length < 8 -> {
                binding.tilNewPassword.error =
                    "Use at least 8 characters"

                binding.edtNewPassword.requestFocus()
            }

            newPassword == currentPassword -> {
                binding.tilNewPassword.error =
                    "Choose a different password"

                binding.edtNewPassword.requestFocus()
            }

            confirmPassword.isEmpty() -> {
                binding.tilConfirmPassword.error =
                    "Confirm your new password"

                binding.edtConfirmPassword.requestFocus()
            }

            newPassword != confirmPassword -> {
                binding.tilConfirmPassword.error =
                    "Passwords do not match"

                binding.edtConfirmPassword.requestFocus()
            }

            else -> {
                WindowCompat.getInsetsController(
                    window,
                    binding.root
                ).hide(WindowInsetsCompat.Type.ime())

                binding.root.clearFocus()

                changePassword(
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
            }
        }
    }

    private fun changePassword(
        currentPassword: String,
        newPassword: String
    ) {
        // Connect your authenticated change-password API here.
        // The server must verify the current password.
        // Match the validation above to your server's password policy.

        Toast.makeText(
            this,
            "Validation passed. Connect your change-password API.",
            Toast.LENGTH_LONG
        ).show()
    }
}