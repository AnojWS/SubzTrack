package lk.senevilabs.subztrack.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.LoanType
import java.time.LocalDate

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val lender: String,
    val type: LoanType,
    val principalCents: Long,
    val currency: String,
    val annualRateBps: Int,
    val termMonths: Int,
    val paymentCents: Long,
    val firstPaymentDate: LocalDate,
)

@Entity(
    tableName = "loan_payments",
    foreignKeys = [
        ForeignKey(
            entity = LoanEntity::class,
            parentColumns = ["id"],
            childColumns = ["loanId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("loanId")],
)
data class LoanPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val loanId: Long,
    val paidOn: LocalDate,
    val amountCents: Long,
    val isExtra: Boolean,
)

data class LoanWithPayments(
    @Embedded val loan: LoanEntity,
    @Relation(parentColumn = "id", entityColumn = "loanId") val payments: List<LoanPaymentEntity>,
)

fun LoanWithPayments.toModel() = Loan(
    id = loan.id,
    name = loan.name,
    lender = loan.lender,
    type = loan.type,
    principalCents = loan.principalCents,
    currency = loan.currency,
    annualRateBps = loan.annualRateBps,
    termMonths = loan.termMonths,
    paymentCents = loan.paymentCents,
    firstPaymentDate = loan.firstPaymentDate,
    payments = payments.map { LoanPayment(it.id, it.loanId, it.paidOn, it.amountCents, it.isExtra) },
)

/** Payments are written separately, through [LoanDao.addPayment]. */
fun Loan.toEntity() = LoanEntity(
    id, name, lender, type, principalCents, currency, annualRateBps, termMonths, paymentCents,
    firstPaymentDate,
)

fun LoanPayment.toEntity() = LoanPaymentEntity(id, loanId, paidOn, amountCents, isExtra)
