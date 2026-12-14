package com.termux.zerocore.workstation

import android.content.Context
import com.termux.zerocore.utils.RandomPassword
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

/** Login password and browser sessions for the web workstation. */
object ZtWorkstationAuth {

    private const val PREFS = "zt_workstation_auth"
    private const val KEY_PASSWORD = "password"

    // Sessions live in memory only, so they end with the process or the service.
    private val sessions: MutableSet<String> = ConcurrentHashMap.newKeySet()

    @Synchronized
    fun getPassword(context: Context): String =
        prefs(context).getString(KEY_PASSWORD, null) ?: storeNewPassword(context)

    /** Replaces the password and signs out every browser. */
    @Synchronized
    fun resetPassword(context: Context): String {
        val password = storeNewPassword(context)
        clearSessions()
        return password
    }

    /** Returns a new session token, or null if the password is wrong. */
    @Synchronized
    fun login(context: Context, password: String): String? {
        val matches = MessageDigest.isEqual(
            password.trim().toByteArray(),
            getPassword(context).toByteArray()
        )
        if (!matches) return null
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        return bytes.joinToString("") { "%02x".format(it) }.also { sessions.add(it) }
    }

    fun isValidSession(token: String?): Boolean = token != null && sessions.contains(token)

    fun clearSessions() = sessions.clear()

    /** Browsers send Origin on cross-site requests and WebSockets; other clients may omit it. */
    fun isSameOrigin(origin: String?, host: String?): Boolean =
        origin == null || (host != null && origin.substringAfter("://", "").equals(host, ignoreCase = true))

    private fun storeNewPassword(context: Context): String =
        RandomPassword.generate().also {
            prefs(context).edit().putString(KEY_PASSWORD, it).apply()
        }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
