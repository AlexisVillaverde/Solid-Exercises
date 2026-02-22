package edu.itvo.ejercicio5_solid_events

interface ScheduleConflictChecker {
    fun hasConflict(attendee: Attendee, newActivity: Activity): Boolean
    fun findConflictingActivities(attendee: Attendee, newActivity: Activity): List<Activity>
}