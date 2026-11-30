package com.jesper.dgscorekeeper.data.remote

import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal data class RoundUploadHole(val number: Int, val par: Int, val strokes: Int)

internal data class RoundUploadRequest(
    val username: String,
    val courseName: String,
    val holes: List<RoundUploadHole>,
)

internal data class RoundUploadResult(val statusCode: Int) {
    val saved: Boolean get() = statusCode == HttpURLConnection.HTTP_CREATED
}

internal suspend fun uploadTestRound(
    apiBaseUrl: String,
    request: RoundUploadRequest,
): RoundUploadResult = withContext(Dispatchers.IO) {
    val holes = JSONArray()
    request.holes.forEach { hole ->
        holes.put(
            JSONObject()
                .put("hole_number", hole.number)
                .put("par", hole.par)
                .put("strokes", hole.strokes),
        )
    }

    val body = JSONObject()
        .put("username", request.username)
        .put("course_name", request.courseName)
        .put("date", Instant.now().toString())
        .put("holes", holes)

    val connection = URL("${apiBaseUrl.trimEnd('/')}/api/v1/rounds")
        .openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.instanceFollowRedirects = false
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        RoundUploadResult(connection.responseCode)
    } finally {
        connection.disconnect()
    }
}
