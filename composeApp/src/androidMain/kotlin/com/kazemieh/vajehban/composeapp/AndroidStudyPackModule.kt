package com.kazemieh.vajehban.composeapp

import android.content.Context
import com.kazemieh.vajehban.data.studyPackUpdateModule
import java.io.File
import java.util.Properties

fun androidStudyPackUpdates(context: Context, appVersion: Int): org.koin.core.module.Module? {
    val config = Properties()
    try {
        context.assets.open("study-pack.properties").use(config::load)
    } catch (_: java.io.IOException) {
        return null
    }
    val releaseRoot = config.getProperty("releaseRoot") ?: return null
    val publisherKey = config.getProperty("publisherKey") ?: return null
    return studyPackUpdateModule(File(context.filesDir, "study-packs"), releaseRoot, publisherKey, appVersion)
}
