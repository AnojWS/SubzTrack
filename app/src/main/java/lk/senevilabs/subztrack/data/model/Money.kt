package lk.senevilabs.subztrack.data.model

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

/** Money is Long cents everywhere; these are the only conversions to and from text. */
object Money {
    // A single separator followed by one or two digits is a decimal point. "1,000" is
    // rejected rather than guessed at: it means a thousand in some locales and one in others.
    private val AmountPattern = Regex("""\d{1,12}([.,]\d{1,2})?""")

    /** Cents for user input such as "19.99" or "19,99", or null if it is not an amount. */
    fun parseCents(input: String): Long? {
        val text = input.trim()
        if (!AmountPattern.matches(text)) return null
        return BigDecimal(text.replace(',', '.')).movePointRight(2).longValueExact()
    }

    /** The plain text a form field starts with: 1999 becomes "19.99". */
    fun toInput(cents: Long): String = BigDecimal.valueOf(cents, 2).toPlainString()

    fun format(cents: Long, currencyCode: String, locale: Locale = Locale.getDefault()): String {
        val symbol = runCatching { Currency.getInstance(currencyCode).getSymbol(locale) }
            .getOrDefault(currencyCode)
        val number = DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(locale))
            .format(BigDecimal.valueOf(cents, 2).abs())
        // "$19.99" but "LKR 19.99"
        val gap = if (symbol.last().isLetter()) " " else ""
        return (if (cents < 0) "-" else "") + symbol + gap + number
    }
}
