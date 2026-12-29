package lk.senevilabs.subztrack.features.loans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanPayment
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.data.model.PayoffPlan
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.FilledTextField
import lk.senevilabs.subztrack.ui.components.GhostButton
import lk.senevilabs.subztrack.ui.components.GradientButton
import lk.senevilabs.subztrack.ui.components.ProgressMeter
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.durationLabel
import lk.senevilabs.subztrack.ui.components.fullLabel
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import java.time.LocalDate

@Composable
fun LoanDetailScreen(
    state: LoanDetailUiState,
    onExtraInputChange: (String) -> Unit,
    onMarkPaid: () -> Unit,
    onAddExtraPayment: (Long) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var addingExtra by rememberSaveable { mutableStateOf(false) }

    ScreenScaffold(modifier = modifier) {
        item {
            AppTopBar(
                title = "Loans",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navigationContentDescription = "Back",
                onNavigationClick = onBack,
                onProfileClick = onOpenProfile,
            )
        }
        val loan = state.loan ?: return@ScreenScaffold

        item {
            ScreenHeader(
                eyebrow = loan.type.label.uppercase(),
                title = loan.name,
                subtitle = loan.lender.ifBlank { null },
            )
        }
        item { BalanceCard(loan) }
        if (!loan.isPaidOff) {
            item {
                Spacer(Modifier.height(Dimens.ItemGap))
                NextPaymentCard(loan, state.today, onMarkPaid, onAddExtra = { addingExtra = true })
            }
            item {
                Spacer(Modifier.height(Dimens.ItemGap))
                PayoffCard(loan, state, onExtraInputChange)
            }
        }
        if (loan.payments.isNotEmpty()) {
            item {
                Spacer(Modifier.height(Dimens.SectionGap))
                SectionLabel("PAYMENT HISTORY")
            }
            items(loan.payments.sortedByDescending { it.id }, key = { it.id }) { payment ->
                Spacer(Modifier.height(12.dp))
                PaymentRow(payment, loan.currency, onDelete = { onDeletePayment(payment.id) })
            }
        }
        item {
            Spacer(Modifier.height(Dimens.SectionGap))
            GhostButton(text = "Edit Loan", onClick = onEdit)
            Spacer(Modifier.height(Dimens.ItemGap))
            Text(
                text = "Balances and interest are estimates based on what you enter. Your " +
                    "lender's statement is the final word. SubzTrack does not offer loans.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (addingExtra) {
        ExtraPaymentDialog(
            onDismiss = { addingExtra = false },
            onConfirm = {
                addingExtra = false
                onAddExtraPayment(it)
            },
        )
    }
}

@Composable
private fun BalanceCard(loan: Loan) {
    SurfaceCard(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(Dimens.SectionGap),
    ) {
        SectionLabel(if (loan.isPaidOff) "PAID OFF" else "STILL TO PAY")
        Spacer(Modifier.height(8.dp))
        Text(
            text = Money.format(loan.balanceCents, loan.currency),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Dimens.ItemGap))
        ProgressMeter(loan.paidFraction)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${(loan.paidFraction * 100).toInt()}% of " +
                "${Money.format(loan.principalCents, loan.currency)} paid",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NextPaymentCard(
    loan: Loan,
    today: LocalDate,
    onMarkPaid: () -> Unit,
    onAddExtra: () -> Unit,
) {
    val due = loan.nextPaymentDate ?: return
    val isOverdue = due.isBefore(today)

    SurfaceCard {
        SectionLabel(
            text = if (isOverdue) "OVERDUE" else "NEXT PAYMENT",
            color = if (isOverdue) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Spacer(Modifier.height(8.dp))
        StatRow(due.fullLabel(), Money.format(loan.nextPaymentCents, loan.currency))
        Spacer(Modifier.height(Dimens.ItemGap))
        GradientButton(text = "Mark as Paid", onClick = onMarkPaid)
        TextButton(onClick = onAddExtra, modifier = Modifier.fillMaxWidth()) {
            Text("Add an extra payment", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun PayoffCard(
    loan: Loan,
    state: LoanDetailUiState,
    onExtraInputChange: (String) -> Unit,
) {
    SurfaceCard {
        SectionLabel("AT THIS RATE")
        Spacer(Modifier.height(8.dp))
        val plan = state.plan
        if (plan == null) {
            Text(
                text = "The monthly payment does not cover the interest, so this loan would never end.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        } else {
            StatRow("Time left", durationLabel(plan.months))
            Spacer(Modifier.height(8.dp))
            StatRow("Interest still to pay", Money.format(plan.totalInterestCents, loan.currency))
        }

        Spacer(Modifier.height(Dimens.SectionGap))
        SectionLabel("WHAT IF I PAY EXTRA EACH MONTH?")
        Spacer(Modifier.height(12.dp))
        FilledTextField(
            value = state.extraInput,
            onValueChange = onExtraInputChange,
            placeholder = "Extra per month (${loan.currency})",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        val faster = state.fasterPlan
        if (faster != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = savingsText(plan, faster, loan.currency),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

internal fun savingsText(plan: PayoffPlan?, faster: PayoffPlan, currency: String): String {
    if (plan == null) return "Paid off in ${durationLabel(faster.months)}."
    val months = plan.months - faster.months
    val interest = Money.format(plan.totalInterestCents - faster.totalInterestCents, currency)
    return if (months == 0) {
        "Saves $interest in interest."
    } else {
        "Done ${durationLabel(months)} sooner, saving $interest in interest."
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PaymentRow(payment: LoanPayment, currency: String, onDelete: () -> Unit) {
    SurfaceCard(
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(start = Dimens.ItemGap, top = 4.dp, bottom = 4.dp, end = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = Money.format(payment.amountCents, currency),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = payment.paidOn.fullLabel() + if (payment.isExtra) " • Extra" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove payment",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExtraPaymentDialog(onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val cents = Money.parseCents(input)?.takeIf { it > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = { Text("Extra payment") },
        text = {
            FilledTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = "0.00",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { cents?.let(onConfirm) }, enabled = cents != null) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewLoanDetail() {
    val today = LocalDate.of(2026, 10, 1)
    val loan = Loan(
        1, "Car Loan", "City Bank", LoanType.VEHICLE, 1_200_000, "USD", 900, 36, 38_160, today,
        listOf(LoanPayment(1, 1, today, 38_160)),
    )
    SubzTrackTheme {
        LoanDetailScreen(
            state = loanDetailState(loan, "50", today),
            onExtraInputChange = {}, onMarkPaid = {}, onAddExtraPayment = {}, onDeletePayment = {},
            onEdit = {}, onBack = {}, onOpenProfile = {},
        )
    }
}
