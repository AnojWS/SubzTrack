package lk.senevilabs.subztrack.data

import lk.senevilabs.subztrack.data.model.Backup
import lk.senevilabs.subztrack.data.model.BillingCycle
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Subscription
import lk.senevilabs.subztrack.data.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class BackupTest {
    private val day = LocalDate.of(2024, 2, 29)
    private val subscription = Subscription(
        1, "Café \"TV\"", "Plan", 1999, "LKR", BillingCycle.ANNUALLY, day, Category.MISC, -1, false, "TV",
    )
    private val loan = Loan(
        2, "Car", "Bank", LoanType.VEHICLE, 1_200_000, "USD", 900, 36, 38_160, day,
        listOf(LoanPayment(5, 2, day, 100, isExtra = true)),
    )
    private val backup = Backup(
        settings = UserSettings("Sam", "LKR", 5_000),
        subscriptions = listOf(subscription),
        loans = listOf(loan),
    )

    @Test
    fun `everything survives a round trip`() {
        assertEquals(backup, Backup.parse(backup.toJson()))
    }

    @Test
    fun `fields added by a later version are ignored`() {
        assertEquals(backup, Backup.parse(backup.toJson().replaceFirst("{", "{\"new\": 1,")))
    }

    @Test
    fun `files from before icons could be customised still load`() {
        val old = backup.toJson().lines().filterNot { "\"badge\"" in it }.joinToString("\n")
            .replace("\"isActive\": false,", "\"isActive\": false")
        assertEquals(backup.copy(subscriptions = listOf(subscription.copy(badge = null))), Backup.parse(old))
    }

    @Test
    fun `files that are not valid backups are rejected`() {
        listOf("", "hello", "{}", "[]", backup.toJson().dropLast(5)).forEach { assertNull(it, Backup.parse(it)) }
        listOf(
            backup.copy(version = 2),
            backup.copy(settings = UserSettings(currency = "???")),
            backup.copy(settings = UserSettings(budgetCents = -1)),
            backup.copy(subscriptions = listOf(subscription.copy(name = " "))),
            backup.copy(subscriptions = listOf(subscription.copy(amountCents = Long.MAX_VALUE))),
            backup.copy(subscriptions = listOf(subscription.copy(firstBillingDate = LocalDate.MIN))),
            backup.copy(subscriptions = listOf(subscription.copy(badge = "long"))),
            backup.copy(loans = listOf(loan.copy(termMonths = 0))),
            backup.copy(loans = listOf(loan.copy(annualRateBps = -1))),
            backup.copy(loans = listOf(loan.copy(payments = listOf(LoanPayment(1, 2, day, 0))))),
        ).forEach { assertNull(it.toString(), Backup.parse(it.toJson())) }
    }
}
