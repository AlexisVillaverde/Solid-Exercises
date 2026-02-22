package edu.itvo.ejercicio5_solid_events

class ScheduleConflictCheckerImpl : ScheduleConflictChecker {

    override fun hasConflict(attendee: Attendee, newActivity: Activity): Boolean {
        return attendee.getEnrolledActivities().any { activity ->
            activity.timeSlot.overlaps(newActivity.timeSlot)
        }
    }

    override fun findConflictingActivities(
        attendee: Attendee,
        newActivity: Activity
    ): List<Activity> {
        return attendee.getEnrolledActivities().filter { activity ->
            activity.timeSlot.overlaps(newActivity.timeSlot)
        }
    }
}