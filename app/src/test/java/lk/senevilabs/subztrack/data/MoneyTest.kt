package lk.senevilabs.subztrack.data

import lk.senevilabs.subztrack.data.model.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class MoneyTest {
    @Test
    fun `parses amounts exactly`() {
        assertEquals(1999L, Money.parseCents("19.99"))
        assertEquals(1999L, Money.parseCents(" 19,99 "))
        assertEquals(1950L, Money.parseCents("19.5"))
        assertEquals(1900L, Money.parseCents("19"))
        assertEquals(29L, Money.parseCents("0.29")) // 0.29 * 100 is 28.999... as a Double
    }

    @Test
    fun `rejects anything ambiguous or invalid`() {
        listOf("", "abc", "-5", "1,000", "1.999", "1.2.3", ".", "9999999999999").forEach {
            assertNull("\"$it\"", Money.parseCents(it))
        }
    }

    @Test
    fun `formats cents with the currency`() {
        assertEquals("$19.99", Money.format(1999, "USD", Locale.US))
        assertEquals("$0.05", Money.format(5, "USD", Locale.US))
        assertEquals("-$1,234.50", Money.format(-123450, "USD", Locale.US))
        assertEquals("LKR 1,500.00", Money.format(150000, "LKR", Locale.US))
    }
}
