package lk.senevilabs.subztrack.features.loans

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import lk.senevilabs.subztrack.data.model.LoanType
import lk.senevilabs.subztrack.data.model.Money
import lk.senevilabs.subztrack.ui.components.AmountField
import lk.senevilabs.subztrack.ui.components.AppTopBar
import lk.senevilabs.subztrack.ui.components.ChipRow
import lk.senevilabs.subztrack.ui.components.DateField
import lk.senevilabs.subztrack.ui.components.DeleteButton
import lk.senevilabs.subztrack.ui.components.FilledTextField
import lk.senevilabs.subztrack.ui.components.FormCard
import lk.senevilabs.subztrack.ui.components.GradientButton
import lk.senevilabs.subztrack.ui.components.ScreenHeader
import lk.senevilabs.subztrack.ui.components.ScreenScaffold
import lk.senevilabs.subztrack.ui.components.label
import lk.senevilabs.subztrack.ui.theme.Dimens
import lk.senevilabs.subztrack.ui.theme.SubzTrackTheme

@Composable
fun LoanFormScreen(
    state: LoanFormUiState,
    onChange: (LoanFormUiState.() -> LoanFormUiState) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    fun error(message: String?) = message.takeIf { state.showErrors }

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
        item {
            ScreenHeader(
                title = if (state.isEditing) "Edit Loan" else "Add Loan",
                subtitle = "Already paying it? Enter what is left, not the original amount.",
            )
        }
        item {
            FormCard("LOAN", error = error(state.nameError)) {
                FilledTextField(
                    value = state.name,
                    onValueChange = { onChange { copy(name = it) } },
                    placeholder = "Name, such as Car loan",
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                FilledTextField(
                    value = state.lender,
                    onValueChange = { onChange { copy(lender = it) } },
                    placeholder = "Lender (optional)",
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                ChipRow(
                    options = LoanType.entries,
                    selected = state.type,
                    label = { it.label },
                    onSelect = { onChange { copy(type = it) } },
                )
            }
        }
        item {
            FormCard("AMOUNT LEFT TO PAY", error = error(state.amountError)) {
                AmountField(
                    amount = state.amount,
                    onAmountChange = { onChange { copy(amount = it) } },
                    currency = state.currency,
                    onCurrencyChange = { onChange { copy(currency = it) } },
                )
            }
        }
        item {
            FormCard("INTEREST RATE PER YEAR (%)", error = error(state.rateError)) {
                FilledTextField(
                    value = state.rate,
                    onValueChange = { onChange { copy(rate = it) } },
                    placeholder = "0 if interest-free",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            FormCard("MONTHS LEFT", error = error(state.termError)) {
                FilledTextField(
                    value = state.term,
                    onValueChange = { onChange { copy(term = it) } },
                    placeholder = "Such as 24",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            FormCard("MONTHLY PAYMENT", error = error(state.paymentError)) {
                FilledTextField(
                    value = state.payment,
                    onValueChange = { onChange { copy(payment = it) } },
                    placeholder = state.calculatedPaymentCents
                        ?.let { "${Money.format(it, state.currency)} (calculated)" }
                        ?: "Leave blank to calculate",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            FormCard(if (state.isEditing) "FIRST PAYMENT DATE" else "NEXT PAYMENT DATE") {
                DateField(state.firstPaymentDate, { onChange { copy(firstPaymentDate = it) } })
            }
        }
        item {
            Spacer(Modifier.height(Dimens.ItemGap))
            GradientButton(text = if (state.isEditing) "Save Changes" else "Add Loan", onClick = onSave)
        }
        if (state.isEditing) {
            item {
                Spacer(Modifier.height(8.dp))
                DeleteButton(
                    text = "Delete loan",
                    warning = "This also removes its payment history from SubzTrack.",
                    onDelete = onDelete,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLoanForm() {
    SubzTrackTheme {
        LoanFormScreen(
            state = LoanFormUiState(name = "Car loan", amount = "12000", rate = "9", term = "36"),
            onChange = {}, onSave = {}, onDelete = {}, onBack = {}, onOpenProfile = {},
        )
    }
}
