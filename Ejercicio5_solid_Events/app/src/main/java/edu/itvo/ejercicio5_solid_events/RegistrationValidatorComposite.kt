package edu.itvo.ejercicio5_solid_events

class RegistrationValidatorComposite(
    private val rules: List<ValidationRule>
) : RegistrationValidator {

    override fun validate(activity: Activity, attendee: Attendee): ValidationResult {
        val errors = mutableListOf<String>()

        rules.forEach { rule ->
            val result = rule.validate(activity, attendee)
            if (!result.isValid) {
                errors.addAll(result.errors)
            }
        }

        return if (errors.isEmpty()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, errors)
        }
    }
}
