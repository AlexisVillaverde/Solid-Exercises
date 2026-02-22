package edu.itvo.ejercicio5_solid_events

interface RegistrationRepository {
    fun save(registration: Registration)
    fun findById(id: String): Registration?
    fun findByAttendee(attendeeId: String): List<Registration>
    fun findByActivity(activityId: String): List<Registration>
    fun findAll(): List<Registration>
    fun update(registration: Registration)
}