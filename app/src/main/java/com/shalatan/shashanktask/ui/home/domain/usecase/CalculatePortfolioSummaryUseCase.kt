package com.shalatan.shashanktask.ui.home.domain.usecase

import com.shalatan.shashanktask.ui.home.domain.model.Holding
import com.shalatan.shashanktask.ui.home.domain.model.PortfolioSummary
import javax.inject.Inject

class CalculatePortfolioSummaryUseCase @Inject constructor() {

    /**
     * Calculates portfolio summary from list of holdings
     *
     * Calculations:
     * 1. Current value = sum of (LTP * quantity) of all holdings
     * 2. Total investment = sum of (Average Price * quantity) of all holdings
     * 3. Total PNL = Current value - Total Investment
     * 4. Today's PNL = sum of ((Close - LTP) * quantity) of all holdings
     *
     * @param holdings List of holdings to calculate summary from
     * @return PortfolioSummary with all calculated values
     */
    operator fun invoke(holdings: List<Holding>): PortfolioSummary {
        if (holdings.isEmpty()) {
            return PortfolioSummary(
                currentValue = 0.0,
                totalInvestment = 0.0,
                totalProfitAndLoss = 0.0,
                todaysProfitAndLoss = 0.0
            )
        }

        // Calculate current value: sum of (LTP * quantity)
        val currentValue = holdings.sumOf { holding ->
            holding.lastTradedPrice * holding.quantity
        }

        // Calculate total investment: sum of (Average Price * quantity)
        val totalInvestment = holdings.sumOf { holding ->
            holding.averagePrice * holding.quantity
        }

        // Calculate total P&L: Current value - Total Investment
        val totalProfitAndLoss = currentValue - totalInvestment

        // Calculate today's P&L: sum of ((Close - LTP) * quantity)
        val todaysProfitAndLoss = holdings.sumOf { holding ->
            (holding.closePrice - holding.lastTradedPrice) * holding.quantity
        }

        return PortfolioSummary(
            currentValue = currentValue,
            totalInvestment = totalInvestment,
            totalProfitAndLoss = totalProfitAndLoss,
            todaysProfitAndLoss = todaysProfitAndLoss
        )
    }
}
