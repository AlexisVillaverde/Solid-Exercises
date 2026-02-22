package edu.itvo.ejercicio5_solid_events

import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate
import java.time.LocalTime

/**
 * Test Suite for Event Management System (Simplified Version)
 * Uses JUnit 4
 *
 * Coverage:
 * - TimeSlot Tests (5 tests)
 * - Activity Tests (4 tests)
 * - Attendee Tests (2 tests)
 * - Registration Tests (2 tests)
 * - ScheduleConflictChecker Tests (3 tests)
 * - ActivityCapacityManager Tests (3 tests)
 * - Validation Tests (5 tests)
 * - Repository Tests (6 tests)
 * - EventSystem Integration Tests (15 tests)
 *
 * Total: 45 tests
 */
class EventSystemTest {

    private lateinit var event: Event
    private lateinit var attendee1: Attendee
    private lateinit var attendee2: Attendee
    private lateinit var attendee3: Attendee
    private lateinit var capacityManager: ActivityCapacityManager
    private lateinit var repository: RegistrationRepository
    private lateinit var validator: RegistrationValidator
    private lateinit var eventSystem: EventSystem

    @Before
    fun setup() {
        // Setup event
        event = Event(
            id = "EVT001",
            name = "Test Conference",
            date = LocalDate.now().plusDays(30)
        )

        // Setup activities
        val activities = listOf(
            Activity.create(
                name = "Opening Ceremony",
                speaker = "Dr. John Smith",
                startTime = LocalTime.of(9, 0),
                endTime = LocalTime.of(10, 0),
                maxCapacity = 100
            ),
            Activity.create(
                name = "Kotlin Workshop",
                speaker = "Maria Gonzalez",
                startTime = LocalTime.of(10, 30),
                endTime = LocalTime.of(12, 0),
                maxCapacity = 30
            ),
            Activity.create(
                name = "Cloud Workshop",
                speaker = "Carlos Ruiz",
                startTime = LocalTime.of(10, 30),
                endTime = LocalTime.of(12, 0),
                maxCapacity = 30
            ),
            Activity.create(
                name = "Lunch",
                speaker = "Organization",
                startTime = LocalTime.of(12, 0),
                endTime = LocalTime.of(13, 30),
                maxCapacity = 100
            ),
            Activity.create(
                name = "AI Workshop",
                speaker = "Ana Lopez",
                startTime = LocalTime.of(14, 0),
                endTime = LocalTime.of(16, 0),
                maxCapacity = 50
            )
        )
        event.activities.addAll(activities)

        // Setup attendees
        attendee1 = Attendee("A001", "Peter Sanchez", "peter@email.com")
        attendee2 = Attendee("A002", "Laura Gomez", "laura@email.com")
        attendee3 = Attendee("A003", "Michael Torres", "michael@email.com")

        // Setup dependencies
        capacityManager = ActivityCapacityManagerImpl(event)
        repository = RegistrationRepositoryInMemory(event)

        val conflictChecker = ScheduleConflictCheckerImpl()
        val validationRules = listOf(
            CapacityValidation(capacityManager),
            ScheduleConflictValidation(conflictChecker),
            DuplicateRegistrationValidation()
        )
        validator = RegistrationValidatorComposite(validationRules)

        eventSystem = EventSystem(
            event = event,
            validator = validator,
            capacityManager = capacityManager,
            repository = repository
        )
    }

    // ========================================================================
    // TIMESLOT TESTS
    // ========================================================================

