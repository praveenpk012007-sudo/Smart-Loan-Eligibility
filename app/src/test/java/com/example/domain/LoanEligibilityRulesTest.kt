package com.example.domain

import com.example.domain.LoanEligibilityRules.EmploymentType
import com.example.domain.LoanEligibilityRules.LoanInput
import com.example.domain.LoanEligibilityRules.LoanType
import com.example.domain.LoanEligibilityRules.SafetyVerdict
import com.example.domain.LoanEligibilityRules.StressTestScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanEligibilityRulesTest {

    private fun baseInput(
        monthlyIncome: Double = 100_000.0,
        employmentType: EmploymentType = EmploymentType.SALARIED,
        creditScore: Int = 780,
        existingEmis: Double = 5_000.0,
        monthlyExpenses: Double = 30_000.0,
        savings: Double = 400_000.0,
        loanType: LoanType = LoanType.PERSONAL,
        loanAmount: Double = 500_000.0,
        annualInterestRate: Double = 12.0,
        tenureMonths: Int = 36
    ) = LoanInput(
        monthlyIncome = monthlyIncome,
        employmentType = employmentType,
        creditScore = creditScore,
        existingEmis = existingEmis,
        monthlyExpenses = monthlyExpenses,
        savings = savings,
        loanType = loanType,
        loanAmount = loanAmount,
        annualInterestRate = annualInterestRate,
        tenureMonths = tenureMonths
    )

    @Test
    fun `calculateEmi handles zero interest rate accurately`() {
        val emi = LoanEligibilityRules.calculateEmi(
            principal = 120_000.0,
            annualInterestRate = 0.0,
            tenureMonths = 12
        )
        assertEquals(10_000.0, emi, 0.01)
    }

    @Test
    fun `calculateEmi matches standard reducing balance formula`() {
        // P = 5,00,000, rate = 12% p.a. (r = 0.01), n = 36 -> EMI approx 16,607.15
        val emi = LoanEligibilityRules.calculateEmi(
            principal = 500_000.0,
            annualInterestRate = 12.0,
            tenureMonths = 36
        )
        assertEquals(16_607.15, emi, 0.5)
    }

    @Test
    fun `calculateEmi returns zero for invalid principal or tenure`() {
        assertEquals(0.0, LoanEligibilityRules.calculateEmi(0.0, 10.0, 12), 0.001)
        assertEquals(0.0, LoanEligibilityRules.calculateEmi(100_000.0, 10.0, 0), 0.001)
    }

    @Test
    fun `calculateEmiRatio divides total EMIs by monthly income`() {
        val ratio = LoanEligibilityRules.calculateEmiRatio(
            existingEmis = 10_000.0,
            newEmi = 25_000.0,
            monthlyIncome = 100_000.0
        )
        assertEquals(0.35, ratio, 0.0001)
    }

    @Test
    fun `eligibility rejects unemployed applicant`() {
        val result = LoanEligibilityRules.evaluate(
            baseInput(employmentType = EmploymentType.UNEMPLOYED)
        )
        assertFalse(result.isEligible)
        assertTrue(result.ineligibilityReasons.any { it.contains("Unemployed", ignoreCase = true) })
    }

    @Test
    fun `eligibility rejects income below 15000`() {
        val result = LoanEligibilityRules.evaluate(
            baseInput(monthlyIncome = 14_999.0)
        )
        assertFalse(result.isEligible)
        assertTrue(result.ineligibilityReasons.any { it.contains("income", ignoreCase = true) })
    }

    @Test
    fun `eligibility rejects credit score below 650`() {
        val result = LoanEligibilityRules.evaluate(
            baseInput(creditScore = 649)
        )
        assertFalse(result.isEligible)
        assertTrue(result.ineligibilityReasons.any { it.contains("Credit score", ignoreCase = true) })
    }

    @Test
    fun `eligibility rejects EMI ratio above 50 percent`() {
        val result = LoanEligibilityRules.evaluate(
            baseInput(
                monthlyIncome = 40_000.0,
                existingEmis = 10_000.0,
                loanAmount = 500_000.0,
                annualInterestRate = 12.0,
                tenureMonths = 36
            )
        )
        assertFalse(result.isEligible)
        assertEquals(SafetyVerdict.RISKY, result.verdict)
    }

    @Test
    fun `verdict classifies Safe Tight and Risky bands properly`() {
        // Safe: ratio <= 40% and surplus > 0
        assertEquals(
            SafetyVerdict.SAFE,
            LoanEligibilityRules.determineVerdict(0.40, 10_000.0, 100_000.0)
        )
        // Tight: ratio 40% - 50% and surplus > 0
        assertEquals(
            SafetyVerdict.TIGHT,
            LoanEligibilityRules.determineVerdict(0.45, 5_000.0, 100_000.0)
        )
        // Risky: ratio <= 40% BUT shortfall after expenses
        assertEquals(
            SafetyVerdict.RISKY,
            LoanEligibilityRules.determineVerdict(0.30, -1_000.0, 100_000.0)
        )
        // Risky: ratio > 50%
        assertEquals(
            SafetyVerdict.RISKY,
            LoanEligibilityRules.determineVerdict(0.51, 20_000.0, 100_000.0)
        )
    }

    @Test
    fun `score breakdown sums to 100 for top bands`() {
        val breakdown = LoanEligibilityRules.calculateScoreBreakdown(
            emiRatio = 0.20,
            creditScore = 820,
            employmentType = EmploymentType.SALARIED,
            savingsRunwayMonths = 8.0,
            savings = 500_000.0
        )
        assertEquals(40, breakdown.emiRatioScore)
        assertEquals(30, breakdown.creditScorePoints)
        assertEquals(15, breakdown.employmentScore)
        assertEquals(15, breakdown.savingsScore)
        assertEquals(100, breakdown.totalScore)
    }

    @Test
    fun `score breakdown reflects mid-tier bands accurately`() {
        val breakdown = LoanEligibilityRules.calculateScoreBreakdown(
            emiRatio = 0.42, // 18 pts
            creditScore = 720, // 20 pts
            employmentType = EmploymentType.SELF_EMPLOYED, // 10 pts
            savingsRunwayMonths = 4.0, // 11 pts
            savings = 200_000.0
        )
        assertEquals(18, breakdown.emiRatioScore)
        assertEquals(20, breakdown.creditScorePoints)
        assertEquals(10, breakdown.employmentScore)
        assertEquals(11, breakdown.savingsScore)
        assertEquals(59, breakdown.totalScore)
    }

    @Test
    fun `job loss stress test computes months survived accurately`() {
        val input = baseInput(
            monthlyIncome = 100_000.0,
            existingEmis = 5_000.0,
            monthlyExpenses = 25_000.0,
            savings = 233_035.75,
            loanAmount = 500_000.0,
            annualInterestRate = 12.0,
            tenureMonths = 36
        )
        val stress = LoanEligibilityRules.runStressTest(
            input = input,
            scenario = StressTestScenario(jobLossEnabled = true)
        )
        assertEquals(0.0, stress.stressedIncome, 0.01)
        assertEquals(SafetyVerdict.RISKY, stress.verdict)
        // Monthly burn = 25,000 + 5,000 + ~16,607.15 = ~46,607.15 -> ~5.0 months
        assertEquals(5.0, stress.monthsSurvived, 0.05)
    }

    @Test
    fun `stress test deducts medical expense from savings`() {
        val input = baseInput(savings = 300_000.0)
        val stress = LoanEligibilityRules.runStressTest(
            input = input,
            scenario = StressTestScenario(
                medicalExpenseEnabled = true,
                medicalExpenseAmount = 150_000.0
            )
        )
        assertEquals(150_000.0, stress.effectiveSavings, 0.01)
    }

    @Test
    fun `sample offers are ranked ascending by total cost including processing fee`() {
        val offers = LoanEligibilityRules.generateSampleOffers(
            principal = 1_000_000.0,
            baseAnnualRate = 10.0,
            tenureMonths = 60
        )
        assertEquals(3, offers.size)
        assertEquals(listOf(1, 2, 3), offers.map { it.rank })
        assertTrue(offers[0].totalCost <= offers[1].totalCost)
        assertTrue(offers[1].totalCost <= offers[2].totalCost)
    }

    @Test
    fun `formatInr uses Indian comma grouping`() {
        assertEquals("₹0", LoanEligibilityRules.formatInr(0.0))
        assertEquals("₹15,000", LoanEligibilityRules.formatInr(15_000.0))
        assertEquals("₹1,25,000", LoanEligibilityRules.formatInr(125_000.0))
        assertEquals("₹1,25,00,000", LoanEligibilityRules.formatInr(12_500_000.0))
        assertEquals("-₹5,000", LoanEligibilityRules.formatInr(-5_000.0))
    }

    @Test
    fun `ineligible due to high loan amount still computes eligible and safe loan amounts`() {
        val result = LoanEligibilityRules.evaluate(
            baseInput(
                monthlyIncome = 50_000.0,
                existingEmis = 5_000.0,
                monthlyExpenses = 15_000.0,
                creditScore = 760,
                loanAmount = 1_500_000.0,
                annualInterestRate = 12.0,
                tenureMonths = 36
            )
        )
        assertFalse(result.isEligible)
        assertTrue(result.maxEligibleAmount > 0.0)
        assertTrue(result.maxSafeAmount > 0.0)
        assertTrue(result.maxSafeAmount <= result.maxEligibleAmount)
        assertEquals(result.maxEligibleAmount, result.incomeBasedCapacityAmount, 0.01)
    }

    @Test
    fun `ineligible due to credit score exposes income-based capacity separately from zero eligible amount`() {
        val result = LoanEligibilityRules.evaluate(
            baseInput(
                monthlyIncome = 60_000.0,
                existingEmis = 0.0,
                monthlyExpenses = 20_000.0,
                creditScore = 600,
                loanAmount = 500_000.0
            )
        )
        assertFalse(result.isEligible)
        assertEquals(0.0, result.maxEligibleAmount, 0.01)
        assertTrue(result.incomeBasedCapacityAmount > 0.0)
        assertTrue(result.incomeBasedSafeAmount > 0.0)
    }
}
