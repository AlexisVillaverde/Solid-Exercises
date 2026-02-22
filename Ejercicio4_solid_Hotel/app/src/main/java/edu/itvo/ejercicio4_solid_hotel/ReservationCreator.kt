package edu.itvo.ejercicio4_solid_hotel

interface ReservationCreator {
    fun createReservation(
        room: Room,
        guest: Guest,
        dateRange: DateRange
    ): ReservationResult

    fun cancelReservation(reservationId: String): CancellationResult

    fun findReservation(id: String): Reservation?
    fun findGuestReservations(guestId: Int): List<Reservation>
    fun findRoomReservations(roomNumber: String): List<Reservation>
}
