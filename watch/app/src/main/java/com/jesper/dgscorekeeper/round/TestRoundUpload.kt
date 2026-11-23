package com.jesper.dgscorekeeper.round

import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal suspend fun uploadTestRound(
    apiBaseUrl: String,
    username: String,
    round: RoundUiState,
): Int = withContext(Dispatchers.IO) {
    val holes = JSONArray()
    round.scores.forEachIndexed { index, strokes ->
        holes.put(
            JSONObject()
                .put("hole_number", index + 1)
                .put("par", round.course.holes[index].par)
                .put("strokes", strokes),
        )
    }

    val body = JSONObject()
        .put("username", username)
        .put("course_name", round.course.name)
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
        connection.responseCode
    } finally {
        connection.disconnect()
    }
}
