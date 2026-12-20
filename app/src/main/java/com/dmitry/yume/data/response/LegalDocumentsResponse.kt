package com.dmitry.yume.data.response

import com.dmitry.yume.domain.repository.DocumentVersions
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LegalDocumentsResponse(
    val published: Boolean,
    val documents: List<LegalDocument> = emptyList(),
) {
    fun versions(): DocumentVersions? {
        if (!published) return null
        fun document(kind: String) = documents.singleOrNull { it.kind == kind }
            ?.takeIf { it.version.isNotBlank() && it.url.startsWith("https://yumeanime.space/") }
        val terms = document("terms") ?: return null
        val privacy = document("privacy") ?: return null
        val consent = document("consent") ?: return null
        return DocumentVersions(
            terms.version, privacy.version, consent.version,
            terms.url, privacy.url, consent.url,
        )
    }
}

@JsonClass(generateAdapter = true)
data class LegalDocument(
    val kind: String,
    val version: String,
    val url: String = "https://yumeanime.space/legal/$version/",
)
