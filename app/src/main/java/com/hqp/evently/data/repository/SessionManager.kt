package com.hqp.evently.data.repository

import android.content.Context
import com.hqp.evently.data.model.Role

/** Stores only the authenticated user's id and role — never credentials. */
class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val currentUserId: Long?
        get() = if (prefs.contains(KEY_USER_ID)) prefs.getLong(KEY_USER_ID, -1L) else null

    val currentRole: Role?
        get() = prefs.getString(KEY_ROLE, null)?.let(Role::from)

    fun save(userId: Long, role: Role) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_ROLE, role.name)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "evently_session"
        const val KEY_USER_ID = "user_id"
        const val KEY_ROLE = "role"
    }
}
