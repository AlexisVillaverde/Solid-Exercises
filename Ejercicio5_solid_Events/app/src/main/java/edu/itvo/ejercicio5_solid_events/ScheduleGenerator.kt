package edu.itvo.ejercicio5_solid_events

interface ScheduleGenerator {
    fun generateForAttendee(attendee: Attendee): Schedule
    fun generateForActivity(activity: Activity): List<Attendee>
    fun generateForEvent(event: Event): EventSchedule
}