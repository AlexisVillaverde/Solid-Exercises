package edu.itvo.ejercicio5_solid_events

import java.sql.Time
import java.time.LocalTime
import java.util.UUID

data class Activity (
    val id: String,
    val name:String,
    val speaker:String,
    val timeSlot: TimeSlot,
    val maxCapacity: Int,
    var enrolled: Int = 0
)
{
    fun hasAvailableSpots():Boolean = enrolled < maxCapacity

    fun getAvailableSpots(): Int = maxCapacity - enrolled

    companion object{
        fun create(
            name: String,
            speaker: String,
            startTime: LocalTime,
            endTime: LocalTime,
            maxCapacity: Int
        ): Activity{
            return Activity(
                id = UUID.randomUUID().toString(),
                name=name,
                speaker=speaker,
                timeSlot = TimeSlot(startTime,endTime),
                maxCapacity=maxCapacity
            )
        }
    }
}