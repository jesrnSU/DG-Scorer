package com.jesper.dgscorekeeper.data

import com.jesper.dgscorekeeper.round.CourseInfo
import com.jesper.dgscorekeeper.round.CourseLayout
import com.jesper.dgscorekeeper.round.HoleInfo

internal object SampleCourseSource {
    private val sampleCourse = CourseInfo(
        name = "Sample Disc Golf Course",
        layouts = listOf(
            CourseLayout(
                name = "Default",
                holes = List(18) { HoleInfo(lengthMeters = 90, par = 3) },
            ),
        ),
    )

    fun course(): CourseInfo = sampleCourse
}
