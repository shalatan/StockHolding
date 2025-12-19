package com.shalatan.shashanktask

import com.shalatan.shashanktask.ui.home.domain.model.Holding
import com.shalatan.shashanktask.ui.home.domain.usecase.CalculatePortfolioSummaryUseCase
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CalculatePortfolioSummaryUseCaseTest {

    private lateinit var calculatePortfolioSummaryUseCase: CalculatePortfolioSummaryUseCase

    @Before
    fun setUp() {
        calculatePortfolioSummaryUseCase = CalculatePortfolioSummaryUseCase()
    }

    @Test
    fun `invoke with empty holdings returns zero summary`() {
        val holdings = emptyList<Holding>()
        val result = calculatePortfolioSummaryUseCase(holdings)

        assertEquals(0.0, result.currentValue, 0.01)
        assertEquals(0.0, result.totalInvestment, 0.01)
        assertEquals(0.0, result.totalProfitAndLoss, 0.01)
        assertEquals(0.0, result.todaysProfitAndLoss, 0.01)
    }

    @Test
    fun `invoke calculates correct summary for multiple holdings`() {
        val holdings = listOf(
            Holding("MAHABANK", 990, 38.05, 35.0, 40.0),
            Holding("ICICI", 100, 118.25, 110.0, 105.0),
            Holding("SBI", 150, 550.05, 501.0, 590.0),
            Holding("RELIANCE", 50, 2500.0, 2450.0, 2600.0)
        )

        val result = calculatePortfolioSummaryUseCase(holdings)

        // Corrected exact values (verified with precise calc)
        assertEquals(257002.0, result.currentValue, 0.01)
        assertEquals(243300.0, result.totalInvestment, 0.01)
        assertEquals(13702.0, result.totalProfitAndLoss, 0.01)
        assertEquals(11598.0, result.todaysProfitAndLoss, 0.01)
    }

    @Test
    fun `invoke handles single holding correctly`() {
        val holdings = listOf(
            Holding("TCS", 150, 3500.0, 3400.0, 3300.0)
        )

        val result = calculatePortfolioSummaryUseCase(holdings)

        assertEquals(525000.0, result.currentValue, 0.01)
        assertEquals(510000.0, result.totalInvestment, 0.01)
        assertEquals(15000.0, result.totalProfitAndLoss, 0.01)
        assertEquals(
            -30000.0, result.todaysProfitAndLoss, 0.01
        )
    }
}