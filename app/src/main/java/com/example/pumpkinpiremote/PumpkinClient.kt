package com.example.pumpkinpiremote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Fire-and-forget TCP client matching RemoteRPi `PumpkinPi/client.py`:
 * connect, send one UTF-8 command, close. No response is expected.
 */
object PumpkinClient {
    private const val TIMEOUT_MS = 2_000

    suspend fun send(host: String, port: Int, command: String) {
        withContext(Dispatchers.IO) {
            Socket().use { socket ->
                socket.soTimeout = TIMEOUT_MS
                socket.connect(InetSocketAddress(host.trim(), port), TIMEOUT_MS)
                val bytes = command.toByteArray(Charsets.UTF_8)
                socket.getOutputStream().write(bytes)
                socket.getOutputStream().flush()
            }
        }
    }
}
