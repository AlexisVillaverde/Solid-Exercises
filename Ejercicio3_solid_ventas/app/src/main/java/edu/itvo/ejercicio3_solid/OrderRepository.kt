package edu.itvo.ejercicio3_solid

interface OrderRepository {
    fun save(order: Order)
    fun getByCustomer(customerId: String ): List<Order>
}