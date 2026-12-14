package com.example.domain

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Central source of truth for all Smart Loan Eligibility Checker calculations,
 * thresholds, scoring bands, stress-testing formulas, safer alternatives,
 * sample offer comparisons, and Indian Rupee formatting.
 *
 * Edit the constants or functions in this file to tune eligibility rules.
 */
object LoanEligibilityRules {

    // ── Eligibility Thresholds ────────────────────────────────────────────────
    const val MIN_ELIGIBLE_INCOME = 15_000.0
    const val MIN_ELIGIBLE_CREDIT_SCORE = 650
    const val MAX_CREDIT_SCORE = 900
    const val MIN_CREDIT_SCORE = 300
    const val MAX_ELIGIBLE_EMI_RATIO = 0.50
    const val SAFE_EMI_RATIO = 0.40
    const val MAX_TENURE_MONTHS = 360

    // ── Score Weights (Sum = 100) ─────────────────────────────────────────────
    const val WEIGHT_EMI_RATIO = 40
    const val WEIGHT_CREDIT_SCORE = 30
    const val WEIGHT_EMPLOYMENT = 15
    const val WEIGHT_SAVINGS = 15

    // ── Domain Enums ──────────────────────────────────────────────────────────
    enum class EmploymentType(
        val label: String,
        val scorePoints: Int,
        val bandDescription: String
    ) {
        SALARIED("Salaried", 15, "Stable fixed monthly income (15/15)"),
        BUSINESS_OWNER("Business Owner", 12, "Established business cashflow (12/15)"),
        SELF_EMPLOYED("Self-Employed", 10, "Independent professional income (10/15)"),
        FREELANCER("Freelancer", 8, "Variable project income (8/15)"),
        UNEMPLOYED("Unemployed", 0, "No active income source (0/15)")
    }

    enum class LoanType(
        val label: String,
        val suggestedRate: Double,
        val suggestedTenureMonths: Int,
        val typicalAmount: Double
    ) {
        HOME("Home Loan", 8.65, 240, 3_500_000.0),
        PERSONAL("Personal Loan", 12.50, 36, 300_000.0),
        CAR("Car Loan", 9.25, 60, 800_000.0),
        EDUCATION("Education Loan", 10.25, 84, 1_000_000.0),
        BUSINESS("Business Loan", 14.00, 48, 1_200_000.0)
    }

    enum class SafetyVerdict(val label: String, val summary: String) {
        SAFE("Safe", "Comfortable repayment load with positive monthly surplus."),
        TIGHT("Tight", "Manageable, but leaves limited margin for surprises."),
        RISKY("Risky", "EMI ratio exceeds 50% or leaves no surplus after expenses.")
    }

    // ── Input & Result Models ─────────────────────────────────────────────────
    data class LoanInput(
        val monthlyIncome: Double,
        val employmentType: EmploymentType,
        val creditScore: Int,
        val existingEmis: Double,
        val monthlyExpenses: Double,
        val savings: Double,
        val loanType: LoanType,
        val loanAmount: Double,
        val annualInterestRate: Double,
        val tenureMonths: Int
    )

    data class ScoreBreakdown(
        val emiRatioScore: Int,
        val emiRatioBand: String,
        val creditScorePoints: Int,
        val creditScoreBand: String,
        val employmentScore: Int,
        val employmentBand: String,
        val savingsScore: Int,
        val savingsBand: String
    ) {
        val totalScore: Int
            get() = emiRatioScore + creditScorePoints + employmentScore + savingsScore
    }

    data class LoanEvaluationResult(
        val isEligible: Boolean,
        val ineligibilityReasons: List<String>,
        val verdict: SafetyVerdict,
        val monthlyEmi: Double,
        val totalPayment: Double,
        val totalInterest: Double,
        val emiRatio: Double,
        val monthlySurplus: Double,
        val maxEligibleAmount: Double,
        val maxSafeAmount: Double,
        val incomeBasedCapacityAmount: Double,
        val incomeBasedSafeAmount: Double,
        val savingsRunwayMonths: Double,
        val scoreBreakdown: ScoreBreakdown,
        val plainLanguageReasons: List<String>
    )

