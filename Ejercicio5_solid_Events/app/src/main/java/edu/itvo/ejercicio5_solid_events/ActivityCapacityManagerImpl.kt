package edu.itvo.ejercicio5_solid_events

class ActivityCapacityManagerImpl(
    private val event: Event
) : ActivityCapacityManager {

    override fun hasCapacity(activity: Activity): Boolean {
        val activityInEvent = event.activities.find { it.id == activity.id }
        return activityInEvent?.hasAvailableSpots() ?: false
    }

    override fun incrementAttendance(activity: Activity) {
        event.activities.find { it.id == activity.id }?.let {
            it.enrolled++
        }
    }

    override fun decrementAttendance(activity: Activity) {
        event.activities.find { it.id == activity.id }?.let {
            if (it.enrolled > 0) {
                it.enrolled--
            }
        }
    }
}