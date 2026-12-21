package com.dmitry.yume.data.response

import com.dmitry.yume.domain.models.WatchLink
import com.dmitry.yume.domain.models.WatchRestriction
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import retrofit2.HttpException

@JsonClass(generateAdapter = true)
data class OfficialLinkResponse(
    val provider: String?,
    val url: String?,
    @param:Json(name = "logo_url") val logo: String? = null
)

private fun String?.safeUrl() = this?.toHttpUrlOrNull()?.takeIf {
    it.isHttps && it.username.isEmpty() && it.password.isEmpty()
}

internal fun List<OfficialLinkResponse>.watchLinks() = mapNotNull {
    val url = it.url.safeUrl() ?: return@mapNotNull null
    WatchLink(it.provider?.trim().orEmpty().ifBlank { url.host }, url.toString(), it.logo.safeUrl()?.toString())
}.distinctBy { it.url }

@JsonClass(generateAdapter = true)
internal data class RestrictionResponse(val detail: RestrictionDetail?)

@JsonClass(generateAdapter = true)
internal data class RestrictionDetail(
    val code: String?,
    @param:Json(name = "watch_links") val links: List<OfficialLinkResponse>? = null
)

private val adapter by lazy { Moshi.Builder().build().adapter(RestrictionResponse::class.java) }

internal fun Throwable.watchRestriction(): WatchRestriction? {
    if (this !is HttpException || code() != 451) return null
    val detail = runCatching {
        response()?.errorBody()?.use { adapter.fromJson(it.source())?.detail }
    }.getOrNull()
    return when (detail?.code) {
        "GEO_RESTRICTED_LICENSED" -> WatchRestriction.Regional(detail.links.orEmpty().watchLinks())
        else -> WatchRestriction.Forbidden
    }
}
