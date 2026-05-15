package com.fitscan.app

import android.app.Application
import com.google.firebase.FirebaseApp

class FitScanApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
