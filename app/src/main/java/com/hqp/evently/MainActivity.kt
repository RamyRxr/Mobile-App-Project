package com.hqp.evently

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.hqp.evently.ui.MessageBus
import com.hqp.evently.ui.auth.SessionViewModel
import com.hqp.evently.ui.navigation.EventlyApp
import com.hqp.evently.ui.theme.EventlyTheme
import com.hqp.evently.ui.rememberViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventlyTheme {
                val messageBus = remember { MessageBus() }
                val session = rememberViewModel {
                    SessionViewModel(applicationContext as Application, messageBus)
                }
                EventlyApp(session = session, messageBus = messageBus)
            }
        }
    }
}
