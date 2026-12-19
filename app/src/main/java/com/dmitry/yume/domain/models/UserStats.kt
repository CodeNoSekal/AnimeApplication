package com.dmitry.yume.domain.models

data class UserStats(
    val watch: ProfileWatch,
    val library: ProfileLibrary,
)

data class ProfileWatch(
    val watchedHours: Int,
    val lastWatchedText: String,
)

data class ProfileLibrary(
    val total: Int,
    val watching: Int,
    val planned: Int,
    val completed: Int,
    val dropped: Int,
    val lists: List<LibraryStatusItem>,
)

data class LibraryStatusItem(
    val watchStatus: WatchStatus?,
    val title: String,
    val count: Int,
)
