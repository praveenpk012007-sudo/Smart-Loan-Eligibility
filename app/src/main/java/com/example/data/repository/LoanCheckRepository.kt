package com.example.data.repository

import com.example.data.local.LoanCheckDao
import com.example.data.local.LoanCheckEntity
import com.example.domain.LoanEligibilityRules
import kotlinx.coroutines.flow.Flow

class LoanCheckRepository(
    private val dao: LoanCheckDao
) {
    fun observeAllChecks(userId: String): Flow<List<LoanCheckEntity>> = dao.observeAllChecks(userId)

    fun observeLatestCheck(userId: String): Flow<LoanCheckEntity?> = dao.observeLatestCheck(userId)

    suspend fun saveCheck(
        userId: String,
        input: LoanEligibilityRules.LoanInput,
        result: LoanEligibilityRules.LoanEvaluationResult
    ): Long {
        val entity = LoanCheckEntity(
            userId = userId,
            monthlyIncome = input.monthlyIncome,
            employmentTypeName = input.employmentType.name,
            creditScore = input.creditScore,
            existingEmis = input.existingEmis,
            monthlyExpenses = input.monthlyExpenses,
            savings = input.savings,
            loanTypeName = input.loanType.name,
            loanAmount = input.loanAmount,
            annualInterestRate = input.annualInterestRate,
            tenureMonths = input.tenureMonths,
            monthlyEmi = result.monthlyEmi,
            emiRatio = if (result.emiRatio.isInfinite()) 9.99 else result.emiRatio,
            score = result.scoreBreakdown.totalScore,
            isEligible = result.isEligible,
            verdictName = result.verdict.name
        )
        return dao.insertCheck(entity)
    }

    suspend fun getCheckById(id: Long, userId: String): LoanCheckEntity? = dao.getCheckById(id, userId)

    suspend fun deleteCheckById(id: Long, userId: String) = dao.deleteById(id, userId)

    suspend fun clearAllChecks(userId: String) = dao.deleteAllForUser(userId)
}
