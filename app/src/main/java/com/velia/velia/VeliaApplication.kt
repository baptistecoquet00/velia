package com.velia.velia

import android.app.Application
import com.velia.velia.core.di.AppContainer

class VeliaApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
