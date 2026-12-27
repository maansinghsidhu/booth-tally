package com.northfield.boothtally

import android.app.Application
import com.google.firebase.FirebaseApp

class BoothTallyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