    data class StressTestScenario(
        val incomeDropEnabled: Boolean = false,
        val incomeDropPercent: Int = 20,
        val jobLossEnabled: Boolean = false,
        val medicalExpenseEnabled: Boolean = false,
        val medicalExpenseAmount: Double = 100_000.0,
        val interestRateRiseEnabled: Boolean = false,
        val interestRateRisePercent: Double = 2.0
    )

    data class StressTestResult(
        val stressedIncome: Double,
        val stressedAnnualRate: Double,
        val stressedNewEmi: Double,
        val stressedTotalEmis: Double,
        val stressedEmiRatio: Double,
        val stressedSurplus: Double,
        val effectiveSavings: Double,
        val monthsSurvived: Double,
        val verdict: SafetyVerdict,
        val summaryLines: List<String>
    )

    data class SaferOption(
        val strategyTitle: String,
        val strategySubtitle: String,
        val suggestedAmount: Double,
        val suggestedTenureMonths: Int,
        val suggestedEmi: Double,
        val suggestedEmiRatio: Double,
        val suggestedSurplus: Double,
        val suggestedTotalInterest: Double,
        val extraInterestDelta: Double,
        val monthlyEmiSavings: Double,
        val suggestedVerdict: SafetyVerdict,
        val isAlreadySafe: Boolean
    )

    data class SampleLoanOffer(
        val rank: Int,
        val lenderName: String,
        val planTag: String,
        val annualRate: Double,
        val processingFeePercent: Double,
        val processingFeeAmount: Double,
        val monthlyEmi: Double,
        val totalInterest: Double,
        val totalCost: Double
    )

    // ── Core Financial Formulas ───────────────────────────────────────────────

    /**
     * Standard reducing-balance EMI formula:
     * EMI = P * r * (1 + r)^n / ((1 + r)^n - 1), where r = annualRate / 1200.
     * Handles r = 0 cleanly as principal / tenureMonths.
     */
    fun calculateEmi(
        principal: Double,
        annualInterestRate: Double,
        tenureMonths: Int
    ): Double {
        if (principal <= 0.0 || tenureMonths <= 0) return 0.0
        val r = annualInterestRate / 1200.0
        if (r <= 0.0) {
            return principal / tenureMonths.toDouble()
        }
        val factor = (1.0 + r).pow(tenureMonths.toDouble())
        val denominator = factor - 1.0
        if (denominator <= 0.0) return principal / tenureMonths.toDouble()
        return principal * r * factor / denominator
    }

    /**
     * Reverse EMI formula: maximum principal affordable for a target monthly EMI.
     */
    fun calculateMaxPrincipalForEmi(
        targetEmi: Double,
        annualInterestRate: Double,
        tenureMonths: Int
    ): Double {
        if (targetEmi <= 0.0 || tenureMonths <= 0) return 0.0
        val r = annualInterestRate / 1200.0
        if (r <= 0.0) {
            return targetEmi * tenureMonths.toDouble()
        }
        val factor = (1.0 + r).pow(tenureMonths.toDouble())
        return targetEmi * (factor - 1.0) / (r * factor)
    }

    /**
     * EMI ratio = (existing EMIs + new EMI) / monthly income.
     * Returns Double.POSITIVE_INFINITY if income <= 0 and total EMI > 0.
     */
    fun calculateEmiRatio(
        existingEmis: Double,
        newEmi: Double,
        monthlyIncome: Double
    ): Double {
        val totalEmis = max(0.0, existingEmis) + max(0.0, newEmi)
        if (monthlyIncome <= 0.0) {
            return if (totalEmis > 0.0) Double.POSITIVE_INFINITY else 0.0
        }
        return totalEmis / monthlyIncome
    }

