package edu.itvo.ejercicio5_solid_events

class ScheduleGeneratorImpl(
    private val repository: RegistrationRepository
) : ScheduleGenerator {

    override fun generateForAttendee(attendee: Attendee): Schedule {
        val activities = attendee.getEnrolledActivities()
            .sortedBy { it.timeSlot.startTime }
            .map { activity ->
                ScheduledActivity(
                    activity = activity,
                    startTime = activity.timeSlot.startTime,
                    endTime = activity.timeSlot.endTime,
                    duration = activity.timeSlot.duration()
                )
            }

        return Schedule(attendee, activities)
    }

    override fun generateForActivity(activity: Activity): List<Attendee> {
        return repository.findByActivity(activity.id)
            .filter { it.status == RegistrationStatus.CONFIRMED }
            .map { it.attendee }
    }

    override fun generateForEvent(event: Event): EventSchedule {
        val activitiesByTimeSlot = event.activities
            .groupBy { it.timeSlot }

        val totalAttendees = repository.findAll()
            .map { it.attendee.id }
            .distinct()
            .size

        return EventSchedule(
            event = event,
            activitiesByTimeSlot = activitiesByTimeSlot,
            totalAttendees = totalAttendees,
            totalRegistrations = repository.findAll().count { it.status == RegistrationStatus.CONFIRMED }
        )
    }
}