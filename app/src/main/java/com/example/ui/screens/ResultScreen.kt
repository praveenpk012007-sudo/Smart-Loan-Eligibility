package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.LoanEligibilityRules
import com.example.domain.LoanEligibilityRules.LoanEvaluationResult
import com.example.domain.LoanEligibilityRules.LoanInput
import com.example.ui.components.AdaptiveWidthContainer
import com.example.ui.components.AnimatedScoreGauge
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.EligibilityPill
import com.example.ui.components.FintechCard
import com.example.ui.components.MetricBox
import com.example.ui.components.ScoreBandRow
import com.example.ui.components.VerdictBadge
import com.example.ui.components.verdictAccentColor
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    input: LoanInput?,
    result: LoanEvaluationResult?,
    onNavigateBack: () -> Unit,
    onEditInputs: (LoanInput) -> Unit,
    onOpenStressTest: () -> Unit,
    onOpenSaferOption: () -> Unit,
    onOpenCompare: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val semantic = LocalSemanticColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("result_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Text(
                        text = "Eligibility & Safety Report",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (input != null) {
                        IconButton(
                            onClick = { onEditInputs(input) },
                            modifier = Modifier.testTag("result_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit inputs"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        if (input == null || result == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No loan check selected.",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            return@Scaffold
        }

        val verdictColor = verdictAccentColor(result.verdict)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Verdict + Animated Score Gauge
            item {
                AdaptiveWidthContainer {
                    FintechCard(borderColor = verdictColor.copy(alpha = 0.35f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = input.loanType.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = LoanEligibilityRules.formatInr(input.loanAmount),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${LoanEligibilityRules.formatRate(input.annualInterestRate)}% p.a. • ${input.tenureMonths} months",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            EligibilityPill(isEligible = result.isEligible)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedScoreGauge(
                                score = result.scoreBreakdown.totalScore,
                                verdict = result.verdict
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = result.verdict.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onOpenStressTest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("result_stress_test_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Run Stress Test",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Prominent Loan Amount Based on Details Card when Not Eligible
            if (!result.isEligible) {
                item {
                    AdaptiveWidthContainer {
                        NotEligibleLoanAmountCard(
                            input = input,
                            result = result,
                            onOpenSaferOption = onOpenSaferOption,
                            onEditInputs = { onEditInputs(input) }
                        )
                    }
                }
            }

            // Core Financial Numbers Grid
            item {
                AdaptiveWidthContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricBox(
                                label = "Monthly EMI",
                                value = LoanEligibilityRules.formatInr(result.monthlyEmi),
                                subtitle = "New loan only",
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Total Interest",
                                value = LoanEligibilityRules.formatInr(result.totalInterest),
                                subtitle = "Over ${input.tenureMonths}m",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricBox(
                                label = "Max Eligible Amount",
                                value = LoanEligibilityRules.formatInr(result.maxEligibleAmount),
                                subtitle = "Safe cap: ${LoanEligibilityRules.formatInr(result.maxSafeAmount)}",
                                modifier = Modifier.weight(1f)
                            )
                            val ratioPct = if (result.emiRatio.isInfinite()) {
                                ">100%"
                            } else {
                                "${(result.emiRatio * 100).roundToInt()}%"
                            }
                            val surplusColor = if (result.monthlySurplus > 0) semantic.safe else semantic.risky
                            MetricBox(
                                label = "EMI Ratio • Surplus",
                                value = ratioPct,
                                subtitle = if (result.monthlySurplus >= 0) {
                                    "Left: ${LoanEligibilityRules.formatInr(result.monthlySurplus)}/mo"
                                } else {
                                    "Shortfall: ${LoanEligibilityRules.formatInr(-result.monthlySurplus)}/mo"
                                },
                                valueColor = verdictColor,
                                modifier = Modifier.weight(1f)
                            )
                            // keep surplusColor used softly if needed or keep clean
                            val unused = surplusColor
                        }
                    }
                }
            }

            // Plain Language Reasons
            item {
                AdaptiveWidthContainer {
                    FintechCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "Why You Got This Result",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            result.plainLanguageReasons.forEach { reason ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = verdictColor,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                    )
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 100-Point Score Breakdown
            item {
                AdaptiveWidthContainer {
                    val bd = result.scoreBreakdown
                    FintechCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Score Breakdown",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${bd.totalScore} / 100",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            ScoreBandRow(
                                title = "EMI-to-Income Ratio",
                                points = bd.emiRatioScore,
                                maxPoints = LoanEligibilityRules.WEIGHT_EMI_RATIO,
                                bandDescription = bd.emiRatioBand,
                                barColor = MaterialTheme.colorScheme.secondary
                            )
                            ScoreBandRow(
                                title = "Credit Score",
                                points = bd.creditScorePoints,
                                maxPoints = LoanEligibilityRules.WEIGHT_CREDIT_SCORE,
                                bandDescription = bd.creditScoreBand,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                            ScoreBandRow(
                                title = "Employment Stability",
                                points = bd.employmentScore,
                                maxPoints = LoanEligibilityRules.WEIGHT_EMPLOYMENT,
                                bandDescription = bd.employmentBand,
                                barColor = MaterialTheme.colorScheme.tertiary
                            )
                            ScoreBandRow(
                                title = "Emergency Savings Buffer",
                                points = bd.savingsScore,
                                maxPoints = LoanEligibilityRules.WEIGHT_SAVINGS,
                                bandDescription = bd.savingsBand,
                                barColor = semantic.safe
                            )
                        }
                    }
                }
            }

            // Quick Next Actions
            item {
                AdaptiveWidthContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenSaferOption,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("result_safer_option_button"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Safer Option")
                        }
                        FilledTonalButton(
                            onClick = onOpenCompare,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("result_compare_button"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Balance,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compare")
                        }
                    }
                }
            }

            item {
                AdaptiveWidthContainer {
                    DisclaimerBanner()
                }
            }
        }
    }
}

@Composable
private fun NotEligibleLoanAmountCard(
    input: LoanInput,
    result: LoanEvaluationResult,
    onOpenSaferOption: () -> Unit,
    onEditInputs: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val hasEligibleCap = result.maxEligibleAmount > 0.0
    val hasIncomeCapacity = result.incomeBasedCapacityAmount > 0.0

    FintechCard(
        modifier = Modifier.testTag("not_eligible_loan_amount_card"),
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
    ) {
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
                text = "Loan Amount Based on Your Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (hasEligibleCap) {
            Text(
                text = "You requested ${LoanEligibilityRules.formatInr(input.loanAmount)}, which exceeds the 50% EMI cap. Based on your ${LoanEligibilityRules.formatInr(input.monthlyIncome)}/mo income, ${LoanEligibilityRules.formatInr(input.existingEmis)} existing EMIs, ${LoanEligibilityRules.formatRate(input.annualInterestRate)}% rate, and ${input.tenureMonths} months tenure:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Max Eligible Amount",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = LoanEligibilityRules.formatInr(result.maxEligibleAmount),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Up to 50% EMI ratio",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = semantic.safeContainer.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Recommended Safe",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.onSafeContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = LoanEligibilityRules.formatInr(result.maxSafeAmount),
                            style = MaterialTheme.typography.titleLarge,
                            color = semantic.safe,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "<=40% EMI + surplus",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.onSafeContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onOpenSaferOption,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("not_eligible_safer_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoFixHigh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Compare Safer Amount & Tenure")
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Current Eligible Loan Amount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹0",
                        style = MaterialTheme.typography.headlineSmall,
                        color = semantic.risky,
                        fontWeight = FontWeight.Bold
                    )
                    if (result.ineligibilityReasons.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.ineligibilityReasons.first(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (hasIncomeCapacity) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Estimated Capacity Once Criteria Are Met",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Up to ${LoanEligibilityRules.formatInr(result.incomeBasedCapacityAmount)} (Safe: ${LoanEligibilityRules.formatInr(result.incomeBasedSafeAmount)})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Calculated from your ${LoanEligibilityRules.formatInr(input.monthlyIncome)}/mo income, ${LoanEligibilityRules.formatInr(input.existingEmis)} existing EMIs, ${LoanEligibilityRules.formatRate(input.annualInterestRate)}% rate & ${input.tenureMonths}m tenure.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onEditInputs,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("not_eligible_edit_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Adjust Loan Details")
            }
        }
    }
}

