package com.dmitry.yume.presentation.screens.collections

import com.dmitry.yume.domain.models.WatchStatus

enum class CollectionTab(val status: WatchStatus?) {
    FAVORITES(null),
    WATCHING(WatchStatus.Watching),
    PLANNED(WatchStatus.Planned),
    COMPLETED(WatchStatus.Completed),
    DROPPED(WatchStatus.Dropped),
}