    @Test
    fun testTimeSlotCreation() {
        val timeSlot = TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 0))

        assertEquals(LocalTime.of(9, 0), timeSlot.startTime)
        assertEquals(LocalTime.of(10, 0), timeSlot.endTime)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testTimeSlotFailsWhenEndBeforeStart() {
        TimeSlot(LocalTime.of(10, 0), LocalTime.of(9, 0))
    }

    @Test
    fun testTimeSlotDetectsOverlap() {
        val slot1 = TimeSlot(LocalTime.of(10, 0), LocalTime.of(12, 0))
        val slot2 = TimeSlot(LocalTime.of(11, 0), LocalTime.of(13, 0))

        assertTrue(slot1.overlaps(slot2))
        assertTrue(slot2.overlaps(slot1))
    }

    @Test
    fun testTimeSlotNoOverlapWhenNonOverlapping() {
        val slot1 = TimeSlot(LocalTime.of(10, 0), LocalTime.of(12, 0))
        val slot2 = TimeSlot(LocalTime.of(13, 0), LocalTime.of(15, 0))

        assertFalse(slot1.overlaps(slot2))
        assertFalse(slot2.overlaps(slot1))
    }

    @Test
    fun testTimeSlotCalculatesDuration() {
        val timeSlot = TimeSlot(LocalTime.of(10, 0), LocalTime.of(12, 30))

        assertEquals(150L, timeSlot.duration()) // 2.5 hours = 150 minutes
    }

    // ========================================================================
    // ACTIVITY TESTS
    // ========================================================================

    @Test
    fun testActivityCreation() {
        val activity = Activity.create(
            name = "Test Activity",
            speaker = "Test Speaker",
            startTime = LocalTime.of(14, 0),
            endTime = LocalTime.of(16, 0),
            maxCapacity = 50
        )

        assertNotNull(activity.id)
        assertEquals("Test Activity", activity.name)
        assertEquals("Test Speaker", activity.speaker)
        assertEquals(50, activity.maxCapacity)
        assertEquals(0, activity.enrolled)
    }

    @Test
    fun testActivityHasAvailableSpots() {
        val activity = Activity.create("Test", "Speaker", LocalTime.of(14, 0), LocalTime.of(16, 0), 30)

        assertTrue(activity.hasAvailableSpots())

        activity.enrolled = 30
        assertFalse(activity.hasAvailableSpots())
    }

    @Test
    fun testActivityGetAvailableSpots() {
        val activity = Activity.create("Test", "Speaker", LocalTime.of(14, 0), LocalTime.of(16, 0), 30)

        assertEquals(30, activity.getAvailableSpots())

        activity.enrolled = 10
        assertEquals(20, activity.getAvailableSpots())
    }

    @Test
    fun testActivityFullyBooked() {
        val activity = Activity.create("Test", "Speaker", LocalTime.of(14, 0), LocalTime.of(16, 0), 5)
        activity.enrolled = 5

        assertFalse(activity.hasAvailableSpots())
        assertEquals(0, activity.getAvailableSpots())
    }

    // ========================================================================
    // ATTENDEE TESTS
    // ========================================================================

    @Test
    fun testAttendeeCreation() {
        val attendee = Attendee("A100", "Test User", "test@email.com")

        assertEquals("A100", attendee.id)
        assertEquals("Test User", attendee.name)
        assertEquals("test@email.com", attendee.email)
        assertTrue(attendee.getRegistrations().isEmpty())
    }

    @Test
    fun testAttendeeAddRegistration() {
        val activity = event.activities[0]
        val registration = Registration.create(activity, attendee1)

        attendee1.addRegistration(registration)

        assertEquals(1, attendee1.getRegistrations().size)
        assertEquals(1, attendee1.getEnrolledActivities().size)
    }

    // ========================================================================
    // REGISTRATION TESTS
    // ========================================================================

    @Test
    fun testRegistrationCreation() {
        val activity = event.activities[0]
        val registration = Registration.create(activity, attendee1)

        assertNotNull(registration.id)
        assertEquals(activity, registration.activity)
        assertEquals(attendee1, registration.attendee)
        assertEquals(RegistrationStatus.CONFIRMED, registration.status)
        assertNotNull(registration.registrationDate)
    }

    @Test
    fun testRegistrationStatusCanBeChanged() {
        val activity = event.activities[0]
        val registration = Registration.create(activity, attendee1)

        assertEquals(RegistrationStatus.CONFIRMED, registration.status)

        registration.status = RegistrationStatus.CANCELLED
        assertEquals(RegistrationStatus.CANCELLED, registration.status)
    }

    // ========================================================================
    // SCHEDULE CONFLICT CHECKER TESTS
    // ========================================================================

    @Test
    fun testNoConflictWhenNoActivities() {
        val conflictChecker = ScheduleConflictCheckerImpl()
        val newActivity = event.activities[0]

        assertFalse(conflictChecker.hasConflict(attendee1, newActivity))
    }

    @Test
    fun testDetectsConflict() {
        val conflictChecker = ScheduleConflictCheckerImpl()
        val kotlinWorkshop = event.activities[1]
        val cloudWorkshop = event.activities[2] // Same time

        val registration = Registration.create(kotlinWorkshop, attendee1)
        attendee1.addRegistration(registration)

        assertTrue(conflictChecker.hasConflict(attendee1, cloudWorkshop))
    }

    @Test
    fun testFindConflictingActivities() {
        val conflictChecker = ScheduleConflictCheckerImpl()
        val kotlinWorkshop = event.activities[1]
        val cloudWorkshop = event.activities[2]

        val registration = Registration.create(kotlinWorkshop, attendee1)
        attendee1.addRegistration(registration)

        val conflicts = conflictChecker.findConflictingActivities(attendee1, cloudWorkshop)

        assertEquals(1, conflicts.size)
        assertEquals(kotlinWorkshop.id, conflicts[0].id)
    }

    // ========================================================================
    // ACTIVITY CAPACITY MANAGER TESTS
    // ========================================================================

    @Test
    fun testHasCapacity() {
        val activity = event.activities[0]

        assertTrue(capacityManager.hasCapacity(activity))
    }

    @Test
    fun testIncrementAttendance() {
        val activity = event.activities[0]
        val initialCount = activity.enrolled

        capacityManager.incrementAttendance(activity)

        assertEquals(initialCount + 1, activity.enrolled)
    }

    @Test
    fun testDecrementAttendance() {
        val activity = event.activities[0]
        activity.enrolled = 5

        capacityManager.decrementAttendance(activity)

        assertEquals(4, activity.enrolled)
    }

    // ========================================================================
    // VALIDATION TESTS
    // ========================================================================

    @Test
    fun testValidationPassesWithValidData() {
        val activity = event.activities[0]

        val result = validator.validate(activity, attendee1)

        assertTrue(result.isValid)
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun testValidationFailsWithFullCapacity() {
        val activity = event.activities[1]
        activity.enrolled = activity.maxCapacity

        val result = validator.validate(activity, attendee1)

        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("maximum capacity") })
    }

    @Test
    fun testValidationFailsWithScheduleConflict() {
        val kotlinWorkshop = event.activities[1]
        val cloudWorkshop = event.activities[2]

        val registration = Registration.create(kotlinWorkshop, attendee1)
        attendee1.addRegistration(registration)

        val result = validator.validate(cloudWorkshop, attendee1)

        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("conflict") })
    }

    @Test
    fun testValidationFailsWithDuplicateRegistration() {
        val activity = event.activities[0]
        val registration = Registration.create(activity, attendee1)
        attendee1.addRegistration(registration)

        val result = validator.validate(activity, attendee1)

        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("Already registered") })
    }

    @Test
    fun testValidationReturnsMultipleErrors() {
        val activity = event.activities[1]
        activity.enrolled = activity.maxCapacity

        val registration = Registration.create(activity, attendee1)
        attendee1.addRegistration(registration)

        val result = validator.validate(activity, attendee1)

        assertFalse(result.isValid)
        assertTrue(result.errors.size >= 2)
    }

    // ========================================================================
    // REPOSITORY TESTS
    // ========================================================================

    @Test
    fun testSaveRegistration() {
        val activity = event.activities[0]
        val registration = Registration.create(activity, attendee1)

        repository.save(registration)

        assertEquals(1, event.registrations.size)
        assertEquals(registration.id, event.registrations[0].id)
    }

    @Test
    fun testFindRegistrationById() {
        val activity = event.activities[0]
        val registration = Registration.create(activity, attendee1)
        repository.save(registration)

        val found = repository.findById(registration.id)

        assertNotNull(found)
        assertEquals(registration.id, found?.id)
    }

    @Test
    fun testFindByAttendee() {
        val act1 = event.activities[0]
        val act2 = event.activities[1]

        repository.save(Registration.create(act1, attendee1))
        repository.save(Registration.create(act2, attendee1))
        repository.save(Registration.create(act1, attendee2))

        val registrations = repository.findByAttendee(attendee1.id)

        assertEquals(2, registrations.size)
        assertTrue(registrations.all { it.attendee.id == attendee1.id })
    }

    @Test
    fun testFindByActivity() {
        val activity = event.activities[0]

        repository.save(Registration.create(activity, attendee1))
        repository.save(Registration.create(activity, attendee2))

        val registrations = repository.findByActivity(activity.id)

        assertEquals(2, registrations.size)
        assertTrue(registrations.all { it.activity.id == activity.id })
    }

    @Test
    fun testFindAll() {
        repository.save(Registration.create(event.activities[0], attendee1))
        repository.save(Registration.create(event.activities[1], attendee2))

        val all = repository.findAll()

        assertEquals(2, all.size)
    }

    @Test
    fun testUpdateRegistration() {
        val registration = Registration.create(event.activities[0], attendee1)
        repository.save(registration)

        val updated = registration.copy(status = RegistrationStatus.CANCELLED)
        repository.update(updated)

        val found = repository.findById(registration.id)
        assertEquals(RegistrationStatus.CANCELLED, found?.status)
    }

    // ========================================================================
    // EVENT SYSTEM INTEGRATION TESTS
    // ========================================================================

    @Test
    fun testRegisterAttendeeSuccess() {
        val activity = event.activities[0]

        val result = eventSystem.registerAttendee(activity, attendee1)

        assertTrue(result.success)
        assertNotNull(result.registration)
        assertEquals("Successfully registered for ${activity.name}", result.message)
    }

    @Test
    fun testRegisterAttendeeIncrementsCount() {
        val activity = event.activities[0]
        val initialCount = activity.enrolled

        eventSystem.registerAttendee(activity, attendee1)

        assertEquals(initialCount + 1, activity.enrolled)
    }

    @Test
    fun testRegisterAttendeeFailsWithFullCapacity() {
        val activity = event.activities[1]
        activity.enrolled = activity.maxCapacity

        val result = eventSystem.registerAttendee(activity, attendee1)

        assertFalse(result.success)
        assertTrue(result.message.contains("maximum capacity"))
    }

    @Test
    fun testRegisterAttendeeFailsWithScheduleConflict() {
        val kotlinWorkshop = event.activities[1]
        val cloudWorkshop = event.activities[2]

        eventSystem.registerAttendee(kotlinWorkshop, attendee1)
        val result = eventSystem.registerAttendee(cloudWorkshop, attendee1)

        assertFalse(result.success)
        assertTrue(result.message.contains("conflict"))
    }

    @Test
    fun testRegisterAttendeeFailsWithDuplicateRegistration() {
        val activity = event.activities[0]

        eventSystem.registerAttendee(activity, attendee1)
        val result = eventSystem.registerAttendee(activity, attendee1)

        assertFalse(result.success)
        assertTrue(result.message.contains("Already registered"))
    }

    @Test
    fun testCancelRegistrationSuccess() {
        val activity = event.activities[0]
        val registerResult = eventSystem.registerAttendee(activity, attendee1)
        val registration = registerResult.registration!!

        val cancelResult = eventSystem.cancelRegistration(registration.id)

        assertTrue(cancelResult.success)
        assertEquals("Registration cancelled successfully", cancelResult.message)
    }

    @Test
    fun testCancelRegistrationDecrementsCount() {
        val activity = event.activities[0]
        val registerResult = eventSystem.registerAttendee(activity, attendee1)
        val registration = registerResult.registration!!
        val countAfterRegister = activity.enrolled

        eventSystem.cancelRegistration(registration.id)

        assertEquals(countAfterRegister - 1, activity.enrolled)
    }

    @Test
    fun testCancelRegistrationFailsWhenNotFound() {
        val result = eventSystem.cancelRegistration("INVALID_ID")

        assertFalse(result.success)
        assertEquals("Registration not found", result.message)
    }

    @Test
    fun testCancelRegistrationFailsWhenAlreadyCancelled() {
        val activity = event.activities[0]
        val registerResult = eventSystem.registerAttendee(activity, attendee1)
        val registration = registerResult.registration!!

        eventSystem.cancelRegistration(registration.id)
        val result = eventSystem.cancelRegistration(registration.id)

        assertFalse(result.success)
        assertTrue(result.message.contains("cancelled"))
    }

    @Test
    fun testGetAttendeeSchedule() {
        val act1 = event.activities[0]
        val act2 = event.activities[3]

        eventSystem.registerAttendee(act1, attendee1)
        eventSystem.registerAttendee(act2, attendee1)

        val schedule = eventSystem.getAttendeeSchedule(attendee1.id)

        assertNotNull(schedule)
        assertEquals(2, schedule?.activities?.size)
    }

    @Test
    fun testGetActivityAttendees() {
        val activity = event.activities[0]

        eventSystem.registerAttendee(activity, attendee1)
        eventSystem.registerAttendee(activity, attendee2)

        val attendees = eventSystem.getActivityAttendees(activity.id)

        assertEquals(2, attendees.size)
    }

    @Test
    fun testGetAvailableActivities() {
        val activity = event.activities[1]
        activity.enrolled = activity.maxCapacity - 1

        val available = eventSystem.getAvailableActivities()

        assertTrue(available.contains(activity))

        activity.enrolled = activity.maxCapacity
        val available2 = eventSystem.getAvailableActivities()

        assertFalse(available2.contains(activity))
    }

    @Test
    fun testMultipleRegistrationsSameAttendee() {
        val act1 = event.activities[0]
        val act2 = event.activities[3]
        val act3 = event.activities[4]

        eventSystem.registerAttendee(act1, attendee1)
        eventSystem.registerAttendee(act2, attendee1)
        eventSystem.registerAttendee(act3, attendee1)

        val registrations = repository.findByAttendee(attendee1.id)
        assertEquals(3, registrations.size)
    }

    @Test
    fun testGetEnrolledActivities() {
        val act1 = event.activities[0]
        val act2 = event.activities[3]

        eventSystem.registerAttendee(act1, attendee1)
        eventSystem.registerAttendee(act2, attendee1)

        val activities = eventSystem.getEnrolledActivities(attendee1)

        assertEquals(2, activities.size)
        assertTrue(activities.any { it.id == act1.id })
        assertTrue(activities.any { it.id == act2.id })
    }

    @Test
    fun testScheduleOrderedByTime() {
        val act1 = event.activities[4] // 14:00 - 16:00
        val act2 = event.activities[0] // 09:00 - 10:00
        val act3 = event.activities[3] // 12:00 - 13:30

        // Register in random order
        eventSystem.registerAttendee(act1, attendee1)
        eventSystem.registerAttendee(act2, attendee1)
        eventSystem.registerAttendee(act3, attendee1)

        val schedule = eventSystem.getAttendeeSchedule(attendee1.id)

        assertNotNull(schedule)
        val activities = schedule!!.activities

        // Should be ordered by start time
        assertEquals(LocalTime.of(9, 0), activities[0].startTime)
        assertEquals(LocalTime.of(12, 0), activities[1].startTime)
        assertEquals(LocalTime.of(14, 0), activities[2].startTime)
    }
}