package edu.itvo.ejercicio5_solid_events

data class EventSchedule (
    val event: Event,
    val activitiesByTimeSlot: Map<TimeSlot,List<Activity>>,
    val totalAttendees: Int,
    val totalRegistrations: Int
)