package com.yohai.mycoffee

import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

@Serializable
data class CoffeeDto(
    val id: Long? = null,
    val name: String,
    val roaster: String,
    val roastDate: String,
    val openDate: String? = null,
    val finishDate: String? = null,
    val state: String,
    val size: Double,
    val remainingWeight: Double? = null,
    val rating: Int? = null,
    val origin: String? = null,
    val process: String? = null,
    val tastingNotes: String? = null,
    val height: Int? = null,
    val species: String? = null,
)

@Serializable
data class BrewDto(
    val id: Long? = null,
    val coffeeStockId: Long,
    val date: String,
    val method: String,
    val dose: Double,
    val brewTime: Int,
    val yield: Double? = null,
    val notes: String? = null,
    val tastingNotes: String? = null,
    val tastingTags: String? = null,
    val whatWentWell: String? = null,
    val whatToImprove: String? = null,
    val wouldMakeAgain: Boolean? = null,
)

@Serializable
data class ExportDto(
    val version: Int = 1,
    val exportedAt: String? = null,
    val coffee: List<CoffeeDto>,
    val brews: List<BrewDto>,
)

@Serializable
data class ImportResult(val coffee: Int, val brews: Int)

@Serializable
data class ErrorResponse(val error: String)

class ApiException(
    val status: HttpStatusCode,
    override val message: String,
) : RuntimeException(message)
