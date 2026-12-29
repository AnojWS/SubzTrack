package lk.senevilabs.subztrack.data.model

import java.util.Currency
import java.util.Locale

object Currencies {
    /** Only currencies that fit two decimals, because money is stored as cents. */
    val supported = listOf(
        "USD", "EUR", "GBP", "LKR", "INR", "AED", "AUD", "BDT", "BRL", "CAD", "CHF", "CNY",
        "DKK", "EGP", "HKD", "IDR", "ILS", "JPY", "KES", "KRW", "MVR", "MXN", "MYR", "NGN",
        "NOK", "NPR", "NZD", "PHP", "PKR", "PLN", "QAR", "SAR", "SEK", "SGD", "THB", "TRY",
        "UAH", "VND", "ZAR",
    )

    fun forDevice(locale: Locale = Locale.getDefault()): String =
        runCatching { Currency.getInstance(locale)?.currencyCode }.getOrNull()
            ?.takeIf { it in supported }
            ?: "USD"
}
