package com.dmitry.yume.presentation.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.PagingData
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.domain.models.AnimeDetailed
import com.dmitry.yume.domain.models.ExploreData
import com.dmitry.yume.domain.models.Genre
import com.dmitry.yume.domain.models.HomeData
import com.dmitry.yume.domain.models.PlaybackCatalog
import com.dmitry.yume.domain.models.PlaybackEpisode
import com.dmitry.yume.domain.models.PlaybackSource
import com.dmitry.yume.domain.models.ProgressData
import com.dmitry.yume.domain.models.ProgressItemData
import com.dmitry.yume.domain.models.Provider
import com.dmitry.yume.domain.models.RankedAnime
import com.dmitry.yume.domain.models.Season
import com.dmitry.yume.domain.models.Section
import com.dmitry.yume.domain.models.Status
import com.dmitry.yume.domain.models.VideoQuality
import com.dmitry.yume.domain.models.Voiceover
import com.dmitry.yume.domain.models.WatchStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object PreviewData {

    val heroes = listOf(
        Anime(
            id = 1,
            title = "Дандадан 3",
            titleEn = "Dandadan Season 3",
            posterUrl = DANDADAN,
            year = 2027,
            rating = null,
            status = "anons",
            favorite = false,
            kind = "tv",
            episodes = 12,
            episodesAvailable = 0,
            genres = listOf("Экшен", "Комедия", "Сверхъестественное"),
        ),
        Anime(
            id = 2, title = "Магическая битва: Смертельная миграция", titleEn = "Jujutsu Kaisen",
            posterUrl = JJK, year = 2026, rating = 8.7,
            status = "ongoing", favorite = true, kind = "tv",
            episodes = 12, episodesAvailable = 7,
            genres = listOf("Экшен", "Сверхъестественное"),
            watchStatus = WatchStatus.Watching,
        ),
        Anime(
            id = 3,
            title = "Фрирен",
            titleEn = "Sousou no Frieren",
            posterUrl = FRIEREN,
            year = 2023,
            rating = 9.3,
            status = "released",
            favorite = false,
            kind = "tv",
            episodes = 28,
            episodesAvailable = 28,
            genres = listOf("Приключения", "Драма", "Фэнтези"),
            watchStatus = WatchStatus.Completed,
            myScore = 10,
        ),
    )

    val listCards = listOf(
        Anime(
            id = 21,
            title = "Провожающая в последний путь Фрирен: путешествие после победы над королём демонов",
            titleEn = "Frieren: Beyond Journey's End — The Journey After the Demon King's Defeat",
            posterUrl = FRIEREN,
            year = 2023,
            rating = 9.3,
            status = "released",
            favorite = true,
            kind = "tv",
            episodes = 28,
            episodesAvailable = 28,
            genres = listOf("Приключения", "Драма", "Фэнтези"),
            watchStatus = WatchStatus.Completed,
            myScore = 10,
        ),
        Anime(
            id = 22, title = "Магическая битва: Смертельная миграция — начало игры на выживание",
            titleEn = "Jujutsu Kaisen: The Culling Game — Let the Battle for Survival Begin",
            posterUrl = JJK, year = 2026, rating = 8.7,
            status = "ongoing", favorite = false, kind = "tv",
            episodes = 12, episodesAvailable = 7,
            genres = listOf("Экшен", "Сверхъестественное"),
            watchStatus = WatchStatus.Watching, myScore = 8,
        ),
        Anime(
            id = 23, title = "Магическая битва 0", titleEn = "Jujutsu Kaisen 0",
            posterUrl = JJK, year = 2021, rating = 8.4,
            status = "released", favorite = false, kind = "movie",
            episodes = 1, episodesAvailable = 1,
            genres = listOf("Экшен", "Сверхъестественное"),
            watchStatus = WatchStatus.Planned,
        ),
        Anime(
            id = 24, title = "Дандадан", titleEn = "Dan Da Dan",
            posterUrl = DANDADAN, year = 2024, rating = 8.5,
            status = "released", favorite = false, kind = "tv",
            episodes = 12, episodesAvailable = 12,
            genres = listOf("Экшен", "Комедия", "Сверхъестественное"),
            watchStatus = WatchStatus.Dropped, myScore = 5,
        ),
        Anime(
            id = 25, title = "Дандадан 3", titleEn = "Dan Da Dan Season 3",
            posterUrl = DANDADAN, year = 2027, rating = null,
            status = "anons", airedOn = "2027-10-01", airedOnPrecision = "month",
            favorite = false, kind = "tv",
            episodes = 12, episodesAvailable = 0,
            genres = listOf("Экшен", "Комедия", "Сверхъестественное"),
        ),
    )

    val searchResults = listCards.filter { it.title?.startsWith("Магическая битва") == true }

    val playbackSources = listOf(
        PlaybackSource(
            Provider.Kodik,
            listOf(
                Voiceover(1, "AniLibria", VideoQuality.FHD, JJK),
                Voiceover(2, "Оригинал с субтитрами", VideoQuality.HD, JJK),
            ),
        ),
        PlaybackSource(Provider.Libria, listOf(Voiceover(3, "AniLibria", VideoQuality.FHD, JJK))),
    )
    val playbackCatalog = PlaybackCatalog(
        animeId = 22,
        title = "Магическая битва: Смертельная миграция",
        episodesTotal = 12,
        episodesAvailable = 7,
        hasKodik = true,
        hasLibria = true,
        episodes = (1..12).map { number ->
            PlaybackEpisode(
                number = number,
                title = if (number == 1) "Начало игры" else null,
                airDate = "",
                isAvailable = number <= 7,
                sources = if (number <= 7) playbackSources else emptyList(),
            )
        },
    )

    val genres = listOf(Genre(1, "Экшен"), Genre(2, "Драма"), Genre(3, "Фэнтези"), Genre(4, "Комедия"))

    val detail = AnimeDetailed(
        id = 22,
        title = "Магическая битва: Смертельная миграция",
        titleEn = "Jujutsu Kaisen: The Culling Game",
        posterUrl = JJK,
        year = 2026,
        rating = 8.7,
        hasKodik = true,
        watchStatus = WatchStatus.Watching,
        favorite = true,
        score = 8,
        isAvailable = true,
        description = "После событий в Сибуе Юдзи и его друзья вступают в опасную игру, "
            + "чтобы спасти тех, кто оказался внутри барьеров.",
        duration = 24,
        genres = listOf("Экшен", "Сверхъестественное", "Драма"),
        studios = listOf("MAPPA"),
        tags = listOf("Магия", "Проклятия", "Сражения", "Школа", "Дружба", "Демоны"),
        relations = listOf(listCards[2]),
        kind = "tv",
        releaseStatus = "ongoing",
        ageRating = "r",
        episodesTotal = 12,
        episodesAvailable = 7,
    )

    val personal = Status(detail.id, detail.watchStatus, detail.favorite, detail.score, review = null)

    val ranking = listOf(
        RankedAnime(10, "Атака титанов", "Shingeki no Kyojin", DANDADAN, 2013, 8.5, "released", false, "tv", rank = 1),
        RankedAnime(11, "Стальной алхимик: Братство", "Fullmetal Alchemist: Brotherhood", JJK, 2009, 9.1, "released", true, "tv", rank = 2),
        RankedAnime(12, "Человек-бензопила", "Chainsaw Man", FRIEREN, 2022, 8.6, "released", false, "tv", rank = 3),
        RankedAnime(13, "Поднятие уровня в одиночку", "Solo Leveling", DANDADAN, 2024, 8.3, "ongoing", false, "tv", watchStatus = WatchStatus.Planned, rank = 4),
        RankedAnime(14, "Твоё имя", "Kimi no Na wa", JJK, 2016, 8.8, "released", false, "movie", rank = 5),
        // Worst case: almost everything is missing, including the poster.
        RankedAnime(15, "Очень длинное название тайтла, чтобы проверить перенос строк", null, null, null, null, null, false, null, rank = 6),
    )

    val homeData = HomeData(
        updated = "2026-10-09T12:00:00Z",
        hero = heroes,
        ranking = ranking,
    )

    val progress = ProgressData(
        items = listOf(
            ProgressItemData(1, "Дандадан", DANDADAN, 5, positionMs = 12 * 60_000L, durationMs = 24 * 60_000L, isCompleted = false, sourceProvider = Provider.Kodik, voiceoverId = null),
            ProgressItemData(2, "Магическая битва", JJK, 12, positionMs = 2 * 60_000L, durationMs = 24 * 60_000L, isCompleted = false, sourceProvider = Provider.Libria, voiceoverId = null),
            ProgressItemData(3, "Фрирен", FRIEREN, 28, positionMs = 24 * 60_000L, durationMs = 24 * 60_000L, isCompleted = true, sourceProvider = null, voiceoverId = null),
        )
    )

    // Same shape as the real /explore response: 4 seasons, the current one is default, 3 posters each.
    val seasons = listOf(
        Season(
            key = "summer_2026", label = "Лето 2026", position = "past", isDefault = false,
            total = 77, posters = listOf(JJK, FRIEREN, DANDADAN), endpoint = "/explore/seasons/summer_2026",
        ),
        Season(
            key = "fall_2026", label = "Осень 2026", position = "current", isDefault = true,
            total = 82, posters = listOf(DANDADAN, JJK, FRIEREN), endpoint = "/explore/seasons/fall_2026",
        ),
        Season(
            key = "winter_2027", label = "Зима 2027", position = "upcoming", isDefault = false,
            total = 55, posters = listOf(FRIEREN, DANDADAN, JJK), endpoint = "/explore/seasons/winter_2027",
        ),
        Season(
            key = "spring_2027", label = "Весна 2027", position = "upcoming", isDefault = false,
            total = 19, posters = listOf(JJK, DANDADAN, FRIEREN), endpoint = "/explore/seasons/spring_2027",
        ),
    )

    // Same shape as the real /explore response: 4 sections, 3 posters each.
    val sections = listOf(
        Section(
            key = "anons", title = "Анонсы", subtitle = "Скоро выйдут",
            total = 301, posters = listOf(DANDADAN, JJK, FRIEREN), endpoint = "/explore/anons",
        ),
        Section(
            key = "ongoing", title = "Онгоинги", subtitle = "Выходят прямо сейчас",
            total = 89, posters = listOf(JJK, FRIEREN, DANDADAN), endpoint = "/explore/ongoing",
        ),
        Section(
            key = "recently_finished", title = "Недавно завершённые", subtitle = "Можно смотреть целиком",
            total = 72, posters = listOf(FRIEREN, DANDADAN, JJK), endpoint = "/explore/recently-finished",
        ),
        Section(
            key = "top_past", title = "Проверено временем", subtitle = "100 тайтлов, которые стоит посмотреть",
            total = 100, posters = listOf(DANDADAN, FRIEREN, JJK), endpoint = "/explore/top",
        ),
    )

    val explore = ExploreData(
        updated = "2026-10-21",
        seasons = seasons,
        sections = sections,
    )

    // Worst cases for separate previews, not part of the realistic lists above.
    // Season is announced, but nothing has posters yet.
    val emptySeason = Season(
        key = "summer_2027", label = "Лето 2027", position = "upcoming", isDefault = false,
        total = 3, posters = emptyList(), endpoint = "/explore/seasons/summer_2027",
    )

    // Long texts and a single poster.
    val longSection = Section(
        key = "long", title = "Очень длинное название подборки, чтобы проверить перенос строк",
        subtitle = "И такое же длинное описание под ним, которое тоже может не поместиться в одну строку",
        total = 1, posters = listOf(JJK), endpoint = "/explore/long",
    )
}

@Composable
fun rememberPreviewAnime(items: List<Anime> = PreviewData.listCards): StateFlow<PagingData<Anime>> =
    remember(items) { MutableStateFlow(PagingData.from(items)) }
