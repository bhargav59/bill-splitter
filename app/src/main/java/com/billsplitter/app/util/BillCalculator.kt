package com.billsplitter.app.util

import com.billsplitter.app.data.model.BilledItem
import com.billsplitter.app.data.model.Person

object BillCalculator {

    fun calculateSimpleSplit(
        totalAmount: Double,
        numberOfPeople: Int,
        taxRate: Double,
        tipPercentage: Double
    ): List<Person> {
        val people = mutableListOf<Person>()
        val splitAmount = totalAmount / numberOfPeople
        val taxAmount = splitAmount * (taxRate / 100)
        val tipAmount = splitAmount * (tipPercentage / 100)
        val totalPerPerson = splitAmount + taxAmount + tipAmount

        for (i in 1..numberOfPeople) {
            val person = Person(
                id = i,
                name = "Person $i",
                subtotal = splitAmount,
                taxAmount = taxAmount,
                tipAmount = tipAmount,
                total = totalPerPerson
            )
            people.add(person)
        }
        return people
    }

    fun calculateItemizedSplit(
        items: List<BilledItem>,
        people: List<Person>,
        taxRate: Double,
        tipPercentage: Double
    ): List<Person> {
        val personTotals = mutableMapOf<Int, Double>()
        val personItemsMap = mutableMapOf<Int, MutableList<BilledItem>>()

        for (person in people) {
            personTotals[person.id] = 0.0
            personItemsMap[person.id] = mutableListOf()
        }

        for (item in items) {
            val current = personTotals[item.assignedPersonId] ?: 0.0
            personTotals[item.assignedPersonId] = current + item.price
            personItemsMap[item.assignedPersonId]?.add(item)
        }

        val results = mutableListOf<Person>()
        for (person in people) {
            val subtotal = personTotals[person.id] ?: 0.0
            val taxShare = subtotal * (taxRate / 100)
            val tipShare = subtotal * (tipPercentage / 100)
            val total = subtotal + taxShare + tipShare
            results.add(Person(
                id = person.id,
                name = person.name,
                items = personItemsMap[person.id] ?: mutableListOf(),
                subtotal = subtotal,
                taxAmount = taxShare,
                tipAmount = tipShare,
                total = total
            ))
        }

        return results
    }

    fun formatSplitSummary(people: List<Person>, currency: String): String {
        val symbol = CurrencyUtils.getSymbol(currency)
        val sb = StringBuilder()
        sb.appendLine("Bill Split Summary")
        sb.appendLine("==================")
        for (person in people) {
            sb.appendLine("${person.name}: $symbol${String.format("%.2f", person.total)}")
        }
        return sb.toString()
    }

    fun getOweSummary(people: List<Person>, currency: String = "USD"): String {
        val symbol = CurrencyUtils.getSymbol(currency)
        val sb = StringBuilder()
        sb.appendLine("Who Owes Whom:")
        for (person in people) {
            if (person.total > 0) {
                sb.appendLine("${person.name} owes: $symbol${String.format("%.2f", person.total)}")
            }
        }
        return sb.toString()
    }
}