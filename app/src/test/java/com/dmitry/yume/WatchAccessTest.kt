package com.dmitry.yume

import com.dmitry.yume.data.response.*
import com.dmitry.yume.domain.models.WatchRestriction
import com.dmitry.yume.presentation.screens.detail.detailPlaybackLabel
import com.squareup.moshi.Moshi
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class WatchAccessTest {
    private val link = """{"provider":"Example","url":"https://example.org/watch","logo_url":"https://example.org/logo.png"}"""
    private fun error(body: String, status: Int = 451) =
        HttpException(Response.error<Unit>(status, body.toResponseBody())).watchRestriction()

    @Test fun licensedTitleUsesPlatformsEvenWithoutInternalEpisodes() {
        val json = """{"shikimori_id":1,"is_licensed":true,"playback_mode":"external","watch_links":[$link,$link]}"""
        val title = Moshi.Builder().build().adapter(AnimeDetailResponse::class.java).fromJson(json)!!.toDomain()
        assertTrue(title.licensed && title.external && title.canWatch)
        assertEquals("Смотреть", detailPlaybackLabel(title))
        assertEquals("https://example.org/logo.png", title.watchLinks.single().logo)
    }

    @Test fun noFallbackToInternalStreams() {
        for (mode in listOf("restricted", "unavailable", "external")) {
            val response = AnimeDetailResponse(1, isAvailable = true, mode = mode,
                links = listOf(OfficialLinkResponse("Bad", "javascript:void(0)")))
            assertFalse(response.toDomain().canWatch)
            if (mode == "restricted") assertEquals("Где смотреть", detailPlaybackLabel(response.toDomain()))
        }
        assertTrue(AnimeDetailResponse(1, isAvailable = true, mode = "internal").toDomain().canWatch)
    }

    @Test fun forbiddenWinsOverLinks() {
        assertEquals(WatchRestriction.Forbidden, error("""{"detail":{"code":"CONTENT_FORBIDDEN","watch_links":[$link]}}"""))
        assertEquals(WatchRestriction.Forbidden, error("invalid"))
        assertNull(error("invalid", 404))
    }

    @Test fun playerReturnsOfficialLinks() {
        val result = error("""{"detail":{"code":"GEO_RESTRICTED_LICENSED","watch_links":[$link]}}""")
        assertEquals("Example", (result as WatchRestriction.Regional).links.single().provider)
    }
}
