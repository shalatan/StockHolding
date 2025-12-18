package com.shalatan.shashanktask.ui.home.domain.model

data class PortfolioSummary(
    val currentValue: Double,
    val totalInvestment: Double,
    val totalProfitAndLoss: Double,
    val todaysProfitAndLoss: Double
) {
    /**
     * Percentage gain/loss
     */
    val profitAndLossPercentage: Double
        get() = if (totalInvestment > 0) {
            (totalProfitAndLoss / totalInvestment) * 100
        } else 0.0
}