package com.kazemieh.vajehban

import android.app.Application
import com.kazemieh.vajehban.composeapp.androidStudyPackUpdates
import com.kazemieh.vajehban.composeapp.initKoin
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.setResourceReaderAndroidContext
import org.koin.android.ext.koin.androidContext

class VajehbanApplication : Application() {
    @OptIn(ExperimentalResourceApi::class)
    override fun onCreate() {
        super.onCreate()
        setResourceReaderAndroidContext(applicationContext)
        initKoin(studyPackUpdates = androidStudyPackUpdates(this, BuildConfig.VERSION_CODE)) {
            androidContext(this@VajehbanApplication)
        }
    }
}
