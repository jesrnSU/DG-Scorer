package com.jesper.dgscorekeeper.data.remote

import java.net.HttpURLConnection
import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject

internal data class RoundUploadHole(val number: Int, val par: Int?, val strokes: Int)

internal data class RoundUploadRequest(
    val username: String,
    val courseName: String,
    val layoutName: String,
    val holes: List<RoundUploadHole>,
)

internal data class RoundUploadResult(val statusCode: Int) {
    val saved: Boolean get() = statusCode == HttpURLConnection.HTTP_CREATED
}

internal suspend fun uploadRound(
    apiBaseUrl: String,
    request: RoundUploadRequest,
): RoundUploadResult {
    val holes = JSONArray()
    request.holes.forEach { hole ->
        holes.put(
            JSONObject()
                .put("hole_number", hole.number)
                .put("par", hole.par ?: JSONObject.NULL)
                .put("strokes", hole.strokes),
        )
    }

    val body = JSONObject()
        .put("username", request.username)
        .put("course_name", request.courseName)
        .put("course_layout_name", request.layoutName)
        .put("date", Instant.now().toString())
        .put("holes", holes)

    return postJson(apiBaseUrl, "/api/v1/rounds", body) { connection ->
        RoundUploadResult(connection.responseCode)
    }
}