    /**
     * Determines Safe, Tight, or Risky verdict:
     * - Safe: ratio <= 40% AND money left (> 0) after expenses and EMIs.
     * - Tight: ratio in (40%, 50%] AND money left (> 0) after expenses and EMIs.
     * - Risky: ratio > 50% OR shortfall/zero money left after expenses and EMIs.
     */
    fun determineVerdict(
        emiRatio: Double,
        monthlySurplus: Double,
        monthlyIncome: Double
    ): SafetyVerdict {
        if (monthlyIncome <= 0.0 || emiRatio > MAX_ELIGIBLE_EMI_RATIO || monthlySurplus <= 0.0) {
            return SafetyVerdict.RISKY
        }
        return if (emiRatio <= SAFE_EMI_RATIO) {
            SafetyVerdict.SAFE
        } else {
            SafetyVerdict.TIGHT
        }
    }

    /**
     * Job loss / emergency runway:
     * months survived = savings / (monthlyExpenses + all EMIs).
     */
    fun calculateMonthsSurvived(
        savings: Double,
        monthlyExpenses: Double,
        existingEmis: Double,
        newEmi: Double
    ): Double {
        val safeSavings = max(0.0, savings)
        val monthlyBurn = max(0.0, monthlyExpenses) + max(0.0, existingEmis) + max(0.0, newEmi)
        if (monthlyBurn <= 0.0) {
            return if (safeSavings > 0.0) 999.0 else 0.0
        }
        return safeSavings / monthlyBurn
    }

    // ── 100-Point Score Breakdown ─────────────────────────────────────────────

    fun calculateScoreBreakdown(
        emiRatio: Double,
        creditScore: Int,
        employmentType: EmploymentType,
        savingsRunwayMonths: Double,
        savings: Double
    ): ScoreBreakdown {
        // 1. EMI Ratio (40 points)
        val (emiPts, emiBand) = when {
            emiRatio <= 0.25 -> 40 to "Excellent: <= 25% of income (40/40)"
            emiRatio <= 0.35 -> 34 to "Strong: 25% - 35% of income (34/40)"
            emiRatio <= 0.40 -> 28 to "Safe: 35% - 40% of income (28/40)"
            emiRatio <= 0.45 -> 18 to "Tight: 40% - 45% of income (18/40)"
            emiRatio <= 0.50 -> 10 to "Stretched: 45% - 50% of income (10/40)"
            else -> 0 to "Over-leveraged: > 50% of income (0/40)"
        }

        // 2. Credit Score (30 points)
        val (creditPts, creditBand) = when {
            creditScore >= 800 -> 30 to "Excellent: 800 - 900 (30/30)"
            creditScore >= 750 -> 25 to "Very Good: 750 - 799 (25/30)"
            creditScore >= 700 -> 20 to "Good: 700 - 749 (20/30)"
            creditScore >= 650 -> 12 to "Fair: 650 - 699 (12/30)"
            creditScore >= 550 -> 4 to "Low: 550 - 649 (4/30)"
            else -> 0 to "Poor: Below 550 (0/30)"
        }

        // 3. Employment Type (15 points)
        val empPts = employmentType.scorePoints
        val empBand = employmentType.bandDescription

        // 4. Savings Runway (15 points)
        val (savPts, savBand) = when {
            savingsRunwayMonths >= 6.0 -> 15 to "Strong buffer: 6+ months runway (15/15)"
            savingsRunwayMonths >= 3.0 -> 11 to "Moderate buffer: 3 - 6 months runway (11/15)"
            savingsRunwayMonths >= 1.0 -> 6 to "Thin buffer: 1 - 3 months runway (6/15)"
            savings > 0.0 -> 2 to "Minimal buffer: < 1 month runway (2/15)"
            else -> 0 to "No emergency savings buffer (0/15)"
        }

        return ScoreBreakdown(
            emiRatioScore = emiPts,
            emiRatioBand = emiBand,
            creditScorePoints = creditPts,
            creditScoreBand = creditBand,
            employmentScore = empPts,
            employmentBand = empBand,
            savingsScore = savPts,
            savingsBand = savBand
        )
    }

    // ── Full Eligibility & Repayment Evaluation ───────────────────────────────

