package edu.itvo.ejercicio5_solid_events

import java.time.LocalTime

data class TimeSlot(
    val startTime: LocalTime,
    val endTime: LocalTime
) {
    init {
        require(endTime.isAfter(startTime)) {
            "End time must be after start time"
        }
    }

    fun overlaps(other: TimeSlot): Boolean {
        return !(endTime.isBefore(other.startTime) ||
                endTime == other.startTime ||
                other.endTime.isBefore(startTime) ||
                other.endTime == startTime)
    }

    fun duration(): Long {
        return java.time.Duration.between(startTime, endTime).toMinutes()
    }
}