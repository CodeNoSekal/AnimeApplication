package com.dmitry.yume.domain.models

data class WatchLink(val provider: String, val url: String, val logo: String? = null)

sealed interface WatchRestriction {
    data object Forbidden : WatchRestriction
    data class Regional(val links: List<WatchLink>) : WatchRestriction
}
