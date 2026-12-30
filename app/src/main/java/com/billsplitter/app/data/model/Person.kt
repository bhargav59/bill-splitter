package com.billsplitter.app.data.model

data class Person(
    val id: Int,
    val name: String,
    val items: MutableList<BilledItem> = mutableListOf(),
    var subtotal: Double = 0.0,
    var taxAmount: Double = 0.0,
    var tipAmount: Double = 0.0,
    var total: Double = 0.0
)