package edu.itvo.ejercicio5_solid_events

data class Schedule (
    val attendee: Attendee,
    val activities: List<ScheduledActivity>
    )