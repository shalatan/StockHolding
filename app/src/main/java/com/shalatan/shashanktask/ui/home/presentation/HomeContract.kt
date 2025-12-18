package com.shalatan.shashanktask.ui.home.presentation

import com.shalatan.shashanktask.ui.home.domain.model.Holding
import com.shalatan.shashanktask.ui.home.domain.model.PortfolioSummary

object HomeContract {

    data class State(
        val holdings: List<Holding> = emptyList(),
        val portfolioSummary: PortfolioSummary? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSummaryExpanded: Boolean = true
    )

    sealed interface Action {
        data object LoadHoldings : Action
        data object RefreshHoldings : Action
        data object ToggleSummaryExpansion : Action
        data object ClearError : Action
    }

    sealed interface Effect {

        data class ShowError(val message: String) : Effect

        data object ShowRefreshSuccess : Effect
    }
}