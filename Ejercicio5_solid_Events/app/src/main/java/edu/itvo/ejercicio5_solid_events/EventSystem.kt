package edu.itvo.ejercicio5_solid_events

class EventSystem(
    private val event: Event,
    private val validator: RegistrationValidator,
    private val capacityManager: ActivityCapacityManager,
    private val repository: RegistrationRepository
) {

    // Registration methods
    fun registerAttendee(activity: Activity, attendee: Attendee): RegistrationResult {
        // 1. Validate
        val validationResult = validator.validate(activity, attendee)
        if (!validationResult.isValid) {
            return RegistrationResult(
                success = false,
                message = validationResult.errors.joinToString(", ")
            )
        }

        // 2. Create registration
        val registration = Registration.create(activity, attendee)

        // 3. Increment capacity
        capacityManager.incrementAttendance(activity)

        // 4. Save
        repository.save(registration)

        return RegistrationResult(
            success = true,
            registration = registration,
            message = "Successfully registered for ${activity.name}"
        )
    }

    fun cancelRegistration(registrationId: String): CancellationResult {
        val registration = repository.findById(registrationId)
            ?: return CancellationResult(false, "Registration not found")

        if (registration.status == RegistrationStatus.CANCELLED) {
            return CancellationResult(false, "Registration already cancelled")
        }

        // Update status
        val updatedRegistration = registration.copy(status = RegistrationStatus.CANCELLED)
        repository.update(updatedRegistration)

        // Decrement capacity
        capacityManager.decrementAttendance(registration.activity)

        return CancellationResult(true, "Registration cancelled successfully")
    }

    // Query methods
    fun getAttendeeSchedule(attendeeId: String): Schedule? {
        val registrations = repository.findByAttendee(attendeeId)
        if (registrations.isEmpty()) return null

        val attendee = registrations.first().attendee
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

    fun getActivityAttendees(activityId: String): List<Attendee> {
        return repository.findByActivity(activityId)
            .filter { it.status == RegistrationStatus.CONFIRMED }
            .map { it.attendee }
    }

    fun getAvailableActivities(): List<Activity> {
        return event.activities.filter { it.hasAvailableSpots() }
    }

    fun getEnrolledActivities(attendee: Attendee): List<Activity> {
        return repository.findByAttendee(attendee.id)
            .filter { it.status == RegistrationStatus.CONFIRMED }
            .map { it.activity }
    }
}