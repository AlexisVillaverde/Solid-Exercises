package edu.itvo.ejercicio5_solid_events

interface ActivityCapacityManager {
    fun hasCapacity(activity: Activity): Boolean
    fun incrementAttendance(activity: Activity)
    fun decrementAttendance(activity: Activity)
}