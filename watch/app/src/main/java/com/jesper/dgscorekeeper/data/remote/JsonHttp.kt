package com.jesper.dgscorekeeper.data.remote

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal suspend fun <T> postJson(
    apiBaseUrl: String,
    path: String,
    body: JSONObject,
    readResponse: (HttpURLConnection) -> T,
): T = withContext(Dispatchers.IO) {
    val connection = URL("${apiBaseUrl.trimEnd('/')}$path").openConnection() as? HttpURLConnection
        ?: throw IOException("The backend URL must use HTTP or HTTPS")
    try {
        connection.requestMethod = "POST"
        connection.instanceFollowRedirects = false
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        readResponse(connection)
    } finally {
        connection.disconnect()
    }
}
