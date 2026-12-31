package com.hqp.evently

import android.content.Context
import com.hqp.evently.data.db.EventlyDbHelper
import com.hqp.evently.data.repository.BookingRepository
import com.hqp.evently.data.repository.EventRepository
import com.hqp.evently.data.repository.SessionManager
import com.hqp.evently.data.repository.SettingsManager
import com.hqp.evently.data.repository.UserRepository
import com.hqp.evently.ui.MessageBus

/** Manual dependency container: data layer is created once and shared by all ViewModels. */
class AppContainer(context: Context) {
    val dbHelper = EventlyDbHelper(context)
    val sessionManager = SessionManager(context)
    val settingsManager = SettingsManager(context)

    /** Application-scoped so messages still reach the UI after a rotation. */
    val messageBus = MessageBus()
    val userRepository = UserRepository(dbHelper, sessionManager)
    val eventRepository = EventRepository(dbHelper)
    val bookingRepository = BookingRepository(dbHelper)
}