    fun evaluate(input: LoanInput): LoanEvaluationResult {
        val monthlyEmi = calculateEmi(
            principal = input.loanAmount,
            annualInterestRate = input.annualInterestRate,
            tenureMonths = input.tenureMonths
        )
        val totalPayment = monthlyEmi * input.tenureMonths
        val totalInterest = max(0.0, totalPayment - input.loanAmount)
        val emiRatio = calculateEmiRatio(
            existingEmis = input.existingEmis,
            newEmi = monthlyEmi,
            monthlyIncome = input.monthlyIncome
        )
        val monthlySurplus = input.monthlyIncome - input.monthlyExpenses - input.existingEmis - monthlyEmi

        val ineligibilityReasons = mutableListOf<String>()
        if (input.employmentType == EmploymentType.UNEMPLOYED) {
            ineligibilityReasons += "Unemployed applicants are not eligible for a new loan."
        }
        if (input.monthlyIncome < MIN_ELIGIBLE_INCOME) {
            ineligibilityReasons += "Monthly income is below the minimum ${formatInr(MIN_ELIGIBLE_INCOME)} requirement."
        }
        if (input.creditScore < MIN_ELIGIBLE_CREDIT_SCORE) {
            ineligibilityReasons += "Credit score (${input.creditScore}) is below the minimum $MIN_ELIGIBLE_CREDIT_SCORE threshold."
        }
        if (emiRatio > MAX_ELIGIBLE_EMI_RATIO) {
            val pct = if (emiRatio.isInfinite()) ">100%" else "${(emiRatio * 100).roundToInt()}%"
            ineligibilityReasons += "Total EMI ratio ($pct) exceeds the 50% lending cap."
        }

        val isEligible = ineligibilityReasons.isEmpty()
        val verdict = determineVerdict(
            emiRatio = emiRatio,
            monthlySurplus = monthlySurplus,
            monthlyIncome = input.monthlyIncome
        )

        val runwayMonths = calculateMonthsSurvived(
            savings = input.savings,
            monthlyExpenses = input.monthlyExpenses,
            existingEmis = input.existingEmis,
            newEmi = monthlyEmi
        )

        val scoreBreakdown = calculateScoreBreakdown(
            emiRatio = emiRatio,
            creditScore = input.creditScore,
            employmentType = input.employmentType,
            savingsRunwayMonths = runwayMonths,
            savings = input.savings
        )

        val hasActiveIncome = input.employmentType != EmploymentType.UNEMPLOYED &&
            input.monthlyIncome > 0.0

        val incomeBasedCapacityAmount = if (!hasActiveIncome) {
            0.0
        } else {
            val maxAllowedNewEmi = max(0.0, input.monthlyIncome * MAX_ELIGIBLE_EMI_RATIO - input.existingEmis)
            calculateMaxPrincipalForEmi(maxAllowedNewEmi, input.annualInterestRate, input.tenureMonths)
        }

        val incomeBasedSafeAmount = if (!hasActiveIncome) {
            0.0
        } else {
            val ratioCapTotalEmi = input.monthlyIncome * SAFE_EMI_RATIO
            val expenseCapTotalEmi = max(0.0, input.monthlyIncome - input.monthlyExpenses - 1.0)
            val safeTotalEmiCap = min(ratioCapTotalEmi, expenseCapTotalEmi)
            val maxSafeNewEmi = max(0.0, safeTotalEmiCap - input.existingEmis)
            calculateMaxPrincipalForEmi(maxSafeNewEmi, input.annualInterestRate, input.tenureMonths)
        }

        // Max eligible amount (up to 50% EMI ratio if income, employment, and credit pass)
        val basicCriteriaMet = hasActiveIncome &&
            input.monthlyIncome >= MIN_ELIGIBLE_INCOME &&
            input.creditScore >= MIN_ELIGIBLE_CREDIT_SCORE

        val maxEligibleAmount = if (!basicCriteriaMet) 0.0 else incomeBasedCapacityAmount

        // Max safe amount (up to 40% EMI ratio AND positive surplus after expenses)
        val maxSafeAmount = if (!basicCriteriaMet) 0.0 else incomeBasedSafeAmount

        // Plain language reasons
        val reasons = mutableListOf<String>()
        if (isEligible) {
            reasons += "You meet all baseline eligibility rules (employed, income >= ${formatInr(MIN_ELIGIBLE_INCOME)}, credit score >= $MIN_ELIGIBLE_CREDIT_SCORE, EMI ratio <= 50%)."
        } else {
            reasons.addAll(ineligibilityReasons)
        }

        val ratioPctText = if (emiRatio.isInfinite()) "over 100%" else "${(emiRatio * 100).roundToInt()}%"
        when (verdict) {
            SafetyVerdict.SAFE -> reasons += "Your total EMIs take up $ratioPctText of monthly income and leave ${formatInr(monthlySurplus)} every month after living expenses."
            SafetyVerdict.TIGHT -> reasons += "Your EMI ratio is $ratioPctText (between 40% and 50%). You have ${formatInr(monthlySurplus)} left monthly, leaving a thin safety margin."
            SafetyVerdict.RISKY -> {
                if (monthlySurplus <= 0.0) {
                    val shortfall = abs(monthlySurplus)
                    reasons += if (shortfall > 0.5) {
                        "After living expenses and EMIs, you face a monthly shortfall of ${formatInr(shortfall)}."
                    } else {
                        "Expenses and EMIs consume 100% of your monthly income, leaving zero surplus."
                    }
                } else {
                    reasons += "Your EMI ratio ($ratioPctText) crosses the 50% danger threshold, making repayment fragile."
                }
            }
        }

        reasons += if (runwayMonths >= 6.0) {
            "Your savings of ${formatInr(input.savings)} can cover ${formatOneDecimal(runwayMonths)} months of expenses and EMIs if income stops."
        } else if (runwayMonths >= 1.0) {
            "Your savings can cover ${formatOneDecimal(runwayMonths)} months of expenses and EMIs. Aim for 6 months for stronger resilience."
        } else {
            "Your current savings cover less than 1 month of expenses and EMIs in an emergency."
        }

        return LoanEvaluationResult(
            isEligible = isEligible,
            ineligibilityReasons = ineligibilityReasons,
            verdict = verdict,
            monthlyEmi = monthlyEmi,
            totalPayment = totalPayment,
            totalInterest = totalInterest,
            emiRatio = emiRatio,
            monthlySurplus = monthlySurplus,
            maxEligibleAmount = maxEligibleAmount,
            maxSafeAmount = maxSafeAmount,
            incomeBasedCapacityAmount = incomeBasedCapacityAmount,
            incomeBasedSafeAmount = incomeBasedSafeAmount,
            savingsRunwayMonths = runwayMonths,
            scoreBreakdown = scoreBreakdown,
            plainLanguageReasons = reasons
        )
    }

