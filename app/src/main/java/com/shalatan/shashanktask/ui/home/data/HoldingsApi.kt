package com.shalatan.shashanktask.ui.home.data

import com.shalatan.shashanktask.ui.home.data.dto.HoldingsResponse
import retrofit2.http.GET

interface HoldingsApi {

    @GET("/")
    suspend fun getHoldings(): HoldingsResponse
}