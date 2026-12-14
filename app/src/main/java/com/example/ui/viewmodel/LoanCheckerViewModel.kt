package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LoanCheckEntity
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.ThemePreference
import com.example.data.repository.LoanCheckRepository
import com.example.domain.LoanEligibilityRules
import com.example.domain.LoanEligibilityRules.EmploymentType
import com.example.domain.LoanEligibilityRules.LoanEvaluationResult
import com.example.domain.LoanEligibilityRules.LoanInput
import com.example.domain.LoanEligibilityRules.LoanType
import com.example.domain.LoanEligibilityRules.SaferOption
import com.example.domain.LoanEligibilityRules.SampleLoanOffer
import com.example.domain.LoanEligibilityRules.StressTestResult
import com.example.domain.LoanEligibilityRules.StressTestScenario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InputWizardState(
    val currentStep: Int = 1,
    val monthlyIncomeText: String = "",
    val employmentType: EmploymentType = EmploymentType.SALARIED,
    val creditScoreText: String = "",
    val existingEmisText: String = "0",
    val monthlyExpensesText: String = "",
    val savingsText: String = "",
    val loanType: LoanType = LoanType.PERSONAL,
    val loanAmountText: String = "",
    val interestRateText: String = LoanType.PERSONAL.suggestedRate.toString(),
    val tenureMonthsText: String = LoanType.PERSONAL.suggestedTenureMonths.toString(),
    val monthlyIncomeError: String? = null,
    val creditScoreError: String? = null,
    val existingEmisError: String? = null,
    val monthlyExpensesError: String? = null,
    val savingsError: String? = null,
    val loanAmountError: String? = null,
    val interestRateError: String? = null,
    val tenureMonthsError: String? = null
)