    // ── Stress Test Simulation ────────────────────────────────────────────────

    fun runStressTest(
        input: LoanInput,
        scenario: StressTestScenario
    ): StressTestResult {
        val stressedIncome = when {
            scenario.jobLossEnabled -> 0.0
            scenario.incomeDropEnabled -> {
                val dropFraction = (scenario.incomeDropPercent.coerceIn(0, 100)) / 100.0
                max(0.0, input.monthlyIncome * (1.0 - dropFraction))
            }
            else -> input.monthlyIncome
        }

        val stressedRate = if (scenario.interestRateRiseEnabled) {
            max(0.0, input.annualInterestRate + scenario.interestRateRisePercent)
        } else {
            input.annualInterestRate
        }

        val stressedNewEmi = calculateEmi(
            principal = input.loanAmount,
            annualInterestRate = stressedRate,
            tenureMonths = input.tenureMonths
        )
        val stressedTotalEmis = input.existingEmis + stressedNewEmi
        val stressedEmiRatio = calculateEmiRatio(
            existingEmis = input.existingEmis,
            newEmi = stressedNewEmi,
            monthlyIncome = stressedIncome
        )
        val stressedSurplus = stressedIncome - input.monthlyExpenses - stressedTotalEmis

        val medicalHit = if (scenario.medicalExpenseEnabled) {
            max(0.0, scenario.medicalExpenseAmount)
        } else {
            0.0
        }
        val effectiveSavings = max(0.0, input.savings - medicalHit)

        val monthsSurvived = calculateMonthsSurvived(
            savings = effectiveSavings,
            monthlyExpenses = input.monthlyExpenses,
            existingEmis = input.existingEmis,
            newEmi = stressedNewEmi
        )

        val verdict = determineVerdict(
            emiRatio = stressedEmiRatio,
            monthlySurplus = stressedSurplus,
            monthlyIncome = stressedIncome
        )

        val summaryLines = mutableListOf<String>()
        if (scenario.jobLossEnabled) {
            summaryLines += "With zero monthly income, your ${formatInr(effectiveSavings)} remaining savings last ${formatOneDecimal(monthsSurvived)} months."
        } else if (scenario.incomeDropEnabled && scenario.incomeDropPercent > 0) {
            summaryLines += "A ${scenario.incomeDropPercent}% income drop lowers your take-home to ${formatInr(stressedIncome)}/mo."
        }
        if (scenario.interestRateRiseEnabled && scenario.interestRateRisePercent > 0.0) {
            val baseEmi = calculateEmi(input.loanAmount, input.annualInterestRate, input.tenureMonths)
            val emiIncrease = max(0.0, stressedNewEmi - baseEmi)
            summaryLines += "Rate rising to ${formatRate(stressedRate)}% adds ${formatInr(emiIncrease)}/mo to your EMI."
        }
        if (scenario.medicalExpenseEnabled && medicalHit > 0.0) {
            summaryLines += "A ${formatInr(medicalHit)} medical shock reduces emergency savings to ${formatInr(effectiveSavings)}."
        }
        if (summaryLines.isEmpty()) {
            summaryLines += "Toggle any shock above to see how your loan holds up under real-life pressure."
        }

        return StressTestResult(
            stressedIncome = stressedIncome,
            stressedAnnualRate = stressedRate,
            stressedNewEmi = stressedNewEmi,
            stressedTotalEmis = stressedTotalEmis,
            stressedEmiRatio = stressedEmiRatio,
            stressedSurplus = stressedSurplus,
            effectiveSavings = effectiveSavings,
            monthsSurvived = monthsSurvived,
            verdict = verdict,
            summaryLines = summaryLines
        )
    }

