package edu.itvo.ejercicio5_solid_events

interface ValidationRule {
    fun validate(activity: Activity, attendee: Attendee): ValidationResult
}