package com.billsplitter.app.util

object CurrencyUtils {
    val currencies = listOf(
        Currency("USD", "$", "US Dollar"),
        Currency("EUR", "€", "Euro"),
        Currency("GBP", "£", "British Pound"),
        Currency("JPY", "¥", "Japanese Yen"),
        Currency("INR", "₹", "Indian Rupee"),
        Currency("CAD", "C$", "Canadian Dollar"),
        Currency("AUD", "A$", "Australian Dollar"),
        Currency("CHF", "CHF", "Swiss Franc"),
        Currency("CNY", "¥", "Chinese Yuan"),
        Currency("KRW", "₩", "South Korean Won"),
        Currency("BRL", "R$", "Brazilian Real"),
        Currency("MXN", "$", "Mexican Peso"),
        Currency("SGD", "$", "Singapore Dollar"),
        Currency("HKD", "$", "Hong Kong Dollar"),
        Currency("NOK", "kr", "Norwegian Krone"),
        Currency("SEK", "kr", "Swedish Krona"),
        Currency("DKK", "kr", "Danish Krone"),
        Currency("NZD", "NZ$", "New Zealand Dollar"),
        Currency("ZAR", "R", "South African Rand"),
        Currency("RUB", "₽", "Russian Ruble"),
        Currency("TRY", "₺", "Turkish Lira"),
        Currency("PLN", "zł", "Polish Zloty"),
        Currency("THB", "฿", "Thai Baht"),
        Currency("IDR", "Rp", "Indonesian Rupiah"),
        Currency("MYR", "RM", "Malaysian Ringgit"),
        Currency("PHP", "₱", "Philippine Peso"),
        Currency("VND", "₫", "Vietnamese Dong"),
        Currency("AED", "د.إ", "UAE Dirham"),
        Currency("SAR", "﷼", "Saudi Riyal"),
        Currency("EGP", "£", "Egyptian Pound"),
        Currency("NGN", "₦", "Nigerian Naira"),
        Currency("PKR", "₨", "Pakistani Rupee"),
        Currency("BDT", "৳", "Bangladeshi Taka"),
        Currency("CZK", "Kč", "Czech Koruna"),
        Currency("HUF", "Ft", "Hungarian Forint"),
        Currency("ILS", "₪", "Israeli Shekel"),
        Currency("RON", "lei", "Romanian Leu"),
        Currency("CLP", "$", "Chilean Peso"),
        Currency("COP", "$", "Colombian Peso"),
        Currency("PEN", "S/", "Peruvian Sol"),
        Currency("ARS", "$", "Argentine Peso"),
        Currency("UAH", "₴", "Ukrainian Hryvnia"),
        Currency("KZT", "₸", "Kazakhstani Tenge"),
        Currency("QAR", "﷼", "Qatari Riyal"),
        Currency("KWD", "د.ك", "Kuwaiti Dinar"),
        Currency("BHD", ".د.ب", "Bahraini Dinar"),
        Currency("OMR", "﷼", "Omani Rial"),
        Currency("JOD", "د.ا", "Jordanian Dinar"),
        Currency("LKR", "Rs", "Sri Lankan Rupee"),
        Currency("NPR", "Rs", "Nepalese Rupee"),
        Currency("MMK", "K", "Myanmar Kyat"),
        Currency("KHR", "៛", "Cambodian Riel")
    )

    fun getSymbol(code: String): String {
        return currencies.find { it.code == code }?.symbol ?: "$"
    }
}

data class Currency(val code: String, val symbol: String, val name: String)