    // ── Safer Option Suggestions ──────────────────────────────────────────────

    /**
     * Generates up to two side-by-side alternatives against the original loan:
     * 1) Lower Loan Amount (target <= 40% EMI ratio and positive monthly surplus)
     * 2) Different Tenure (extended tenure to relieve EMI if stretched, or shorter tenure to save interest if already safe)
     */
    fun generateSaferOptions(input: LoanInput): List<SaferOption> {
        val original = evaluate(input)
        val isOriginalSafe = original.verdict == SafetyVerdict.SAFE && original.isEligible

        // Safe monthly EMI budget for the new loan (targets <= 38% ratio or positive surplus with 5% cushion)
        val ratioTarget = min(SAFE_EMI_RATIO, 0.38)
        val safeRatioTotalCap = input.monthlyIncome * ratioTarget
        val safeSurplusTotalCap = max(0.0, input.monthlyIncome - input.monthlyExpenses - max(500.0, input.monthlyIncome * 0.05))
        val targetNewEmi = max(0.0, min(safeRatioTotalCap, safeSurplusTotalCap) - input.existingEmis)

        // Strategy 1: Lower Loan Amount
        val rawLowerAmount = if (isOriginalSafe) {
            // Suggest 80% principal to reduce debt load & save interest
            floor((input.loanAmount * 0.80) / 5_000.0) * 5_000.0
        } else {
            val maxSafePrincipal = calculateMaxPrincipalForEmi(
                targetEmi = targetNewEmi,
                annualInterestRate = input.annualInterestRate,
                tenureMonths = input.tenureMonths
            )
            val rounded = floor(maxSafePrincipal / 5_000.0) * 5_000.0
            min(input.loanAmount * 0.90, max(0.0, rounded))
        }.coerceAtLeast(if (input.loanAmount >= 10_000.0) 10_000.0 else input.loanAmount * 0.5)

        val lowerEmi = calculateEmi(rawLowerAmount, input.annualInterestRate, input.tenureMonths)
        val lowerRatio = calculateEmiRatio(input.existingEmis, lowerEmi, input.monthlyIncome)
        val lowerSurplus = input.monthlyIncome - input.monthlyExpenses - input.existingEmis - lowerEmi
        val lowerInterest = max(0.0, lowerEmi * input.tenureMonths - rawLowerAmount)
        val lowerOption = SaferOption(
            strategyTitle = "Lower Loan Amount",
            strategySubtitle = if (isOriginalSafe) {
                "Borrow 20% less to cut interest cost and widen your safety margin."
            } else {
                "Right-size your principal so total EMIs fit safely within 40% of income."
            },
            suggestedAmount = rawLowerAmount,
            suggestedTenureMonths = input.tenureMonths,
            suggestedEmi = lowerEmi,
            suggestedEmiRatio = lowerRatio,
            suggestedSurplus = lowerSurplus,
            suggestedTotalInterest = lowerInterest,
            extraInterestDelta = lowerInterest - original.totalInterest,
            monthlyEmiSavings = original.monthlyEmi - lowerEmi,
            suggestedVerdict = determineVerdict(lowerRatio, lowerSurplus, input.monthlyIncome),
            isAlreadySafe = isOriginalSafe
        )

        // Strategy 2: Different Tenure
        val suggestedTenure = if (isOriginalSafe) {
            // Try shortening tenure while staying SAFE to save total interest
            var bestShortTenure = input.tenureMonths
            val minCandidate = max(6, (input.tenureMonths * 0.6).roundToInt())
            for (t in minCandidate until input.tenureMonths step 3) {
                val emi = calculateEmi(input.loanAmount, input.annualInterestRate, t)
                val ratio = calculateEmiRatio(input.existingEmis, emi, input.monthlyIncome)
                val surplus = input.monthlyIncome - input.monthlyExpenses - input.existingEmis - emi
                if (determineVerdict(ratio, surplus, input.monthlyIncome) == SafetyVerdict.SAFE) {
                    bestShortTenure = t
                    break
                }
            }
            if (bestShortTenure == input.tenureMonths && input.tenureMonths > 12) {
                max(6, input.tenureMonths - 6)
            } else {
                bestShortTenure
            }
        } else {
            // Try extending tenure up to MAX_TENURE_MONTHS to achieve SAFE verdict
            var foundTenure: Int? = null
            var t = input.tenureMonths + 6
            while (t <= MAX_TENURE_MONTHS) {
                val emi = calculateEmi(input.loanAmount, input.annualInterestRate, t)
                val ratio = calculateEmiRatio(input.existingEmis, emi, input.monthlyIncome)
                val surplus = input.monthlyIncome - input.monthlyExpenses - input.existingEmis - emi
                if (determineVerdict(ratio, surplus, input.monthlyIncome) == SafetyVerdict.SAFE) {
                    foundTenure = t
                    break
                }
                t += 6
            }
            foundTenure ?: min(MAX_TENURE_MONTHS, max(input.tenureMonths + 24, (input.tenureMonths * 1.5).roundToInt()))
        }

        val tenureEmi = calculateEmi(input.loanAmount, input.annualInterestRate, suggestedTenure)
        val tenureRatio = calculateEmiRatio(input.existingEmis, tenureEmi, input.monthlyIncome)
        val tenureSurplus = input.monthlyIncome - input.monthlyExpenses - input.existingEmis - tenureEmi
        val tenureInterest = max(0.0, tenureEmi * suggestedTenure - input.loanAmount)
        val tenureOption = SaferOption(
            strategyTitle = if (suggestedTenure > input.tenureMonths) "Extend Loan Tenure" else "Shorter Loan Tenure",
            strategySubtitle = if (suggestedTenure > input.tenureMonths) {
                "Lower your monthly EMI by spreading repayment over $suggestedTenure months (note extra interest)."
            } else {
                "Your budget comfortably supports faster repayment over $suggestedTenure months to save interest."
            },
            suggestedAmount = input.loanAmount,
            suggestedTenureMonths = suggestedTenure,
            suggestedEmi = tenureEmi,
            suggestedEmiRatio = tenureRatio,
            suggestedSurplus = tenureSurplus,
            suggestedTotalInterest = tenureInterest,
            extraInterestDelta = tenureInterest - original.totalInterest,
            monthlyEmiSavings = original.monthlyEmi - tenureEmi,
            suggestedVerdict = determineVerdict(tenureRatio, tenureSurplus, input.monthlyIncome),
            isAlreadySafe = isOriginalSafe
        )

        return listOf(lowerOption, tenureOption)
    }

