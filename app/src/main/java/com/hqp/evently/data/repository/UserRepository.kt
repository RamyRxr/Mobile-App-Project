package com.hqp.evently.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.hqp.evently.data.db.DatabaseContract.UserTable
import com.hqp.evently.data.db.EventlyDbHelper
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.util.PasswordHasher
import com.hqp.evently.util.Validators

/** Lets forms attach the message to the e-mail field instead of a generic Snackbar. */
class EmailAlreadyUsedException : IllegalStateException("Cette adresse e-mail est déjà utilisée")

class UserRepository(
    private val dbHelper: EventlyDbHelper,
    private val session: SessionManager
) {
    fun currentUser(): User? {
        val id = session.currentUserId ?: return null
        return getById(id).also { if (it == null) session.clear() }
    }

    fun getById(id: Long): User? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ${UserTable.ID}, ${UserTable.FULL_NAME}, ${UserTable.EMAIL}, ${UserTable.PHONE}, " +
                "${UserTable.ROLE}, ${UserTable.CREATED_AT} FROM ${UserTable.NAME} WHERE ${UserTable.ID} = ?",
            arrayOf(id.toString())
        )
        return cursor.use { if (it.moveToFirst()) it.toUser() else null }
    }

    fun getAllUsers(): List<User> {
        val cursor = dbHelper.readableDatabase.rawQuery(
            "SELECT ${UserTable.ID}, ${UserTable.FULL_NAME}, ${UserTable.EMAIL}, ${UserTable.PHONE}, " +
                "${UserTable.ROLE}, ${UserTable.CREATED_AT} FROM ${UserTable.NAME} ORDER BY ${UserTable.FULL_NAME} COLLATE NOCASE",
            null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(it.toUser()) } }
    }

    fun register(fullName: String, email: String, phone: String, password: String, role: Role): Result<User> {
        // Public registration cannot grant admin privileges.
        if (role == Role.ADMIN) return Result.failure(IllegalArgumentException("Rôle non autorisé à l'inscription"))

        val errors = Validators.validateRegistration(fullName, email, phone, password, password)
        if (errors.isNotEmpty()) return Result.failure(IllegalArgumentException(errors.values.first()))

        val hash = PasswordHasher.hash(password)
        val values = android.content.ContentValues().apply {
            put(UserTable.FULL_NAME, fullName.trim())
            put(UserTable.EMAIL, email.trim())
            put(UserTable.PHONE, phone.trim())
            put(UserTable.PASSWORD_HASH, hash.value)
            put(UserTable.PASSWORD_SALT, hash.salt)
            put(UserTable.ROLE, role.name)
            put(UserTable.CREATED_AT, System.currentTimeMillis())
        }
        return runCatching {
            val id = dbHelper.writableDatabase.insertOrThrow(UserTable.NAME, null, values)
            getById(id) ?: error("Impossible de charger le compte créé")
        }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { error ->
                if (error is SQLiteConstraintException) {
                    Result.failure(EmailAlreadyUsedException())
                } else {
                    Result.failure(error)
                }
            }
        )
    }

    fun login(email: String, password: String): Result<User> {
        val errors = Validators.validateLogin(email, password)
        if (errors.isNotEmpty()) return Result.failure(IllegalArgumentException(errors.values.first()))

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ${UserTable.ID}, ${UserTable.PASSWORD_HASH}, ${UserTable.PASSWORD_SALT} " +
                "FROM ${UserTable.NAME} WHERE ${UserTable.EMAIL} = ? COLLATE NOCASE",
            arrayOf(email.trim())
        )
        val credentials = cursor.use {
            if (it.moveToFirst()) {
                Triple(
                    it.getLong(it.getColumnIndexOrThrow(UserTable.ID)),
                    it.getString(it.getColumnIndexOrThrow(UserTable.PASSWORD_HASH)),
                    it.getString(it.getColumnIndexOrThrow(UserTable.PASSWORD_SALT))
                )
            } else null
        } ?: return Result.failure(IllegalArgumentException("E-mail ou mot de passe incorrect"))

        if (!PasswordHasher.verify(password, credentials.second, credentials.third)) {
            return Result.failure(IllegalArgumentException("E-mail ou mot de passe incorrect"))
        }
        val user = getById(credentials.first) ?: return Result.failure(IllegalStateException("Compte introuvable"))
        session.save(user.id, user.role)
        return Result.success(user)
    }

    fun logout() = session.clear()

    fun updateProfile(userId: Long, fullName: String, email: String, phone: String): Result<User> {
        val errors = Validators.validateProfile(fullName, email, phone)
        if (errors.isNotEmpty()) return Result.failure(IllegalArgumentException(errors.values.first()))
        if (session.currentUserId != userId) return Result.failure(SecurityException("Session invalide"))

        val db = dbHelper.writableDatabase
        return runCatching {
            val owner = db.rawQuery(
                "SELECT ${UserTable.ID} FROM ${UserTable.NAME} WHERE ${UserTable.EMAIL} = ? COLLATE NOCASE AND ${UserTable.ID} != ?",
                arrayOf(email.trim(), userId.toString())
            ).use { it.moveToFirst() }
            if (owner) throw EmailAlreadyUsedException()

            val values = android.content.ContentValues().apply {
                put(UserTable.FULL_NAME, fullName.trim())
                put(UserTable.EMAIL, email.trim())
                put(UserTable.PHONE, phone.trim())
            }
            val rows = db.update(UserTable.NAME, values, "${UserTable.ID} = ?", arrayOf(userId.toString()))
            if (rows == 0) throw IllegalStateException("Utilisateur introuvable")
            getById(userId) ?: error("Impossible de charger le profil")
        }
    }

    fun changePassword(userId: Long, currentPassword: String, newPassword: String): Result<Unit> {
        val errors = Validators.validatePasswordChange(currentPassword, newPassword, newPassword)
        if (errors.isNotEmpty()) return Result.failure(IllegalArgumentException(errors.values.first()))
        if (session.currentUserId != userId) return Result.failure(SecurityException("Session invalide"))

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ${UserTable.PASSWORD_HASH}, ${UserTable.PASSWORD_SALT} FROM ${UserTable.NAME} WHERE ${UserTable.ID} = ?",
            arrayOf(userId.toString())
        )
        val stored = cursor.use {
            if (it.moveToFirst()) {
                it.getString(it.getColumnIndexOrThrow(UserTable.PASSWORD_HASH)) to
                    it.getString(it.getColumnIndexOrThrow(UserTable.PASSWORD_SALT))
            } else null
        } ?: return Result.failure(IllegalStateException("Utilisateur introuvable"))

        if (!PasswordHasher.verify(currentPassword, stored.first, stored.second)) {
            return Result.failure(IllegalArgumentException("Le mot de passe actuel est incorrect"))
        }
        val newHash = PasswordHasher.hash(newPassword)
        val values = android.content.ContentValues().apply {
            put(UserTable.PASSWORD_HASH, newHash.value)
            put(UserTable.PASSWORD_SALT, newHash.salt)
        }
        val rows = dbHelper.writableDatabase.update(
            UserTable.NAME, values, "${UserTable.ID} = ?", arrayOf(userId.toString())
        )
        return if (rows > 0) Result.success(Unit) else Result.failure(IllegalStateException("Mise à jour impossible"))
    }

    fun deleteAccount(userId: Long): Result<Unit> {
        if (session.currentUserId != userId) return Result.failure(SecurityException("Session invalide"))
        return deleteUserInternal(userId, clearSession = true)
    }

    fun updateUserRole(actorId: Long, targetId: Long, newRole: Role): Result<Unit> {
        if (getById(actorId)?.role != Role.ADMIN) {
            return Result.failure(SecurityException("Action réservée à l'administrateur"))
        }
        val target = getById(targetId) ?: return Result.failure(IllegalStateException("Utilisateur introuvable"))
        if (target.role == Role.ADMIN && newRole != Role.ADMIN && countAdmins() <= 1) {
            return Result.failure(IllegalStateException("Le dernier administrateur ne peut pas être rétrogradé"))
        }
        val values = android.content.ContentValues().apply { put(UserTable.ROLE, newRole.name) }
        dbHelper.writableDatabase.update(UserTable.NAME, values, "${UserTable.ID} = ?", arrayOf(targetId.toString()))
        return Result.success(Unit)
    }

    fun deleteUser(actorId: Long, targetId: Long): Result<Unit> {
        if (getById(actorId)?.role != Role.ADMIN) {
            return Result.failure(SecurityException("Action réservée à l'administrateur"))
        }
        return deleteUserInternal(targetId, clearSession = false)
    }

    private fun deleteUserInternal(userId: Long, clearSession: Boolean): Result<Unit> {
        val user = getById(userId) ?: return Result.failure(IllegalStateException("Utilisateur introuvable"))
        if (user.role == Role.ADMIN && countAdmins() <= 1) {
            return Result.failure(IllegalStateException("Le dernier administrateur ne peut pas être supprimé"))
        }
        val db = dbHelper.writableDatabase
        return runCatching {
            db.beginTransaction()
            try {
                db.execSQL(
                    "DELETE FROM bookings WHERE event_id IN (SELECT id FROM events WHERE organizer_id = ?) OR user_id = ?",
                    arrayOf(userId.toString(), userId.toString())
                )
                db.execSQL("DELETE FROM events WHERE organizer_id = ?", arrayOf(userId.toString()))
                db.delete(UserTable.NAME, "${UserTable.ID} = ?", arrayOf(userId.toString()))
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            if (clearSession) session.clear()
        }
    }

    private fun countAdmins(): Int {
        val cursor = dbHelper.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${UserTable.NAME} WHERE ${UserTable.ROLE} = 'ADMIN'", null
        )
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }

    private fun android.database.Cursor.toUser(): User = User(
        id = getLong(getColumnIndexOrThrow(UserTable.ID)),
        fullName = getString(getColumnIndexOrThrow(UserTable.FULL_NAME)),
        email = getString(getColumnIndexOrThrow(UserTable.EMAIL)),
        phone = getString(getColumnIndexOrThrow(UserTable.PHONE)),
        role = Role.from(getString(getColumnIndexOrThrow(UserTable.ROLE))),
        createdAtMillis = getLong(getColumnIndexOrThrow(UserTable.CREATED_AT))
    )
}
