package com.john_halaka.noteTopia

import android.app.Application
import com.john_halaka.noteTopia.di.initKoin
import org.koin.android.ext.koin.androidContext


class NoteTopiaApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@NoteTopiaApplication)
        }
    }
}