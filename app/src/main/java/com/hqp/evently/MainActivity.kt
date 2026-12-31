package com.hqp.evently

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hqp.evently.data.repository.ThemeMode
import com.hqp.evently.ui.auth.SessionViewModel
import com.hqp.evently.ui.navigation.EventlyApp
import com.hqp.evently.ui.rememberViewModel
import com.hqp.evently.ui.theme.EventlyTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    /** The interface is French only, so system widgets (date picker…) must follow whatever the phone language. */
    override fun attachBaseContext(newBase: Context) {
        val config = Configuration(newBase.resources.configuration).apply { setLocale(Locale.FRENCH) }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as EventlyApplication).container
        setContent {
            val themeMode by container.settingsManager.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            EventlyTheme(darkTheme = darkTheme) {
                val session = rememberViewModel {
                    SessionViewModel(applicationContext as Application, container.messageBus)
                }
                EventlyApp(session = session, messageBus = container.messageBus)
            }
        }
    }
}
