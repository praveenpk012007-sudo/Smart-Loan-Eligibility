package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.WorkOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.LoanEligibilityRules
import com.example.domain.LoanEligibilityRules.LoanInput
import com.example.domain.LoanEligibilityRules.StressTestResult
import com.example.domain.LoanEligibilityRules.StressTestScenario
import com.example.ui.components.AdaptiveWidthContainer
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.FintechCard
import com.example.ui.components.MetricBox
import com.example.ui.components.VerdictBadge
import com.example.ui.components.verdictAccentColor
import com.example.ui.components.verdictContainerColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StressTestScreen(
    input: LoanInput?,
    scenario: StressTestScenario,
    stressResult: StressTestResult?,
    onUpdateScenario: ((StressTestScenario) -> StressTestScenario) -> Unit,
    onResetScenario: () -> Unit,
    onNavigateBack: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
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
                        modifier = Modifier.testTag("stress_back_button")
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
                            text = "Repayment Stress Test",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Test real-life financial shocks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onResetScenario,
                        modifier = Modifier.testTag("stress_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset")
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        if (input == null || stressResult == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Run a loan check first to stress-test it.")
            }
            return@Scaffold
        }

        val (verdictBg, verdictOnBg) = verdictContainerColors(stressResult.verdict)
        val animatedBg by animateColorAsState(targetValue = verdictBg, label = "stressBg")
        val verdictAccent = verdictAccentColor(stressResult.verdict)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Verdict + Savings Survival Banner
            item {
                AdaptiveWidthContainer {
                    FintechCard(
                        containerColor = animatedBg,
                        borderColor = verdictAccent.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "STRESS VERDICT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = verdictOnBg.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                VerdictBadge(verdict = stressResult.verdict)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "SAVINGS WOULD LAST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val monthsText = if (stressResult.monthsSurvived >= 120.0) {
                                        "120+ mos"
                                    } else {
                                        "${LoanEligibilityRules.formatOneDecimal(stressResult.monthsSurvived)} mos"
                                    }
                                    Text(
                                        text = monthsText,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = verdictAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("stress_months_survived")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Stressed EMI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = LoanEligibilityRules.formatInr(stressResult.stressedNewEmi),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "EMI Ratio",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val ratioLabel = if (stressResult.stressedEmiRatio.isInfinite()) {
                                        "No Income"
                                    } else {
                                        "${(stressResult.stressedEmiRatio * 100).roundToInt()}%"
                                    }
                                    Text(
                                        text = ratioLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = verdictAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (stressResult.stressedSurplus >= 0) "Monthly Left" else "Shortfall",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = LoanEligibilityRules.formatInr(kotlin.math.abs(stressResult.stressedSurplus)),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = verdictAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        stressResult.summaryLines.forEach { line ->
                            Text(
                                text = "• $line",
                                style = MaterialTheme.typography.bodySmall,
                                color = verdictOnBg,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // 1. Income Drop Control
            item {
                AdaptiveWidthContainer {
                    StressShockCard(
                        icon = Icons.AutoMirrored.Rounded.TrendingDown,
                        title = "Income Drop",
                        subtitle = if (scenario.jobLossEnabled) {
                            "Overridden by Job Loss toggle (income ₹0)"
                        } else if (scenario.incomeDropEnabled) {
                            "Income reduced by ${scenario.incomeDropPercent}% -> ${LoanEligibilityRules.formatInr(stressResult.stressedIncome)}/mo"
                        } else {
                            "Simulate pay cut, lower bonus, or slower business"
                        },
                        checked = scenario.incomeDropEnabled && !scenario.jobLossEnabled,
                        switchEnabled = !scenario.jobLossEnabled,
                        onCheckedChange = { checked ->
                            onUpdateScenario { it.copy(incomeDropEnabled = checked) }
                        },
                        switchTestTag = "stress_income_drop_switch"
                    ) {
                        if (scenario.incomeDropEnabled && !scenario.jobLossEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Drop severity", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "-${scenario.incomeDropPercent}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = scenario.incomeDropPercent.toFloat(),
                                onValueChange = { value ->
                                    onUpdateScenario { it.copy(incomeDropPercent = (value / 5f).roundToInt() * 5) }
                                },
                                valueRange = 5f..60f,
                                steps = 10,
                                modifier = Modifier.testTag("stress_income_drop_slider")
                            )
                        }
                    }
                }
            }

            // 2. Job Loss Control
            item {
                AdaptiveWidthContainer {
                    StressShockCard(
                        icon = Icons.Rounded.WorkOff,
                        title = "Job Loss / Zero Income",
                        subtitle = if (scenario.jobLossEnabled) {
                            "Monthly income ₹0 • Savings of ${LoanEligibilityRules.formatInr(stressResult.effectiveSavings)} last ${LoanEligibilityRules.formatOneDecimal(stressResult.monthsSurvived)} months"
                        } else {
                            "Test how long your savings cover expenses + all EMIs"
                        },
                        checked = scenario.jobLossEnabled,
                        onCheckedChange = { checked ->
                            onUpdateScenario { it.copy(jobLossEnabled = checked) }
                        },
                        switchTestTag = "stress_job_loss_switch"
                    )
                }
            }

            // 3. Medical Expense Shock Control
            item {
                AdaptiveWidthContainer {
                    StressShockCard(
                        icon = Icons.Rounded.MedicalServices,
                        title = "Medical / Emergency Expense",
                        subtitle = if (scenario.medicalExpenseEnabled) {
                            "One-time shock of ${LoanEligibilityRules.formatInr(scenario.medicalExpenseAmount)} deducted from savings"
                        } else {
                            "Simulate an unexpected hospital or family emergency"
                        },
                        checked = scenario.medicalExpenseEnabled,
                        onCheckedChange = { checked ->
                            onUpdateScenario { it.copy(medicalExpenseEnabled = checked) }
                        },
                        switchTestTag = "stress_medical_switch"
                    ) {
                        if (scenario.medicalExpenseEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Emergency bill", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = LoanEligibilityRules.formatInr(scenario.medicalExpenseAmount),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = scenario.medicalExpenseAmount.toFloat(),
                                onValueChange = { value ->
                                    val snapped = ((value / 25_000f).roundToInt() * 25_000).toDouble()
                                    onUpdateScenario { it.copy(medicalExpenseAmount = snapped) }
                                },
                                valueRange = 25_000f..500_000f,
                                steps = 18,
                                modifier = Modifier.testTag("stress_medical_slider")
                            )
                        }
                    }
                }
            }

            // 4. Interest Rate Rise Control
            item {
                AdaptiveWidthContainer {
                    StressShockCard(
                        icon = Icons.Rounded.Percent,
                        title = "Interest Rate Rise",
                        subtitle = if (scenario.interestRateRiseEnabled) {
                            "Rate rises +${LoanEligibilityRules.formatRate(scenario.interestRateRisePercent)}% -> ${LoanEligibilityRules.formatRate(stressResult.stressedAnnualRate)}% p.a."
                        } else {
                            "Test floating-rate EMI increases"
                        },
                        checked = scenario.interestRateRiseEnabled,
                        onCheckedChange = { checked ->
                            onUpdateScenario { it.copy(interestRateRiseEnabled = checked) }
                        },
                        switchTestTag = "stress_rate_rise_switch"
                    ) {
                        if (scenario.interestRateRiseEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Rate hike", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "+${LoanEligibilityRules.formatRate(scenario.interestRateRisePercent)}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = scenario.interestRateRisePercent.toFloat(),
                                onValueChange = { value ->
                                    val snapped = (value * 2f).roundToInt() / 2.0
                                    onUpdateScenario { it.copy(interestRateRisePercent = snapped) }
                                },
                                valueRange = 0.5f..6.0f,
                                steps = 10,
                                modifier = Modifier.testTag("stress_rate_rise_slider")
                            )
                        }
                    }
                }
            }

            // Formula & Runway Reference
            item {
                AdaptiveWidthContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox(
                            label = "Remaining Savings",
                            value = LoanEligibilityRules.formatInr(stressResult.effectiveSavings),
                            subtitle = "Original: ${LoanEligibilityRules.formatInr(input.savings)}",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            label = "Monthly Burn (Job Loss)",
                            value = LoanEligibilityRules.formatInr(input.monthlyExpenses + stressResult.stressedTotalEmis),
                            subtitle = "Expenses + all EMIs",
                            modifier = Modifier.weight(1f)
                        )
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
private fun StressShockCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String,
    switchEnabled: Boolean = true,
    extraContent: @Composable () -> Unit = {}
) {
    FintechCard(
        borderColor = if (checked) {
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (checked) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = switchEnabled,
                modifier = Modifier.testTag(switchTestTag)
            )
        }
        extraContent()
    }
}
