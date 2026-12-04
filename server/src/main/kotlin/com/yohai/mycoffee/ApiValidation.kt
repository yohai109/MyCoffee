package com.yohai.mycoffee

import com.yohai.mycoffee.database.BrewMethod
import com.yohai.mycoffee.database.BrewRecord
import com.yohai.mycoffee.database.CoffeeState
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.ProcessMethod
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.LocalDate

private const val MAX_NAME_LENGTH = 200
private const val MAX_NOTES_LENGTH = 5_000
private const val MAX_WEIGHT_GRAMS = 1_000_000.0
private const val MAX_BREW_TIME_SECONDS = 86_400
private const val MAX_HEIGHT_METERS = 10_000
const val MAX_IMPORT_RECORDS = 50_000

internal data class ImportedData(
    val stock: List<CoffeeStock>,
    val brews: List<BrewRecord>,
)

internal fun CoffeeDto.toEntity(id: Long): CoffeeStock {
    val roast = requiredDate(roastDate, "roastDate")
    val open = optionalDate(openDate, "openDate")
    val finish = optionalDate(finishDate, "finishDate")
    if (open != null && open < roast) {
        throw badRequest("openDate must not be before roastDate")
    }
    if (finish != null && finish < (open ?: roast)) {
        throw badRequest("finishDate must not be before openDate or roastDate")
    }

    val parsedSize = positiveWeight(size, "size")
    val parsedRemaining = remainingWeight?.let { weight(it, "remainingWeight") }
    if (parsedRemaining != null && parsedRemaining > parsedSize) {
        throw badRequest("remainingWeight must not exceed size")
    }
    val parsedRating = rating?.let {
        if (it !in 1..5) throw badRequest("rating must be between 1 and 5")
        it
    }
    val parsedHeight = height?.let {
        if (it !in 1..MAX_HEIGHT_METERS) {
            throw badRequest("height must be between 1 and $MAX_HEIGHT_METERS")
        }
        it
    }

    return CoffeeStock(
        id = id,
        name = requiredText(name, "name", MAX_NAME_LENGTH),
        roaster = requiredText(roaster, "roaster", MAX_NAME_LENGTH),
        roastDate = roast,
        openDate = open,
        finishDate = finish,
        state = parseEnum<CoffeeState>(state, "state"),
        size = parsedSize,
        remainingWeight = parsedRemaining,
        rating = parsedRating,
        origin = optionalText(origin, "origin", MAX_NAME_LENGTH),
        process = process?.takeIf { it.isNotBlank() }?.let {
            parseEnum<ProcessMethod>(it, "process")
        },
        tastingNotes = optionalText(tastingNotes, "tastingNotes", MAX_NOTES_LENGTH),
        height = parsedHeight,
        species = optionalText(species, "species", MAX_NAME_LENGTH),
    )
}

internal fun BrewDto.toEntity(id: Long): BrewRecord {
    if (coffeeStockId <= 0) throw badRequest("coffeeStockId must be a positive integer")
    if (brewTime !in 0..MAX_BREW_TIME_SECONDS) {
        throw badRequest("brewTime must be between 0 and $MAX_BREW_TIME_SECONDS seconds")
    }

    return BrewRecord(
        id = id,
        coffeeStockId = coffeeStockId,
        date = requiredDate(date, "date"),
        method = parseEnum<BrewMethod>(method, "method"),
        dose = positiveWeight(dose, "dose"),
        brewTime = brewTime,
        yield = yield?.let { weight(it, "yield") },
        notes = optionalText(notes, "notes", MAX_NOTES_LENGTH),
        tastingNotes = optionalText(tastingNotes, "tastingNotes", MAX_NOTES_LENGTH),
        tastingTags = optionalText(tastingTags, "tastingTags", MAX_NOTES_LENGTH),
        whatWentWell = optionalText(whatWentWell, "whatWentWell", MAX_NOTES_LENGTH),
        whatToImprove = optionalText(whatToImprove, "whatToImprove", MAX_NOTES_LENGTH),
        wouldMakeAgain = wouldMakeAgain,
    )
}

