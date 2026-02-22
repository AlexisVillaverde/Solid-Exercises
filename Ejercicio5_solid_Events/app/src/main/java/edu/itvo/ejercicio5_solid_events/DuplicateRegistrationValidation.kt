package edu.itvo.ejercicio5_solid_events

class DuplicateRegistrationValidation : ValidationRule {
    override fun validate(activity: Activity, attendee: Attendee): ValidationResult {
        val alreadyEnrolled = attendee.getEnrolledActivities().any { it.id == activity.id }
        return if (alreadyEnrolled) {
            ValidationResult(false, listOf("Already registered for this activity"))
        } else {
            ValidationResult(true)
        }
    }
}