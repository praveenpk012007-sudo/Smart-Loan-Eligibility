package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditScore
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.LoanEligibilityRules
import com.example.domain.LoanEligibilityRules.EmploymentType
import com.example.domain.LoanEligibilityRules.LoanType
import com.example.ui.components.AdaptiveWidthContainer
import com.example.ui.components.FintechCard
import com.example.ui.viewmodel.InputWizardState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputWizardScreen(
    state: InputWizardState,
    onMonthlyIncomeChanged: (String) -> Unit,
    onEmploymentTypeSelected: (EmploymentType) -> Unit,
    onCreditScoreChanged: (String) -> Unit,
    onExistingEmisChanged: (String) -> Unit,
    onMonthlyExpensesChanged: (String) -> Unit,
    onSavingsChanged: (String) -> Unit,
    onLoanTypeSelected: (LoanType) -> Unit,
    onLoanAmountChanged: (String) -> Unit,
    onInterestRateChanged: (String) -> Unit,
    onTenureMonthsChanged: (String) -> Unit,
    onBackStep: () -> Boolean,
    onNextStep: () -> Boolean,
    onSubmit: () -> Unit,
    onNavigateBackHome: () -> Unit
) {
    BackHandler {
        if (!onBackStep()) {
            onNavigateBackHome()
        }
    }

    val progress by animateFloatAsState(
        targetValue = state.currentStep / 3f,
        label = "wizardProgress"
    )

    val stepTitle = when (state.currentStep) {
        1 -> "Income & Credit Profile"
        2 -> "Monthly Obligations & Savings"
        else -> "Loan Request Details"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!onBackStep()) onNavigateBackHome()
                        },
                        modifier = Modifier.testTag("wizard_top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Step ${state.currentStep} of 3",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stepTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                AdaptiveWidthContainer {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!onBackStep()) onNavigateBackHome()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("wizard_back_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(if (state.currentStep == 1) "Cancel" else "Previous")
                        }

                        Button(
                            onClick = {
                                if (state.currentStep < 3) {
                                    onNextStep()
                                } else {
                                    onSubmit()
                                }
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .height(52.dp)
                                .testTag("wizard_next_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                text = if (state.currentStep < 3) "Continue" else "Check Safety",
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (state.currentStep < 3) {
                                    Icons.AutoMirrored.Rounded.ArrowForward
                                } else {
                                    Icons.Rounded.Check
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AdaptiveWidthContainer {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedContent(
                    targetState = state.currentStep,
                    label = "wizardStepContent"
                ) { step ->
                    when (step) {
                        1 -> StepOneIncomeCredit(
                            state = state,
                            onMonthlyIncomeChanged = onMonthlyIncomeChanged,
                            onEmploymentTypeSelected = onEmploymentTypeSelected,
                            onCreditScoreChanged = onCreditScoreChanged
                        )
                        2 -> StepTwoExpensesSavings(
                            state = state,
                            onExistingEmisChanged = onExistingEmisChanged,
                            onMonthlyExpensesChanged = onMonthlyExpensesChanged,
                            onSavingsChanged = onSavingsChanged
                        )
                        else -> StepThreeLoanDetails(
                            state = state,
                            onLoanTypeSelected = onLoanTypeSelected,
                            onLoanAmountChanged = onLoanAmountChanged,
                            onInterestRateChanged = onInterestRateChanged,
                            onTenureMonthsChanged = onTenureMonthsChanged
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepOneIncomeCredit(
    state: InputWizardState,
    onMonthlyIncomeChanged: (String) -> Unit,
    onEmploymentTypeSelected: (EmploymentType) -> Unit,
    onCreditScoreChanged: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FintechCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Payments,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Net Monthly Income",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your take-home monthly income after taxes. Minimum ₹15,000 is required for eligibility.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.monthlyIncomeText,
                onValueChange = onMonthlyIncomeChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_monthly_income"),
                label = { Text("Monthly Income (₹)") },
                placeholder = { Text("e.g. 75000") },
                prefix = { Text("₹ ") },
                singleLine = true,
                isError = state.monthlyIncomeError != null,
                supportingText = {
                    val error = state.monthlyIncomeError
                    val preview = state.monthlyIncomeText.toDoubleOrNull()?.let {
                        "Formatted: ${LoanEligibilityRules.formatInr(it)} / month"
                    }
                    Text(error ?: preview ?: "Enter monthly take-home amount")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
        }

        FintechCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Work,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Employment Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmploymentType.entries.forEach { type ->
                    FilterChip(
                        selected = state.employmentType == type,
                        onClick = { onEmploymentTypeSelected(type) },
                        label = { Text(type.label) },
                        modifier = Modifier.testTag("employment_chip_${type.name.lowercase()}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.employmentType.bandDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FintechCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CreditScore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Credit Score",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Type your score between 300 and 900. Scores 650+ qualify for baseline eligibility.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.creditScoreText,
                onValueChange = onCreditScoreChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_credit_score"),
                label = { Text("Credit Score (300–900)") },
                placeholder = { Text("e.g. 760") },
                singleLine = true,
                isError = state.creditScoreError != null,
                supportingText = {
                    val error = state.creditScoreError
                    val parsed = state.creditScoreText.toIntOrNull()
                    val band = when {
                        parsed == null -> "Enter a 3-digit score (300–900)"
                        parsed >= 800 -> "Band: Excellent (800–900)"
                        parsed >= 750 -> "Band: Very Good (750–799)"
                        parsed >= 700 -> "Band: Good (700–749)"
                        parsed >= 650 -> "Band: Fair (650–699)"
                        parsed >= 300 -> "Below 650 minimum threshold"
                        else -> "Must be 300–900"
                    }
                    Text(error ?: band)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )
        }
    }
}

@Composable
private fun StepTwoExpensesSavings(
    state: InputWizardState,
    onExistingEmisChanged: (String) -> Unit,
    onMonthlyExpensesChanged: (String) -> Unit,
    onSavingsChanged: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FintechCard {
            Text(
                text = "Existing Monthly EMIs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Total of any active loan EMIs you currently pay each month (enter 0 if none).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.existingEmisText,
                onValueChange = onExistingEmisChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_existing_emis"),
                label = { Text("Existing EMIs (₹ / month)") },
                placeholder = { Text("0") },
                prefix = { Text("₹ ") },
                singleLine = true,
                isError = state.existingEmisError != null,
                supportingText = {
                    val preview = state.existingEmisText.toDoubleOrNull()?.let {
                        LoanEligibilityRules.formatInr(it) + " / month"
                    }
                    Text(state.existingEmisError ?: preview ?: "Enter 0 if no ongoing EMIs")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
        }

        FintechCard {
            Text(
                text = "Monthly Living Expenses",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rent, groceries, utilities, family support, and regular bills.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.monthlyExpensesText,
                onValueChange = onMonthlyExpensesChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_monthly_expenses"),
                label = { Text("Monthly Expenses (₹)") },
                placeholder = { Text("e.g. 25000") },
                prefix = { Text("₹ ") },
                singleLine = true,
                isError = state.monthlyExpensesError != null,
                supportingText = {
                    val preview = state.monthlyExpensesText.toDoubleOrNull()?.let {
                        LoanEligibilityRules.formatInr(it) + " / month"
                    }
                    Text(state.monthlyExpensesError ?: preview ?: "Required for surplus & stress testing")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
        }

        FintechCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Savings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Liquid Emergency Savings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Cash, savings account, or FDs accessible during a job loss or medical shock.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.savingsText,
                onValueChange = onSavingsChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_savings"),
                label = { Text("Total Savings (₹)") },
                placeholder = { Text("e.g. 300000") },
                prefix = { Text("₹ ") },
                singleLine = true,
                isError = state.savingsError != null,
                supportingText = {
                    val preview = state.savingsText.toDoubleOrNull()?.let {
                        LoanEligibilityRules.formatInr(it)
                    }
                    Text(state.savingsError ?: preview ?: "Used to calculate emergency runway months")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepThreeLoanDetails(
    state: InputWizardState,
    onLoanTypeSelected: (LoanType) -> Unit,
    onLoanAmountChanged: (String) -> Unit,
    onInterestRateChanged: (String) -> Unit,
    onTenureMonthsChanged: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FintechCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Loan Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LoanType.entries.forEach { type ->
                    FilterChip(
                        selected = state.loanType == type,
                        onClick = { onLoanTypeSelected(type) },
                        label = { Text(type.label) },
                        modifier = Modifier.testTag("loan_type_chip_${type.name.lowercase()}")
                    )
                }
            }
        }

        FintechCard {
            Text(
                text = "Loan Amount, Rate & Tenure",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.loanAmountText,
                onValueChange = onLoanAmountChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_loan_amount"),
                label = { Text("Loan Amount (₹)") },
                placeholder = { Text("e.g. 500000") },
                prefix = { Text("₹ ") },
                singleLine = true,
                isError = state.loanAmountError != null,
                supportingText = {
                    val preview = state.loanAmountText.toDoubleOrNull()?.let {
                        LoanEligibilityRules.formatInr(it)
                    }
                    Text(state.loanAmountError ?: preview ?: "Principal amount you plan to borrow")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = state.interestRateText,
                onValueChange = onInterestRateChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_interest_rate"),
                label = { Text("Annual Interest Rate (% p.a.)") },
                placeholder = { Text("e.g. 11.5") },
                suffix = { Text("% p.a.") },
                singleLine = true,
                isError = state.interestRateError != null,
                supportingText = {
                    Text(state.interestRateError ?: "Supports 0% or higher annual interest rates")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = state.tenureMonthsText,
                onValueChange = onTenureMonthsChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_tenure_months"),
                label = { Text("Tenure (in months)") },
                placeholder = { Text("e.g. 36") },
                suffix = { Text("months") },
                singleLine = true,
                isError = state.tenureMonthsError != null,
                supportingText = {
                    val months = state.tenureMonthsText.toIntOrNull()
                    val yearsLabel = if (months != null && months > 0) {
                        val yrs = LoanEligibilityRules.formatOneDecimal(months / 12.0)
                        "$months months ($yrs years)"
                    } else {
                        "1 to 360 months"
                    }
                    Text(state.tenureMonthsError ?: yearsLabel)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(12, 24, 36, 60, 120, 240).forEach { preset ->
                    FilterChip(
                        selected = state.tenureMonthsText == preset.toString(),
                        onClick = { onTenureMonthsChanged(preset.toString()) },
                        label = { Text("${preset}m") }
                    )
                }
            }
        }
    }
}
