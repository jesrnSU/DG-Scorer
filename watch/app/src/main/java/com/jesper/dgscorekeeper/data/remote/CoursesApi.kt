package com.jesper.dgscorekeeper.data.remote

import com.jesper.dgscorekeeper.round.CourseInfo
import com.jesper.dgscorekeeper.round.CourseLayout
import com.jesper.dgscorekeeper.round.HoleInfo
import java.io.IOException
import java.net.HttpURLConnection
import org.json.JSONObject

internal suspend fun getNearbyCourse(apiBaseUrl: String, latitude: Double, longitude: Double): CourseInfo? {
    val body = JSONObject().put("latitude", latitude).put("longitude", longitude)
    return postJson(apiBaseUrl, "/api/v1/courses/nearby", body) { connection ->
        val status = connection.responseCode
        if (status != HttpURLConnection.HTTP_OK) throw IOException("Course lookup failed (HTTP $status)")
        val response = JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
        if (response.has("course") && response.isNull("course")) return@postJson null

        val course = response.getJSONObject("course")
        val layouts = course.getJSONArray("layouts")
        val playableLayouts = buildList {
            for (index in 0 until layouts.length()) {
                val layout = layouts.getJSONObject(index)
                val holes = layout.getJSONArray("holes")
                if (holes.length() == 0) continue
                val layoutHoles = List(holes.length()) { holeIndex ->
                    val hole = holes.getJSONObject(holeIndex)
                    HoleInfo(
                        lengthMeters = if (hole.isNull("length_meters")) null else hole.getInt("length_meters"),
                        par = if (hole.isNull("par")) null else hole.getInt("par"),
                        number = hole.getInt("hole_number"),
                    )
                }
                add(CourseLayout(layout.getString("name"), layoutHoles))
            }
        }
        if (playableLayouts.isEmpty()) null else CourseInfo(course.getString("name"), playableLayouts)
    }
}