internal fun CoffeeStock.toDto() = CoffeeDto(
    id = id,
    name = name,
    roaster = roaster,
    roastDate = roastDate.toString(),
    openDate = openDate?.toString(),
    finishDate = finishDate?.toString(),
    state = state.name,
    size = size,
    remainingWeight = remainingWeight,
    rating = rating,
    origin = origin,
    process = process?.name,
    tastingNotes = tastingNotes,
    height = height,
    species = species,
)

internal fun BrewRecord.toDto() = BrewDto(
    id = id,
    coffeeStockId = coffeeStockId,
    date = date.toString(),
    method = method.name,
    dose = dose,
    brewTime = brewTime,
    yield = yield,
    notes = notes,
    tastingNotes = tastingNotes,
    tastingTags = tastingTags,
    whatWentWell = whatWentWell,
    whatToImprove = whatToImprove,
    wouldMakeAgain = wouldMakeAgain,
)

internal fun validateImport(payload: ExportDto): ImportedData {
    if (payload.version != 1) {
        throw badRequest("unsupported export version: ${payload.version}")
    }
    if (payload.coffee.size + payload.brews.size > MAX_IMPORT_RECORDS) {
        throw ApiException(
            HttpStatusCode.PayloadTooLarge,
            "import contains more than $MAX_IMPORT_RECORDS records",
        )
    }

    val stockIds = mutableSetOf<Long>()
    val stock = payload.coffee.map { dto ->
        val id = dto.id ?: throw badRequest("coffee id is required for import")
        if (id <= 0 || !stockIds.add(id)) {
            throw badRequest("coffee ids must be unique positive integers")
        }
        dto.toEntity(id)
    }

    val brewIds = mutableSetOf<Long>()
    val brews = payload.brews.map { dto ->
        val id = dto.id ?: throw badRequest("brew id is required for import")
        if (id <= 0 || !brewIds.add(id)) {
            throw badRequest("brew ids must be unique positive integers")
        }
        if (dto.coffeeStockId !in stockIds) {
            throw badRequest("brew $id references a coffeeStockId that is not in the import")
        }
        dto.toEntity(id)
    }

    return ImportedData(stock, brews)
}

private fun badRequest(message: String) = ApiException(HttpStatusCode.BadRequest, message)

private fun requiredText(value: String, field: String, maxLength: Int): String {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) throw badRequest("$field is required")
    if (trimmed.length > maxLength) {
        throw badRequest("$field must be at most $maxLength characters")
    }
    return trimmed
}

private fun optionalText(value: String?, field: String, maxLength: Int): String? {
    val trimmed = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (trimmed.length > maxLength) {
        throw badRequest("$field must be at most $maxLength characters")
    }
    return trimmed
}

private fun requiredDate(value: String, field: String): LocalDate = try {
    LocalDate.parse(value.trim())
} catch (_: IllegalArgumentException) {
    throw badRequest("$field must be an ISO-8601 date")
}

private fun optionalDate(value: String?, field: String): LocalDate? = value?.takeIf { it.isNotBlank() }?.let { requiredDate(it, field) }

private fun positiveWeight(value: Double, field: String): Double {
    if (!value.isFinite() || value <= 0.0 || value > MAX_WEIGHT_GRAMS) {
        throw badRequest("$field must be greater than 0 and at most $MAX_WEIGHT_GRAMS")
    }
    return value
}

private fun weight(value: Double, field: String): Double {
    if (!value.isFinite() || value < 0.0 || value > MAX_WEIGHT_GRAMS) {
        throw badRequest("$field must be between 0 and $MAX_WEIGHT_GRAMS")
    }
    return value
}

private inline fun <reified T : Enum<T>> parseEnum(value: String, field: String): T {
    val normalized = value.trim().uppercase()
    return enumValues<T>().firstOrNull { it.name == normalized }
        ?: throw badRequest(
            "$field must be one of ${enumValues<T>().joinToString { it.name }}",
        )
}
