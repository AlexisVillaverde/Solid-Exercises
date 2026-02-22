package edu.itvo.ejercicio5_solid_events

data class Attendee (
    val id:String,
    val name: String,
    val email: String,
    private val enrolledActivities: MutableList<Registration> = mutableListOf()
){
    fun addRegistration(registration: Registration){
        enrolledActivities.add(registration)
    }

    fun getRegistrations():List<Registration> = enrolledActivities.toList()

    fun getEnrolledActivities(): List<Activity> =
        enrolledActivities.map { it.activity }}