    // ── Sample Lender Offer Comparison ────────────────────────────────────────

    private data class OfferTemplate(
        val lenderName: String,
        val planTag: String,
        val rateOffset: Double,
        val feePercent: Double
    )

    /**
     * Generates 3 illustrative sample offers tailored around the user's loan inputs,
     * ranked #1 to #3 by Total Cost (Principal + Total Interest + Processing Fee).
     */
    fun generateSampleOffers(
        principal: Double,
        baseAnnualRate: Double,
        tenureMonths: Int
    ): List<SampleLoanOffer> {
        val templates = listOf(
            OfferTemplate("Sample Bank Alpha", "Prime Rate Plan", -0.35, 1.00),
            OfferTemplate("Sample Bank Beta", "Zero Processing Fee", +0.45, 0.00),
            OfferTemplate("Sample FinServ Gamma", "Balanced Low Fee", -0.10, 0.50)
        )

        val unranked = templates.map { template ->
            val rate = max(0.0, ((baseAnnualRate + template.rateOffset) * 100.0).roundToInt() / 100.0)
            val emi = calculateEmi(principal, rate, tenureMonths)
            val totalPayment = emi * tenureMonths
            val totalInterest = max(0.0, totalPayment - principal)
            val feeAmount = principal * (template.feePercent / 100.0)
            val totalCost = principal + totalInterest + feeAmount
            SampleLoanOffer(
                rank = 0,
                lenderName = template.lenderName,
                planTag = template.planTag,
                annualRate = rate,
                processingFeePercent = template.feePercent,
                processingFeeAmount = feeAmount,
                monthlyEmi = emi,
                totalInterest = totalInterest,
                totalCost = totalCost
            )
        }

        return unranked
            .sortedBy { it.totalCost }
            .mapIndexed { index, offer -> offer.copy(rank = index + 1) }
    }

