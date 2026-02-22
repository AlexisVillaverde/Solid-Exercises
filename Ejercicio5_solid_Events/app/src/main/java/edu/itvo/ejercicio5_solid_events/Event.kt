package edu.itvo.ejercicio5_solid_events

import java.time.LocalDate

data class Event (
    val id:String,
    val name: String,
    val date: LocalDate,
    val activities: MutableList<Activity> = mutableListOf(),
    val registrations: MutableList<Registration> = mutableListOf()
)