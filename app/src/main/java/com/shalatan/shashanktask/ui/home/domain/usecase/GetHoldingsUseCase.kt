package com.shalatan.shashanktask.ui.home.domain.usecase

import com.shalatan.shashanktask.core.network.Result
import com.shalatan.shashanktask.ui.home.domain.model.Holding
import com.shalatan.shashanktask.ui.home.domain.repository.HoldingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHoldingsUseCase @Inject constructor(
    private val repository: HoldingsRepository
) {
    operator fun invoke(): Flow<Result<List<Holding>>> {
        return repository.getHoldings()
    }
}