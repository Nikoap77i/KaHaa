package com.example.kahaa

import android.app.Application
import com.example.kahaa.di.AppContainer

class KaHaaApplication : Application() {
    val appContainer: AppContainer by lazy { AppContainer() }
}
