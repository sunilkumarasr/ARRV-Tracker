package com.arrv.arrvtracker.Utils

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class ArrvTrackerApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val app = FirebaseApp.initializeApp(this)

        Log.d(
            "FirebaseCheck",
            "Firebase initialized: ${app != null}"
        )
    }
}