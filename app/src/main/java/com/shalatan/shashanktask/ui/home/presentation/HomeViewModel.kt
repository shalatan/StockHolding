package com.shalatan.shashanktask.ui.home.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shalatan.shashanktask.ui.home.domain.usecase.CalculatePortfolioSummaryUseCase
import com.shalatan.shashanktask.ui.home.domain.usecase.GetHoldingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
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

            /** Load initial data here **/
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
            is HomeContract.Action.LoadHoldings -> loadHoldings()
            is HomeContract.Action.RefreshHoldings -> {
//                refreshHoldings()
            }

            is HomeContract.Action.ToggleSummaryExpansion -> {
//                toggleSummaryExpansion()
            }

            is HomeContract.Action.ClearError -> {
//                clearError()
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
//                when (currentHoldingsResult) {
//
//                }
            }
        }
    }
}