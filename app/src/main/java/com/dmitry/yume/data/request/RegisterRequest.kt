package com.dmitry.yume.data.request

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val email: String,
    val password: String,
    @param:Json(name = "display_name")
    val displayName: String,
    @param:Json(name = "terms_version") val termsVersion: String,
    @param:Json(name = "privacy_version") val privacyVersion: String,
    @param:Json(name = "consent_version") val consentVersion: String,
    @param:Json(name = "age_confirmed") val ageConfirmed: Boolean,
)