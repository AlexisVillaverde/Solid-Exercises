package edu.itvo.ejercicio5_solid_events

import java.time.LocalTime

data class ScheduledActivity(
    val activity: Activity,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val duration: Long
)