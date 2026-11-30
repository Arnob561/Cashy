package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CashyTransaction
import com.example.data.model.CategoryBudget
import com.example.data.model.CoachAdvice
import com.example.data.model.SavingsGoal
import com.example.data.repository.AiCoachRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CoachUiState {
    data object Idle : CoachUiState
    data object Loading : CoachUiState
    data class Success(val advice: CoachAdvice) : CoachUiState
    data class Error(val message: String) : CoachUiState
}

class CoachViewModel(
    private val aiRepository: AiCoachRepository = AiCoachRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<CoachUiState>(CoachUiState.Idle)
    val uiState: StateFlow<CoachUiState> = _uiState.asStateFlow()

    fun analyzeWithGemini(
        currency: String,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>,
        goals: List<SavingsGoal>
    ) {
        viewModelScope.launch {
            _uiState.value = CoachUiState.Loading
            try {
                val result = aiRepository.getSmartCoachAdvice(currency, transactions, budgets, goals)
                _uiState.value = result.fold(
                    onSuccess = { CoachUiState.Success(it) },
                    onFailure = { err ->
                        CoachUiState.Error(err.localizedMessage ?: "Unable to reach AI Smart Coach.")
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun loadRuleBasedFallback(
        currency: String,
        transactions: List<CashyTransaction>,
        budgets: List<CategoryBudget>,
        goals: List<SavingsGoal>
    ) {
        val fallback = aiRepository.buildRuleBasedFallback(currency, transactions, budgets, goals)
        _uiState.value = CoachUiState.Success(fallback)
    }
}
