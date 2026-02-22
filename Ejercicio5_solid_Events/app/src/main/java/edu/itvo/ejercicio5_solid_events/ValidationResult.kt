package edu.itvo.ejercicio5_solid_events

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
)