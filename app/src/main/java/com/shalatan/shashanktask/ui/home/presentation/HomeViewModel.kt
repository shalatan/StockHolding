package com.shalatan.shashanktask.ui.home.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shalatan.shashanktask.core.network.Result
import com.shalatan.shashanktask.ui.home.domain.usecase.CalculatePortfolioSummaryUseCase
import com.shalatan.shashanktask.ui.home.domain.usecase.GetHoldingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHoldingsUseCase: GetHoldingsUseCase,
    private val calculatePortfolioSummaryUseCase: CalculatePortfolioSummaryUseCase
) : ViewModel() {

    private val _effect = Channel<HomeContract.Effect>()
    val effect = _effect.receiveAsFlow()

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(HomeContract.State())
    val state = _state.onStart {
        if (!hasLoadedInitialData) {
            onAction(HomeContract.Action.LoadHoldings)

            hasLoadedInitialData = true
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeContract.State()
    )

    fun onAction(action: HomeContract.Action) {
        Log.e("SHA_DEBUG", "triggering action $action")
        when (action) {
            is HomeContract.Action.LoadHoldings -> {
                loadHoldings()
            }

            is HomeContract.Action.ToggleSummaryExpansion -> {
                toggleSummaryExpansion()
            }

            is HomeContract.Action.ClearError -> {
                clearError()
            }
        }
    }

    /**
     * Loads holdings from repository
     */
    private fun loadHoldings() {
        viewModelScope.launch {
            getHoldingsUseCase().collect { currentHoldingsResult ->
                Log.e("SHA_DEBUG", "currentHoldingsResult $currentHoldingsResult")
                when (currentHoldingsResult) {
                    Result.Loading -> {
                        _state.update { it.copy(isLoading = true, error = null) }
                    }

                    is Result.Success -> {
                        val holdings = currentHoldingsResult.data
                        val summary = calculatePortfolioSummaryUseCase(holdings)

                        _state.update {
                            it.copy(
                                holdings = holdings,
                                portfolioSummary = summary,
                                isLoading = false,
                                error = null
                            )
                        }
                    }

                    is Result.Error -> {
                        _state.update {
                            it.copy(
                                isLoading = false, error = currentHoldingsResult.message
                            )
                        }

                        // Send effect to show error
                        _effect.send(HomeContract.Effect.ShowError(currentHoldingsResult.message))
                    }
                }
            }
        }
    }

    /**
     * toggle summary expansion
     */
    private fun toggleSummaryExpansion() {
        _state.update {
            it.copy(isSummaryExpanded = !it.isSummaryExpanded)
        }
    }

    /**
     * clear error state
     */
    private fun clearError() {
        _state.update { it.copy(error = null) }
    }

}