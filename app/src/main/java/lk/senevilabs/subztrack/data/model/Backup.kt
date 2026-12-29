package lk.senevilabs.subztrack.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

/** Everything the user has entered, as one JSON file they can keep. */
@Serializable
data class Backup(
    val version: Int = CurrentVersion,
    val settings: UserSettings,
    val subscriptions: List<Subscription>,
    val loans: List<Loan>,
) {
    fun toJson(): String = format.encodeToString(serializer(), this)

    companion object {
        const val CurrentVersion = 1
        private const val MaxCents = 99_999_999_999_999L
        private val Dates = LocalDate.of(1900, 1, 1)..LocalDate.of(2200, 1, 1)
        private val format = Json {
            prettyPrint = true
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

        /**
         * Null unless every value is one the forms would accept. The file can come from
         * anywhere, and one absurd number would otherwise crash the app on every start.
         */
        fun parse(json: String): Backup? = runCatching { format.decodeFromString(serializer(), json) }
            .getOrNull()
            ?.takeIf { it.isValid() }

        private fun Backup.isValid() = version == CurrentVersion &&
            settings.currency in Currencies.supported &&
            settings.budgetCents in 0..MaxCents &&
            subscriptions.all {
                it.name.isNotBlank() && it.amountCents in 1..MaxCents &&
                    it.currency in Currencies.supported && it.firstBillingDate in Dates &&
                    (it.badge == null || it.badge.isNotBlank() && it.badge == it.badge.takeBadge())
            } &&
            loans.all { loan ->
                loan.name.isNotBlank() && loan.principalCents in 1..MaxCents &&
                    loan.paymentCents in 1..MaxCents && loan.currency in Currencies.supported &&
                    loan.annualRateBps in 0..Loan.MaxRateBps && loan.termMonths in 1..Loan.MaxTermMonths &&
                    loan.firstPaymentDate in Dates &&
                    loan.payments.all { it.amountCents in 1..MaxCents && it.paidOn in Dates }
            }
    }
}
