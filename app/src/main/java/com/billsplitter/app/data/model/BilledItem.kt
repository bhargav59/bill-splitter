package com.billsplitter.app.data.model

data class BilledItem(
    val id: Int,
    val name: String,
    val price: Double,
    val assignedPersonId: Int
)