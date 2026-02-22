package edu.itvo.ejercicio5_solid_events

class ScheduleConflictValidation (
    private val conflictChecker: ScheduleConflictChecker
): ValidationRule{
    override fun validate(activity: Activity, attendee: Attendee): ValidationResult {
        return if(conflictChecker.hasConflict(attendee,activity)){
            val conflicts = conflictChecker.findConflictingActivities(attendee,activity)
            val conflictNames = conflicts.joinToString ( ", " ) {it.name}
            ValidationResult(
                false,
                listOf("Schedule conflict with activities: $conflictNames")
            )
        }else{
            ValidationResult(true)
        }
    }
}