    // ── Indian Number Formatting ──────────────────────────────────────────────

    /**
     * Formats an amount using Indian numbering grouping (e.g., ₹1,25,000 or ₹12,50,000).
     */
    fun formatInr(amount: Double, includeSymbol: Boolean = true): String {
        if (amount.isNaN() || amount.isInfinite()) return if (includeSymbol) "₹0" else "0"
        val isNegative = amount < -0.5
        val rounded = abs(amount).roundToLong()
        val formattedDigits = formatIndianDigits(rounded)
        val prefix = buildString {
            if (isNegative) append("-")
            if (includeSymbol) append("₹")
        }
        return "$prefix$formattedDigits"
    }

    private fun formatIndianDigits(value: Long): String {
        val str = value.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val remaining = str.dropLast(3)
        val groupedRemaining = remaining
            .reversed()
            .chunked(2)
            .joinToString(",")
            .reversed()
        return "$groupedRemaining,$lastThree"
    }

    fun formatOneDecimal(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0.0"
        val tenths = (value * 10.0).roundToLong()
        val whole = tenths / 10
        val frac = abs(tenths % 10)
        return "$whole.$frac"
    }

    fun formatRate(rate: Double): String {
        val hundredths = (rate * 100.0).roundToLong()
        val whole = hundredths / 100
        val frac = abs(hundredths % 100)
        return if (frac == 0L) {
            "$whole.0"
        } else if (frac % 10L == 0L) {
            "$whole.${frac / 10}"
        } else {
            val fracPadded = frac.toString().padStart(2, '0')
            "$whole.$fracPadded"
        }
    }
}
