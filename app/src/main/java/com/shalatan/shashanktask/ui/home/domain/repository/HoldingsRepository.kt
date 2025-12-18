package com.shalatan.shashanktask.ui.home.domain.repository

import com.shalatan.shashanktask.core.network.Result
import com.shalatan.shashanktask.ui.home.domain.model.Holding
import kotlinx.coroutines.flow.Flow

interface HoldingsRepository {

    fun getHoldings(): Flow<Result<List<Holding>>>
}