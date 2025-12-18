package com.shalatan.shashanktask.ui.home.data.dto

import com.google.gson.annotations.SerializedName

data class HoldingsData(
    @SerializedName("userHolding") val userHolding: List<HoldingDto>
)
