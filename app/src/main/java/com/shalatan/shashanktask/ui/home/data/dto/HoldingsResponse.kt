package com.shalatan.shashanktask.ui.home.data.dto

import com.google.gson.annotations.SerializedName

data class HoldingsResponse(
    @SerializedName("data") val data: HoldingsData
)