package com.zu.sudoku

import android.app.Application
import timber.log.Timber

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this

        Timber.plant(Timber.DebugTree())
    }

    companion object {
        private lateinit var instance: App
        val context: Application
            get() = instance
    }
}