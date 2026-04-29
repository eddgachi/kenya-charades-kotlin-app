package com.kenyancharades

import android.app.Application
import com.kenyancharades.data.local.WordSeed
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class KenyanCharadesApp : Application() {
    @Inject
    lateinit var wordSeed: WordSeed

    override fun onCreate() {
        super.onCreate()
        // Launch async seeding
        CoroutineScope(Dispatchers.IO).launch {
            wordSeed.seedIfNeeded()
        }
    }
}