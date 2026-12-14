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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.LoanEligibilityRules
import com.example.domain.LoanEligibilityRules.LoanEvaluationResult
import com.example.domain.LoanEligibilityRules.LoanInput
import com.example.domain.LoanEligibilityRules.SaferOption
import com.example.ui.components.AdaptiveWidthContainer
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.FintechCard
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaferOptionScreen(
    input: LoanInput?,
    originalResult: LoanEvaluationResult?,
    saferOptions: List<SaferOption>,
    onNavigateBack: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val semantic = LocalSemanticColors.current
    var selectedOptionIndex by remember { mutableIntStateOf(0) }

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
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("safer_back_button")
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
                            text = "Safer Loan Options",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Side-by-side comparison",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        if (input == null || originalResult == null || saferOptions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Run a loan check first to explore safer options.")
            }
            return@Scaffold
        }

        val activeOption = saferOptions.getOrElse(selectedOptionIndex) { saferOptions.first() }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Strategy Switcher Chips
            item {
                AdaptiveWidthContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        saferOptions.forEachIndexed { index, option ->
                            FilterChip(
                                selected = selectedOptionIndex == index,
                                onClick = { selectedOptionIndex = index },
                                label = { Text(option.strategyTitle) },
                                modifier = Modifier.testTag("safer_strategy_chip_$index")
                            )
                        }
                    }
                }
            }

            // Recommendation Summary Card
            item {
                AdaptiveWidthContainer {
                    FintechCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = activeOption.strategyTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activeOption.strategySubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Monthly EMI change pill
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (activeOption.monthlyEmiSavings >= 0) "Monthly EMI Relief" else "Monthly EMI Change",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val emiDiff = activeOption.monthlyEmiSavings
                                    val emiDiffText = if (emiDiff >= 0) {
                                        "-${LoanEligibilityRules.formatInr(emiDiff)}/mo"
                                    } else {
                                        "+${LoanEligibilityRules.formatInr(-emiDiff)}/mo"
                                    }
                                    Text(
                                        text = emiDiffText,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (emiDiff >= 0) semantic.safe else semantic.tight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Extra Interest / Saved Interest pill
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    val isExtra = activeOption.extraInterestDelta > 0.5
                                    Text(
                                        text = if (isExtra) "Extra Interest Cost" else "Total Interest Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val deltaText = if (isExtra) {
                                        "+${LoanEligibilityRules.formatInr(activeOption.extraInterestDelta)}"
                                    } else {
                                        LoanEligibilityRules.formatInr(abs(activeOption.extraInterestDelta))
                                    }
                                    Text(
                                        text = deltaText,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isExtra) semantic.tight else semantic.safe,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Side-by-Side Comparison Table
            item {
                AdaptiveWidthContainer {
                    FintechCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Metric",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.1f)
                            )
                            Text(
                                text = "Original",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Safer",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        ComparisonRow(
                            label = "Loan Amount",
                            original = LoanEligibilityRules.formatInr(input.loanAmount),
                            safer = LoanEligibilityRules.formatInr(activeOption.suggestedAmount)
                        )
                        ComparisonRow(
                            label = "Tenure",
                            original = "${input.tenureMonths} mos",
                            safer = "${activeOption.suggestedTenureMonths} mos"
                        )
                        ComparisonRow(
                            label = "Monthly EMI",
                            original = LoanEligibilityRules.formatInr(originalResult.monthlyEmi),
                            safer = LoanEligibilityRules.formatInr(activeOption.suggestedEmi)
                        )
                        ComparisonRow(
                            label = "EMI Ratio",
                            original = if (originalResult.emiRatio.isInfinite()) ">100%" else "${(originalResult.emiRatio * 100).roundToInt()}%",
                            safer = if (activeOption.suggestedEmiRatio.isInfinite()) ">100%" else "${(activeOption.suggestedEmiRatio * 100).roundToInt()}%"
                        )
                        ComparisonRow(
                            label = "Monthly Surplus",
                            original = LoanEligibilityRules.formatInr(originalResult.monthlySurplus),
                            safer = LoanEligibilityRules.formatInr(activeOption.suggestedSurplus)
                        )
                        ComparisonRow(
                            label = "Total Interest",
                            original = LoanEligibilityRules.formatInr(originalResult.totalInterest),
                            safer = LoanEligibilityRules.formatInr(activeOption.suggestedTotalInterest),
                            showDivider = false
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Original Verdict",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                VerdictBadge(verdict = originalResult.verdict)
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Safer Verdict",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                VerdictBadge(verdict = activeOption.suggestedVerdict)
                            }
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
private fun ComparisonRow(
    label: String,
    original: String,
    safer: String,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1.1f)
            )
            Text(
                text = original,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = safer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        }
    }
}
