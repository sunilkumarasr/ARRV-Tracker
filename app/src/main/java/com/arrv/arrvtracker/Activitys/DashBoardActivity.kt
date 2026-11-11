package com.arrv.arrvtracker.Activitys

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.arrv.arrvtracker.Fragments.PaymentRequestFragment
import com.arrv.arrvtracker.Fragments.PunchFragment
import com.arrv.arrvtracker.Fragments.ProfileFragment
import com.arrv.arrvtracker.Fragments.AttendanceFragment
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.Utils.Preferences
import com.arrv.arrvtracker.databinding.ActivityDashBoardBinding

class DashBoardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashBoardBinding
    private var exitConfirmation: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashBoardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)


        Preferences.saveStringValue(
            applicationContext,
            Preferences.LOGINCHECK,
            "Login"
        )

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_punch -> {
                    loadFragment(PunchFragment())
                    true
                }

                R.id.nav_attendance -> {
                    loadFragment(AttendanceFragment())
                    true
                }

                R.id.nav_Payment_Request -> {
                    loadFragment(PaymentRequestFragment())
                    true
                }

                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }

        // Preserve the restored fragment after activity recreation.
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_punch
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    exitDialog()
                }
            }
        )
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun exitDialog() {
        if (exitConfirmation?.isShowing == true) return

        exitConfirmation = AlertDialog.Builder(this)
            .setTitle("Exit")
            .setMessage("Are you sure you want to exit this app?")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finishAffinity()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        exitConfirmation?.show()
    }

    override fun onDestroy() {
        exitConfirmation?.dismiss()
        exitConfirmation = null
        super.onDestroy()
    }
}