class LoanCheckerViewModel(
    private val repository: LoanCheckRepository,
    private val preferences: AppPreferences,
    private val currentUserId: String
) : ViewModel() {

    init {
        require(currentUserId.isNotBlank()) {
            "LoanCheckerViewModel requires an authenticated non-blank currentUserId."
        }
    }

    val onboardingCompleted: StateFlow<Boolean?> = preferences.onboardingCompleted
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val savedChecks: StateFlow<List<LoanCheckEntity>> = repository.observeAllChecks(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val latestCheck: StateFlow<LoanCheckEntity?> = repository.observeLatestCheck(currentUserId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _wizardState = MutableStateFlow(InputWizardState())
    val wizardState: StateFlow<InputWizardState> = _wizardState.asStateFlow()

    private val _activeInput = MutableStateFlow<LoanInput?>(null)
    val activeInput: StateFlow<LoanInput?> = _activeInput.asStateFlow()

    val evaluationResult: StateFlow<LoanEvaluationResult?> = _activeInput
        .map { input -> input?.let { LoanEligibilityRules.evaluate(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _stressScenario = MutableStateFlow(StressTestScenario())
    val stressScenario: StateFlow<StressTestScenario> = _stressScenario.asStateFlow()

    val stressTestResult: StateFlow<StressTestResult?> =
        combine(_activeInput, _stressScenario) { input, scenario ->
            input?.let { LoanEligibilityRules.runStressTest(it, scenario) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val saferOptions: StateFlow<List<SaferOption>> = _activeInput
        .map { input -> input?.let { LoanEligibilityRules.generateSaferOptions(it) } ?: emptyList() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val sampleOffers: StateFlow<List<SampleLoanOffer>> = _activeInput
        .map { input ->
            input?.let {
                LoanEligibilityRules.generateSampleOffers(
                    principal = it.loanAmount,
                    baseAnnualRate = it.annualInterestRate,
                    tenureMonths = it.tenureMonths
                )
            } ?: emptyList()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
        }
    }

    fun cycleThemePreference(current: ThemePreference) {
        viewModelScope.launch {
            val next = when (current) {
                ThemePreference.SYSTEM -> ThemePreference.LIGHT
                ThemePreference.LIGHT -> ThemePreference.DARK
                ThemePreference.DARK -> ThemePreference.SYSTEM
            }
            preferences.setThemePreference(next)
        }
    }

    fun startNewCheck() {
        _wizardState.value = InputWizardState()
    }

    fun prefillWizardFromInput(input: LoanInput) {
        _wizardState.value = InputWizardState(
            currentStep = 1,
            monthlyIncomeText = input.monthlyIncome.toLong().toString(),
            employmentType = input.employmentType,
            creditScoreText = input.creditScore.toString(),
            existingEmisText = input.existingEmis.toLong().toString(),
            monthlyExpensesText = input.monthlyExpenses.toLong().toString(),
            savingsText = input.savings.toLong().toString(),
            loanType = input.loanType,
            loanAmountText = input.loanAmount.toLong().toString(),
            interestRateText = LoanEligibilityRules.formatRate(input.annualInterestRate),
            tenureMonthsText = input.tenureMonths.toString()
        )
    }

    fun onMonthlyIncomeChanged(value: String) {
        val cleaned = sanitizeDecimalInput(value, allowDecimal = false)
        _wizardState.update { it.copy(monthlyIncomeText = cleaned, monthlyIncomeError = null) }
    }

    fun onEmploymentTypeSelected(type: EmploymentType) {
        _wizardState.update { it.copy(employmentType = type) }
    }

    fun onCreditScoreChanged(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(3)
        _wizardState.update { it.copy(creditScoreText = cleaned, creditScoreError = null) }
    }

    fun onExistingEmisChanged(value: String) {
        val cleaned = sanitizeDecimalInput(value, allowDecimal = false)
        _wizardState.update { it.copy(existingEmisText = cleaned, existingEmisError = null) }
    }

    fun onMonthlyExpensesChanged(value: String) {
        val cleaned = sanitizeDecimalInput(value, allowDecimal = false)
        _wizardState.update { it.copy(monthlyExpensesText = cleaned, monthlyExpensesError = null) }
    }

    fun onSavingsChanged(value: String) {
        val cleaned = sanitizeDecimalInput(value, allowDecimal = false)
        _wizardState.update { it.copy(savingsText = cleaned, savingsError = null) }
    }

    fun onLoanTypeSelected(type: LoanType) {
        _wizardState.update {
            it.copy(
                loanType = type,
                interestRateText = LoanEligibilityRules.formatRate(type.suggestedRate),
                tenureMonthsText = type.suggestedTenureMonths.toString(),
                interestRateError = null,
                tenureMonthsError = null
            )
        }
    }

    fun onLoanAmountChanged(value: String) {
        val cleaned = sanitizeDecimalInput(value, allowDecimal = false)
        _wizardState.update { it.copy(loanAmountText = cleaned, loanAmountError = null) }
    }

    fun onInterestRateChanged(value: String) {
        val cleaned = sanitizeDecimalInput(value, allowDecimal = true)
        _wizardState.update { it.copy(interestRateText = cleaned, interestRateError = null) }
    }

    fun onTenureMonthsChanged(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(3)
        _wizardState.update { it.copy(tenureMonthsText = cleaned, tenureMonthsError = null) }
    }

    fun goToPreviousStep(): Boolean {
        val current = _wizardState.value.currentStep
        return if (current > 1) {
            _wizardState.update { it.copy(currentStep = current - 1) }
            true
        } else {
            false
        }
    }

    fun validateAndAdvanceStep(): Boolean {
        val s = _wizardState.value
        return when (s.currentStep) {
            1 -> validateStep1()
            2 -> validateStep2()
            else -> false
        }
    }

    private fun validateStep1(): Boolean {
        val s = _wizardState.value
        val income = s.monthlyIncomeText.toDoubleOrNull()
        val incomeErr = when {
            s.monthlyIncomeText.isBlank() -> "Enter your monthly income"
            income == null || income < 0.0 -> "Enter a valid non-negative amount"
            s.employmentType != EmploymentType.UNEMPLOYED && income <= 0.0 -> "Monthly income must be greater than ₹0"
            income > 100_000_000.0 -> "Monthly income seems unusually high"
            else -> null
        }

        val credit = s.creditScoreText.toIntOrNull()
        val creditErr = when {
            s.creditScoreText.isBlank() -> "Enter your credit score (300–900)"
            credit == null -> "Enter digits only"
            credit < LoanEligibilityRules.MIN_CREDIT_SCORE || credit > LoanEligibilityRules.MAX_CREDIT_SCORE ->
                "Credit score must be between 300 and 900"
            else -> null
        }

        _wizardState.update {
            it.copy(monthlyIncomeError = incomeErr, creditScoreError = creditErr)
        }

        return if (incomeErr == null && creditErr == null) {
            _wizardState.update { it.copy(currentStep = 2) }
            true
        } else {
            false
        }
    }

    private fun validateStep2(): Boolean {
        val s = _wizardState.value
        val existingEmi = s.existingEmisText.toDoubleOrNull()
        val emiErr = when {
            s.existingEmisText.isBlank() -> "Enter 0 if you have no existing EMIs"
            existingEmi == null || existingEmi < 0.0 -> "Enter a valid amount (₹0 or more)"
            else -> null
        }

        val expenses = s.monthlyExpensesText.toDoubleOrNull()
        val expErr = when {
            s.monthlyExpensesText.isBlank() -> "Enter your monthly living expenses"
            expenses == null || expenses < 0.0 -> "Enter a valid non-negative amount"
            else -> null
        }

        val savings = s.savingsText.toDoubleOrNull()
        val savErr = when {
            s.savingsText.isBlank() -> "Enter your available savings (0 if none)"
            savings == null || savings < 0.0 -> "Enter a valid non-negative amount"
            else -> null
        }

        _wizardState.update {
            it.copy(
                existingEmisError = emiErr,
                monthlyExpensesError = expErr,
                savingsError = savErr
            )
        }

        return if (emiErr == null && expErr == null && savErr == null) {
            _wizardState.update { it.copy(currentStep = 3) }
            true
        } else {
            false
        }
    }

    fun validateAndSubmitLoanCheck(onSuccess: () -> Unit) {
        val s = _wizardState.value

        val amount = s.loanAmountText.toDoubleOrNull()
        val amountErr = when {
            s.loanAmountText.isBlank() -> "Enter desired loan amount"
            amount == null || amount <= 0.0 -> "Loan amount must be greater than ₹0"
            amount < 1_000.0 -> "Minimum loan amount is ₹1,000"
            amount > 500_000_000.0 -> "Maximum loan amount is ₹50,00,00,000"
            else -> null
        }

        val rate = s.interestRateText.toDoubleOrNull()
        val rateErr = when {
            s.interestRateText.isBlank() -> "Enter annual interest rate (0 or more)"
            rate == null || rate < 0.0 -> "Rate cannot be negative"
            rate > 50.0 -> "Interest rate must be 50% or lower"
            else -> null
        }

        val tenure = s.tenureMonthsText.toIntOrNull()
        val tenureErr = when {
            s.tenureMonthsText.isBlank() -> "Enter loan tenure in months"
            tenure == null || tenure < 1 -> "Tenure must be at least 1 month"
            tenure > LoanEligibilityRules.MAX_TENURE_MONTHS ->
                "Tenure cannot exceed ${LoanEligibilityRules.MAX_TENURE_MONTHS} months (30 years)"
            else -> null
        }

        _wizardState.update {
            it.copy(
                loanAmountError = amountErr,
                interestRateError = rateErr,
                tenureMonthsError = tenureErr
            )
        }

        if (amountErr != null || rateErr != null || tenureErr != null) {
            return
        }

        val input = LoanInput(
            monthlyIncome = s.monthlyIncomeText.toDouble(),
            employmentType = s.employmentType,
            creditScore = s.creditScoreText.toInt(),
            existingEmis = s.existingEmisText.toDouble(),
            monthlyExpenses = s.monthlyExpensesText.toDouble(),
            savings = s.savingsText.toDouble(),
            loanType = s.loanType,
            loanAmount = amount!!,
            annualInterestRate = rate!!,
            tenureMonths = tenure!!
        )

        val evaluation = LoanEligibilityRules.evaluate(input)
        _activeInput.value = input
        _stressScenario.value = StressTestScenario()

        viewModelScope.launch {
            repository.saveCheck(currentUserId, input, evaluation)
            onSuccess()
        }
    }

    fun updateStressScenario(transform: (StressTestScenario) -> StressTestScenario) {
        _stressScenario.update(transform)
    }

    fun resetStressScenario() {
        _stressScenario.value = StressTestScenario()
    }

    fun openSavedCheck(entity: LoanCheckEntity) {
        _activeInput.value = entity.toLoanInput()
        _stressScenario.value = StressTestScenario()
    }

    fun deleteSavedCheck(id: Long) {
        viewModelScope.launch {
            repository.deleteCheckById(id, currentUserId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllChecks(currentUserId)
        }
    }

    private fun sanitizeDecimalInput(raw: String, allowDecimal: Boolean): String {
        if (!allowDecimal) return raw.filter { it.isDigit() }.take(10)
        var dotSeen = false
        val sb = StringBuilder()
        var decimalsCount = 0
        for (ch in raw) {
            if (ch.isDigit()) {
                if (dotSeen) {
                    if (decimalsCount < 2) {
                        sb.append(ch)
                        decimalsCount++
                    }
                } else {
                    sb.append(ch)
                }
            } else if (ch == '.' && !dotSeen) {
                dotSeen = true
                if (sb.isEmpty()) sb.append('0')
                sb.append('.')
            }
        }
        return sb.toString().take(6)
    }
}
