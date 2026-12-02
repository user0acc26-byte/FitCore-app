package com.fitcore.companion

import android.app.Application
import com.google.firebase.FirebaseApp

class FitCoreApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
