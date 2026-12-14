package com.termux.zerocore.workstation

import android.app.Application
import android.os.Handler
import android.os.Looper
import com.example.xh_lib.utils.UUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.net.Socket

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [28])
class ZtWorkstationHttpServerTest {

    private val context get() = RuntimeEnvironment.getApplication()
    private lateinit var server: ZtWorkstationHttpServer

    @Before
    fun setUp() {
        UUtils.initUUtils(context, Handler(Looper.getMainLooper()))
        server = ZtWorkstationHttpServer(context, 0)
        server.start(5000, true)
    }

    @After
    fun tearDown() {
        server.stop()
        ZtWorkstationAuth.clearSessions()
    }

    // Raw socket: HttpURLConnection refuses to set Origin and Connection.
    private fun send(method: String, path: String, headers: Map<String, String> = emptyMap(), body: String = ""): String =
        Socket("127.0.0.1", server.listeningPort).use { socket ->
            socket.soTimeout = 5000
            val all = mapOf("Host" to "phone:19999", "Connection" to "close", "Content-Length" to "${body.length}") + headers
            val head = all.entries.joinToString("") { "${it.key}: ${it.value}\r\n" }
            socket.getOutputStream().write("$method $path HTTP/1.1\r\n$head\r\n$body".toByteArray())
            socket.shutdownOutput() // so keep-alive connections end after one response
            socket.getInputStream().bufferedReader().readText()
        }

    private fun status(response: String) = response.split(" ")[1].toInt()

    private fun login(password: String, headers: Map<String, String> = emptyMap()) =
        send("POST", "/api/login", mapOf("Content-Type" to "application/json") + headers, "{\"password\":\"$password\"}")

    private fun cookie(response: String) =
        Regex("Set-Cookie: (zt_session=[0-9a-f]+)", RegexOption.IGNORE_CASE).find(response)!!.groupValues[1]

    @Test
    fun apiNeedsLogin() {
        assertEquals(401, status(send("GET", "/api/settings/zt")))
        assertEquals(401, status(send("GET", "/api/sms/threads")))
        assertEquals(401, status(send("GET", "/ws/terminal", mapOf("Upgrade" to "websocket", "Connection" to "Upgrade"))))
        assertTrue(send("GET", "/").contains("id=\"login\""))
    }

    @Test
    fun wrongPasswordIsRefused() {
        val response = login("wrong")
        assertEquals(401, status(response))
        assertFalse(response.contains("Set-Cookie", ignoreCase = true))
    }

    @Test
    fun loginGivesWorkingSessionUntilReset() {
        val session = mapOf("Cookie" to cookie(login(ZtWorkstationAuth.getPassword(context))))
        val response = send("GET", "/api/settings/zt", session)
        assertEquals(200, status(response))
        assertFalse(response.contains("Access-Control-Allow-Origin", ignoreCase = true))
        ZtWorkstationAuth.resetPassword(context)
        assertEquals(401, status(send("GET", "/api/settings/zt", session)))
    }

    @Test
    fun crossOriginIsRefusedEvenWithSession() {
        val session = cookie(login(ZtWorkstationAuth.getPassword(context), mapOf("Origin" to "http://phone:19999")))
        assertEquals(403, status(send("GET", "/api/settings/zt", mapOf("Cookie" to session, "Origin" to "http://evil.example"))))
        assertEquals(200, status(send("GET", "/api/settings/zt", mapOf("Cookie" to session, "Origin" to "http://phone:19999"))))
    }

    @Test
    fun disabledTerminalIsForbiddenNotACrash() {
        val session = cookie(login(ZtWorkstationAuth.getPassword(context)))
        val response = send(
            "GET", "/ws/terminal",
            mapOf(
                "Cookie" to session, "Upgrade" to "websocket", "Connection" to "Upgrade",
                "Sec-WebSocket-Version" to "13", "Sec-WebSocket-Key" to "dGhlIHNhbXBsZSBub25jZQ=="
            )
        )
        assertEquals(403, status(response))
    }

    @Test
    fun unknownTokenIsNotASession() {
        assertFalse(ZtWorkstationAuth.isValidSession(null))
        assertFalse(ZtWorkstationAuth.isValidSession("abc"))
        assertNull(ZtWorkstationAuth.login(context, ""))
    }
}
