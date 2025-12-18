package com.shalatan.shashanktask.ui.home.data.repository

import com.shalatan.shashanktask.ui.home.data.HoldingsApi
import com.shalatan.shashanktask.core.network.Result
import com.shalatan.shashanktask.ui.home.data.mapper.HoldingMapper
import com.shalatan.shashanktask.ui.home.domain.model.Holding
import com.shalatan.shashanktask.ui.home.domain.repository.HoldingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class HoldingsRepositoryImpl @Inject constructor(
    private val api: HoldingsApi, private val mapper: HoldingMapper
) : HoldingsRepository {

    override fun getHoldings(): Flow<Result<List<Holding>>> = flow {
        try {
            // Emit loading state
            emit(Result.Loading)

            // Fetch data from API
            val response = api.getHoldings()

            // Map DTOs to domain models
            val holdings = mapper.toDomainList(response.data.userHolding)

            // Emit success with data
            emit(Result.Success(holdings))

        } catch (e: HttpException) {
            // HTTP error (4xx, 5xx)
            emit(
                Result.Error(
                    message = "Server error: ${e.message()}", exception = e
                )
            )
        } catch (e: IOException) {
            // Network error (no internet, timeout)
            emit(
                Result.Error(
                    message = "Network error. Please check your connection.", exception = e
                )
            )
        } catch (e: Exception) {
            // Unknown error
            emit(
                Result.Error(
                    message = "An unexpected error occurred: ${e.localizedMessage}", exception = e
                )
            )
        }
    }
}