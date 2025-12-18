package com.shalatan.shashanktask.ui.home.data.mapper

import com.shalatan.shashanktask.ui.home.data.dto.HoldingDto
import com.shalatan.shashanktask.ui.home.domain.model.Holding
import javax.inject.Inject

/**
 * Mapper to convert DTO objects to Domain models
 */
class HoldingMapper @Inject constructor() {

    fun toDomain(dto: HoldingDto): Holding {
        return Holding(
            symbol = dto.symbol,
            quantity = dto.quantity,
            lastTradedPrice = dto.ltp,
            averagePrice = dto.avgPrice,
            closePrice = dto.close
        )
    }

    fun toDomainList(dtos: List<HoldingDto>): List<Holding> {
        return dtos.map { toDomain(it) }
    }
}