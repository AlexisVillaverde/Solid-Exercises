package edu.itvo.ejercicio5_solid_events

class CapacityValidation (
    private val capacityManager: ActivityCapacityManager
) : ValidationRule {
    override fun validate(activity: Activity, attendee: Attendee): ValidationResult {
        return if (!capacityManager.hasCapacity(activity)) {
            ValidationResult(false, listOf("Activity has reached maximum capacity"))
        } else {
            ValidationResult(true)
        }
    }
}