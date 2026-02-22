package edu.itvo.ejercicio5_solid_events

interface RegistrationValidator {
    fun validate(activity: Activity, attendee: Attendee): ValidationResult
}