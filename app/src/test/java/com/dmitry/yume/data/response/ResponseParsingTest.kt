package com.dmitry.yume.data.response

import com.dmitry.yume.data.request.OptionsRequest
import com.dmitry.yume.data.request.StatusRequest
import com.dmitry.yume.domain.models.SearchOptions
import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.domain.models.Provider
import com.dmitry.yume.presentation.components.premiere
import com.dmitry.yume.presentation.components.genreLine
import com.squareup.moshi.Moshi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ResponseParsingTest {
    private val moshi = Moshi.Builder().build()

    @Test fun `short anime retains premiere precision and skips blank genres`() {
        val anime = moshi.adapter(AnimeShortResponse::class.java).fromJson("""
            {"shikimori_id":42,"status":"anons","aired_on":"2027-10-01","aired_on_precision":"month",
             "year":2027,"genres":[" Драма ", "", "Фэнтези", "Драма"]}
        """.trimIndent())!!.toDomain()
        assertEquals("октябрь 2027", anime.premiere())
        assertEquals("1 октября 2027", anime.copy(airedOnPrecision = "day").premiere())
        assertEquals("2027", anime.copy(airedOnPrecision = "year").premiere())
        assertEquals("2027", anime.copy(airedOn = null).premiere())
        assertNull(anime.copy(airedOn = null, year = null).premiere())
        assertEquals("Драма, Фэнтези", anime.genreLine())
    }

    @Test fun `blank stream URLs are excluded before quality selection`() {
        val result = ResolvedPlaybackResponse(
            provider = "kodik", animeId = 1, episodeNumber = 1, voiceoverId = 2,
            streams = listOf(VideoStreamResponse("1080p", " "), VideoStreamResponse("720p", "https://example.org/video")),
            segments = null
        ).toDomain()
        assertEquals("https://example.org/video", result.streams.single().url)
    }

    @Test fun `details map release facts separately from personal status and prefer modern rating`() {
        val domain = moshi.adapter(AnimeDetailResponse::class.java).fromJson("""
            {"shikimori_id":1,"kind":"tv","status":"anons","watch_status":"planned",
             "rating":8.7,"shikimori_rating":8.5,"rating_source":"internal",
             "episodes_total":12,"episodes_available":0,"rating_mpaa":"pg_13",
             "aired_on":"2027-10-01","aired_on_precision":"month",
             "released_on":"2027-12-31","released_on_precision":"year",
             "next_episode_at":"2027-10-01T12:00:00Z","last_episode_number":3}
        """.trimIndent())!!.toDomain()
        assertEquals("anons", domain.releaseStatus)
        assertEquals(WatchStatus.Planned, domain.watchStatus)
        assertEquals("tv", domain.kind)
        assertEquals(8.7, domain.rating!!, 0.001)
        assertEquals("internal", domain.ratingSource)
        assertEquals("month", domain.airedOnPrecision)
        assertEquals("2027-10-01", domain.airedOn)
        assertEquals("year", domain.releasedOnPrecision)
        assertEquals(12, domain.episodesTotal)
        assertEquals(0, domain.episodesAvailable)
        assertEquals("pg_13", domain.ageRating)
        assertEquals(3, domain.lastEpisodeNumber)
    }

    @Test fun `score deletion serializes explicit null with application converter`() {
        val retrofit = com.dmitry.yume.di.NetworkModule.provideRetrofit(okhttp3.OkHttpClient(), moshi)
        val converter = retrofit.requestBodyConverter<com.dmitry.yume.data.request.ScoreRequest>(
            com.dmitry.yume.data.request.ScoreRequest::class.java, emptyArray(), emptyArray()
        )
        val buffer = okio.Buffer()
        converter.convert(com.dmitry.yume.data.request.ScoreRequest(null))!!.writeTo(buffer)
        assertEquals("{\"score\":null}", buffer.readUtf8())
    }

    @Test
    fun `watch status response maps the server key to a domain status`() {
        val domain = moshi.adapter(StatusResponse::class.java)
            .fromJson("""{"anime_id":1,"watch_status":"completed"}""")!!
            .toDomain()
        assertEquals(WatchStatus.Completed, domain.watchStatus)
    }

    @Test
    fun `catalog sends English keys for included and excluded watch statuses`() {
        val options = SearchOptions(
            watchStatuses = listOf(WatchStatus.Watching),
            excludeWatchStatuses = listOf(WatchStatus.Dropped),
        )

        val json = moshi.adapter(OptionsRequest::class.java).toJson(OptionsRequest.from(options))

        assertEquals(
            """{"watch_statuses":["watching"],"exclude_watch_statuses":["dropped"],"sort":"rating","order":"desc","any_genre":false,"any_tag":false}""",
            json,
        )
    }

    @Test
    fun `catalog sends separate genre and tag filters`() {
        val options = SearchOptions(
            genreIds = listOf(18, 47), tagIds = listOf(12, 14), excludeTagIds = listOf(15), anyTag = true
        )
        val body = moshi.adapter(OptionsRequest::class.java).toJson(OptionsRequest.from(options))
        assertEquals(
            """{"genre_ids":[18,47],"sort":"rating","order":"desc","tag_ids":[12,14],"exclude_tag_ids":[15],"any_genre":false,"any_tag":true}""",
            body,
        )
    }

    @Test
    fun `changing and clearing watch status use the same JSON field`() {
        val adapter = moshi.adapter(StatusRequest::class.java).serializeNulls()

        assertEquals("""{"watch_status":"planned"}""", adapter.toJson(StatusRequest(WatchStatus.Planned.raw)))
        assertEquals("""{"watch_status":null}""", adapter.toJson(StatusRequest(null)))
    }

    @Test
    fun `anime list item allows missing personalized fields`() {
        val json = """
            {
              "shikimori_id": 1,
              "title": "Title",
              "title_en": null,
              "poster_url": null,
              "year": 2026,
              "shikimori_rating": 8.5,
              "kind": "tv"
            }
        """.trimIndent()

        val response = moshi.adapter(AnimeShortResponse::class.java).fromJson(json)!!

        assertFalse(response.favorite)
        assertNull(response.watchStatus)
        assertNull(response.myScore)
    }

    @Test
    fun `anime list item maps available and total episodes`() {
        val anime = moshi.adapter(AnimeShortResponse::class.java)
            .fromJson("""{"shikimori_id":61323,"status":"ongoing","episodes":12,"episodes_available":8}""")!!
            .toDomain()

        assertEquals(12, anime.episodes)
        assertEquals(8, anime.episodesAvailable)
    }

    @Test
    fun `nullable anime fields are optional rather than required`() {
        val response = moshi.adapter(AnimeShortResponse::class.java)
            .fromJson("""{"shikimori_id":1}""")!!

        assertNull(response.title)
        assertNull(response.titleEn)
        assertNull(response.posterUrl)
        assertNull(response.year)
        assertNull(response.rating)
        assertNull(response.kind)
        assertNull(response.watchStatus)
        assertNull(response.myScore)
    }

    @Test
    fun `anime details preserve playback and personalized fields`() {
        val json = """
            {
              "shikimori_id": 1,
              "title": "Title",
              "title_en": null,
              "poster_full": null,
              "year": 2026,
              "shikimori_rating": 8.5,
              "kind": "tv",
              "has_kodik": true,
              "has_libria": false,
              "watch_status": "watching",
              "favorite": true,
              "my_score": 9
            }
        """.trimIndent()

        val domain = moshi.adapter(AnimeDetailResponse::class.java)
            .fromJson(json)!!
            .toDomain()

        assertEquals(true, domain.hasKodik)
        assertEquals(false, domain.hasLibria)
        assertEquals(WatchStatus.Watching, domain.watchStatus)
        assertEquals(true, domain.favorite)
        assertEquals(9, domain.score)
    }

    @Test
    fun `progress allows missing playback preferences`() {
        val json = """
            {
              "shikimori_id": 1,
              "title": "Title",
              "poster_thumb": null,
              "episode_number": 2,
              "position_ms": 1000,
              "duration_ms": 2000,
              "is_completed": false
            }
        """.trimIndent()

        val domain = moshi.adapter(ProgressItemResponse::class.java)
            .fromJson(json)!!
            .toDomain()

        assertNull(domain.sourceProvider)
        assertNull(domain.voiceoverId)
    }

    @Test
    fun `nullable progress presentation fields are optional`() {
        val json = """
            {
              "shikimori_id": 1,
              "episode_number": 2,
              "position_ms": 1000,
              "duration_ms": 2000,
              "is_completed": false
            }
        """.trimIndent()

        val response = moshi.adapter(ProgressItemResponse::class.java).fromJson(json)!!

        assertNull(response.title)
        assertNull(response.posterUrl)
    }

    @Test
    fun `unknown progress provider maps to undefined`() {
        val item = ProgressItemResponse(
            id = 1,
            title = null,
            posterUrl = null,
            episodeNumber = 1,
            positionMs = 0,
            durationMs = 1,
            isCompleted = false,
            sourceProvider = "new-provider",
            voiceoverId = null
        )

        assertEquals(Provider.Unknown("new-provider"), item.toDomain().sourceProvider)
    }
}
