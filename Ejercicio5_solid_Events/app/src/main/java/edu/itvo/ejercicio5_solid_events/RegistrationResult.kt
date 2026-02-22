package edu.itvo.ejercicio5_solid_events

data class RegistrationResult(
    val success: Boolean,
    val registration: Registration? = null,
    val message: String = ""
)