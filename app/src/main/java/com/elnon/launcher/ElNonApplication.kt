package com.elnon.launcher

import android.app.ActivityManager
import android.app.Application
import android.content.Context

class ElNonApplication : Application() {
    var isLowRamDevice: Boolean = false
        private set

    override fun onCreate() {
        super.onCreate()
        val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        isLowRamDevice = am?.isLowRamDevice == true
    }
}
