package com.example.pumpkinpiremote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

/**
 * TCP client matching RemoteRPi `PumpkinPi/server.py`: each request uses one
 * connection; monitor reads the active LED paths before the server closes it.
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

    suspend fun monitor(host: String, port: Int): Set<String> =
        withContext(Dispatchers.IO) {
            Socket().use { socket ->
                socket.soTimeout = TIMEOUT_MS
                socket.connect(InetSocketAddress(host.trim(), port), TIMEOUT_MS)
                socket.getOutputStream().write("monitor".toByteArray(Charsets.UTF_8))
                socket.getOutputStream().flush()
                val response = socket.getInputStream()
                    .bufferedReader(Charsets.UTF_8)
                    .readText()
                parseMonitorResponse(response)
            }
        }
}

internal fun parseMonitorResponse(response: String): Set<String> {
    val body = response.trim()
    if (body == "none") return emptySet()
    if (body.isEmpty()) throw IOException("The server returned an empty monitor response")

    val activeIds = body.split('\n').map(String::trim)
    if (activeIds.any(String::isEmpty)) {
        throw IOException("The server returned an invalid monitor response")
    }
    val unknownIds = activeIds.filter { PumpkinLeds.byId(it) == null }
    if (unknownIds.isNotEmpty()) {
        throw IOException("The server returned unknown LED IDs: ${unknownIds.joinToString()}")
    }
    return activeIds.toSet()
}
