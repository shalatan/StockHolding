package com.shalatan.shashanktask.ui.home.domain.model

data class Holding(
    val symbol: String,
    val quantity: Int,
    val lastTradedPrice: Double,  // ltp
    val averagePrice: Double,      // avgPrice
    val closePrice: Double         // close
) {
    /**
     * Current value of this holding
     * Formula: LTP * Quantity
     */
    val currentValue: Double
        get() = lastTradedPrice * quantity

    /**
     * Total investment for this holding
     * Formula: Average Price * Quantity
     */
    val investmentValue: Double
        get() = averagePrice * quantity

    /**
     * Profit/Loss for this holding
     * Formula: Current Value - Investment Value
     */
    val profitAndLoss: Double
        get() = currentValue - investmentValue

    /**
     * Today's Profit/Loss for this holding
     * Formula: (Close - LTP) * Quantity
     */
    val todaysProfitAndLoss: Double
        get() = (closePrice - lastTradedPrice) * quantity
}