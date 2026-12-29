package lk.senevilabs.subztrack.features.loans

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.Loan
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.ui.components.AddFab
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.EmptyState
import lk.senevilabs.subztrack.ui.components.MediaRow
import lk.senevilabs.subztrack.ui.components.ProgressMeter
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.SectionLabel
import lk.senevilabs.subztrack.ui.components.ServiceAvatar
import lk.senevilabs.subztrack.ui.components.SurfaceCard
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.components.shortLabel
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme
import java.time.LocalDate

@Composable
fun LoansScreen(
    state: LoansUiState,
    onAddLoan: () -> Unit,
    onOpenLoan: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = Dimens.ScreenGutter,
            end = Dimens.ScreenGutter,
            top = 40.dp,
            bottom = 96.dp, // clears the floating action button
        ),
        floatingActionButton = { AddFab("Add Loan", onAddLoan) },
    ) {
        item {
            AppTopBar(
                title = "Loans",
                navigationIcon = Icons.Default.Menu,
                navigationContentDescription = "Menu",
                onNavigationClick = { /* No drawer yet. */ },
                onProfileClick = onOpenProfile,
            )
        }
        item {
            ScreenHeader(
                title = "Your Loans",
                subtitle = "Track what you owe and when it ends.",
            )
        }
        if (state.isLoading) return@ScreenScaffold

        if (state.owed.isNotEmpty()) {
            item {
                SurfaceCard(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentPadding = PaddingValues(Dimens.SectionGap),
                ) {
                    SectionLabel("STILL TO PAY", color = MaterialTheme.colorScheme.primary)
                    state.owed.forEach { (currency, cents) ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = Money.format(cents, currency),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        if (state.loans.isEmpty()) {
            item {
                EmptyState(
                    title = "No loans yet",
                    message = "Tap + to add a loan or an installment plan. SubzTrack only keeps " +
                        "track of it for you: it does not lend money.",
                )
            }
        }
        items(state.loans, key = { it.id }) { loan ->
            Spacer(Modifier.height(Dimens.ItemGap))
            LoanCard(loan = loan, today = state.today, onClick = { onOpenLoan(loan.id) })
        }
    }
}

@Composable
private fun LoanCard(
    loan: Loan,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val due = loan.nextPaymentDate
    val isOverdue = due != null && due.isBefore(today)

    SurfaceCard(modifier = modifier, onClick = onClick) {
        MediaRow(
            title = loan.name,
            subtitle = loan.lender.ifBlank { loan.type.label },
            titleStyle = MaterialTheme.typography.titleMedium,
            leading = { ServiceAvatar(name = loan.name, color = MaterialTheme.colorScheme.primary) },
            trailing = {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Money.format(loan.balanceCents, loan.currency),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    SectionLabel(
                        text = when {
                            due == null -> "PAID OFF"
                            isOverdue -> "OVERDUE ${due.shortLabel()}"
                            else -> "DUE ${due.shortLabel()}"
                        },
                        color = if (isOverdue) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            },
        )
        Spacer(Modifier.height(Dimens.ItemGap))
        ProgressMeter(loan.paidFraction)
    }
}

/** How much of the starting balance is gone. */
internal val Loan.paidFraction: Float
    get() = 1f - (balanceCents.toDouble() / principalCents).toFloat()

@Preview(showBackground = true)
@Composable
private fun PreviewLoans() {
    val today = LocalDate.of(2026, 10, 1)
    val loan = Loan(
        1, "Car Loan", "City Bank", LoanType.VEHICLE, 1_200_000, "USD", 900, 36, 38_160, today,
    )
    SubzTrackTheme {
        LoansScreen(loansState(listOf(loan), today), onAddLoan = {}, onOpenLoan = {}, onOpenProfile = {})
    }
}
