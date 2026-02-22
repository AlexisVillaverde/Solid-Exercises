package edu.itvo.ejercicio5_solid_events

class RegistrationRepositoryInMemory(
    private val event: Event
) : RegistrationRepository {

    override fun save(registration: Registration) {
        event.registrations.add(registration)
        registration.attendee.addRegistration(registration)
    }

    override fun findById(id: String): Registration? {
        return event.registrations.find { it.id == id }
    }

    override fun findByAttendee(attendeeId: String): List<Registration> {
        return event.registrations.filter { it.attendee.id == attendeeId }
    }

    override fun findByActivity(activityId: String): List<Registration> {
        return event.registrations.filter { it.activity.id == activityId }
    }

    override fun findAll(): List<Registration> {
        return event.registrations.toList()
    }

    override fun update(registration: Registration) {
        val index = event.registrations.indexOfFirst { it.id == registration.id }
        if (index != -1) {
            event.registrations[index] = registration
        }
    }
}