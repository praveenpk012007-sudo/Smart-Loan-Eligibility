package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.LoanEligibilityRules.EmploymentType
import com.example.domain.LoanEligibilityRules.LoanInput
import com.example.domain.LoanEligibilityRules.LoanType
import com.example.domain.LoanEligibilityRules.SafetyVerdict

@Entity(tableName = "loan_checks")
data class LoanCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val monthlyIncome: Double,
    val employmentTypeName: String,
    val creditScore: Int,
    val existingEmis: Double,
    val monthlyExpenses: Double,
    val savings: Double,
    val loanTypeName: String,
    val loanAmount: Double,
    val annualInterestRate: Double,
    val tenureMonths: Int,
    val monthlyEmi: Double,
    val emiRatio: Double,
    val score: Int,
    val isEligible: Boolean,
    val verdictName: String
) {
    fun toLoanInput(): LoanInput {
        val emp = runCatching { EmploymentType.valueOf(employmentTypeName) }
            .getOrDefault(EmploymentType.SALARIED)
        val loanType = runCatching { LoanType.valueOf(loanTypeName) }
            .getOrDefault(LoanType.PERSONAL)
        return LoanInput(
            monthlyIncome = monthlyIncome,
            employmentType = emp,
            creditScore = creditScore,
            existingEmis = existingEmis,
            monthlyExpenses = monthlyExpenses,
            savings = savings,
            loanType = loanType,
            loanAmount = loanAmount,
            annualInterestRate = annualInterestRate,
            tenureMonths = tenureMonths
        )
    }

    val loanType: LoanType
        get() = runCatching { LoanType.valueOf(loanTypeName) }.getOrDefault(LoanType.PERSONAL)

    val employmentType: EmploymentType
        get() = runCatching { EmploymentType.valueOf(employmentTypeName) }.getOrDefault(EmploymentType.SALARIED)

    val verdict: SafetyVerdict
        get() = runCatching { SafetyVerdict.valueOf(verdictName) }.getOrDefault(SafetyVerdict.RISKY)
}
