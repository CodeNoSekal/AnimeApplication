package com.dmitry.yume.presentation.screens.profile

import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.domain.models.LibraryStatusItem
import com.dmitry.yume.domain.models.UserStats
import com.dmitry.yume.domain.models.ProfileLibrary
import com.dmitry.yume.domain.models.ProfileWatch
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.presentation.screens.profile.edit.EditProfileForm
import com.dmitry.yume.presentation.screens.profile.edit.EditProfileViewState
import com.dmitry.yume.presentation.screens.profile.edit.UsernameStatus

// Fake addresses: they are not real links, PreviewImages maps them to local drawables.
private const val FRIEREN = "preview://frieren"
// Unknown to PreviewImages, so it renders as a plain gray fill.
private const val NO_AVATAR = "preview://none"

// Numbers match the "5 · Профиль" screen on the design canvas.
object ProfilePreviewData {

    val library = ProfileLibrary(
        total = 148,
        watching = 9,
        planned = 54,
        completed = 79,
        dropped = 6,
        lists = listOf(
            LibraryStatusItem(watchStatus = WatchStatus.Watching, title = "Смотрю", count = 9),
            LibraryStatusItem(watchStatus = WatchStatus.Planned, title = "В планах", count = 54),
            LibraryStatusItem(watchStatus = WatchStatus.Completed, title = "Просмотрено", count = 79),
            LibraryStatusItem(watchStatus = WatchStatus.Dropped, title = "Брошено", count = 6),
        ),
    )

    val watch = ProfileWatch(
        watchedHours = 705,
        lastWatchedText = "вчера",
    )

    val user = User(
        id = 42,
        email = "dmitry@example.com",
        emailVerified = true,
        username = "dmitry",
        displayName = "Дмитрий",
        isPremium = true,
        premiumUntil = "2027-01-15",
        avatarUrl = FRIEREN,
        isAdmin = false,
    )

    // Screen 5: verified PRO user with a full library.
    val userStats = UserStats(
        watch = watch,
        library = library,
    )


    // Worst case: just registered, nothing filled in and nothing watched.
    val newUserStats = UserStats(
        watch = ProfileWatch(
            watchedHours = 0,
            lastWatchedText = "ещё не смотрели",
        ),
        library = ProfileLibrary(
            total = 0,
            watching = 0,
            planned = 0,
            completed = 0,
            dropped = 0,
            lists = library.lists.map { it.copy(count = 0) },
        ),
    )


    // Session user for the edit and settings screens, same person as `user`.
    val sessionUser = User(
        id = user.id,
        email = user.email,
        emailVerified = user.emailVerified,
        username = user.username,
        displayName = "Дмитрий",
        avatarUrl = FRIEREN,
        isAdmin = false,
        isPremium = user.isPremium,
        premiumUntil = user.premiumUntil,
    )

    // Screen 7: form filled from the session user, login is free.
    val editState = EditProfileViewState.Editing(
        form = EditProfileForm(
            user = sessionUser,
            displayName = sessionUser.displayName,
            username = sessionUser.username,
            usernameCheck = UsernameStatus.Available,
        ),
    )
}
