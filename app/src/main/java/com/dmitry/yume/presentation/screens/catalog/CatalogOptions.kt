package com.dmitry.yume.presentation.screens.catalog

import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.domain.models.SearchOptions

data class CatalogOptions(
    val filters: FilterOptions = FilterOptions(),
    val sorting: SortingOptions = SortingOptions()
)

data class FilterOptions(
    val genres: Set<Int> = emptySet(),
    val excludeGenres: Set<Int> = emptySet(),
    val tags: Set<Int> = emptySet(),
    val excludeTags: Set<Int> = emptySet(),
    val anyGenre: Boolean = false,
    val anyTag: Boolean = false,
    val statuses: Set<ReleaseStatus> = emptySet(),
    val yearFrom: Int? = null,
    val yearTo: Int? = null,
    val minRating: Double? = null,
    val maxRating: Double? = null,
    val kinds: Set<AnimeKind> = emptySet(),
    val collections: Set<WatchStatus> = emptySet(),
    val excludeCollections: Set<WatchStatus> = emptySet(),
)

internal val FilterOptions.yearError: String?
    get() = when {
        yearFrom != null && yearFrom !in 1900..2100 || yearTo != null && yearTo !in 1900..2100 ->
            "Введите год от 1900 до 2100"
        yearFrom != null && yearTo != null && yearFrom > yearTo ->
            "Начальный год должен быть не позже конечного"
        else -> null
    }

data class SortingOptions(
    val sort: Sort = Sort.Rating,
    val order: Order = Order.Desc
)


fun CatalogOptions.toDomain() = SearchOptions(
    genreIds = filters.genres.toList(),
    tagIds = filters.tags.toList(),
    excludeTagIds = filters.excludeTags.toList(),
    anyGenre = filters.anyGenre,
    anyTag = filters.anyTag,
    excludeGenreIds = filters.excludeGenres.toList(),
    statuses = filters.statuses.map { it.raw },
    yearFrom = filters.yearFrom,
    yearTo = filters.yearTo,
    minRating = filters.minRating,
    maxRating = filters.maxRating,
    kinds = filters.kinds.map { it.raw },
    watchStatuses = filters.collections.toList(),
    excludeWatchStatuses = filters.excludeCollections.toList(),
    sort = sorting.sort.toRaw(),
    order = sorting.order.toRaw(),
)

enum class ReleaseStatus(
    val raw: String,
    val title: String,
){
    Anons("anons", "Анонс"),
    Ongoing("ongoing", "Онгоинг"),
    Released("released", "Вышел"),
}

enum class Sort {
    Rating,
    Year,
    Updated,
    Title;

    fun toRaw(): String = when (this) {
        Rating -> "rating"
        Year -> "year"
        Updated -> "updated"
        Title -> "title"
    }

    fun toUi(): String = when (this) {
        Rating -> "Рейтинг"
        Year -> "Год"
        Updated -> "Обновление"
        Title -> "Название"
    }
}

enum class Order {
    Asc,
    Desc;

    fun toRaw(): String = when (this) {
        Asc -> "asc"
        Desc -> "desc"
    }
}

enum class AnimeKind(
    val raw: String,
    val title: String,
) {
    Tv("tv", "Сериал"),
    Movie("movie", "Фильм"),
    Ova("ova", "OVA"),
    Ona("ona", "ONA"),
    Special("special", "Спешл"),
}
