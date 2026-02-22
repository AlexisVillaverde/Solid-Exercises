package edu.itvo.ejercicio5_solid_events

import java.time.LocalDate
import java.util.UUID

data class Registration (
    val id: String,
    val activity: Activity,
    val attendee: Attendee,
    var status: RegistrationStatus,
    val registrationDate: LocalDate
){
    companion object{
        fun create(
            activity: Activity,
            attendee: Attendee
        ): Registration{
            return Registration(
                id = UUID.randomUUID().toString(),
                activity=activity,
                attendee = attendee,
                status = RegistrationStatus.CONFIRMED,
                registrationDate = LocalDate.now()
            )
        }
    }
}