package com.aritxonly.bdfun.core.model.settings

data class MineLayout(
    // 历史记录与稍后再看默认展开：这两块是「我的」页最常用的入口，默认关掉等于首屏只有
    // 关注与订阅。
    val history: Boolean = true,
    val favorites: Boolean = false,
    val watchLater: Boolean = true,
    val order: List<MineSection> = MineSection.entries,
    val recentLikes: Boolean = true,
    val subscriptions: Boolean = true,
    val following: Boolean = true,
) {
    fun visibleSections(showSentHistory: Boolean) = order.filter {
        when (it) {
            MineSection.Shortcuts -> true
            MineSection.History -> history
            MineSection.Favorites -> favorites
            MineSection.WatchLater -> watchLater
            MineSection.Sent -> showSentHistory
            MineSection.Likes -> recentLikes
            MineSection.Subscriptions -> subscriptions
            MineSection.Following -> following
        }
    }
}

enum class MineSection(val key: String) {
    Shortcuts("shortcuts"), History("history"), WatchLater("watch_later"),
    Favorites("favorites"), Sent("sent_history_entry"), Likes("recent_likes"),
    Subscriptions("subscriptions"), Following("following");

    companion object {
        fun restoreOrder(value: String?): List<MineSection> {
            val saved = value.orEmpty().split(',').mapNotNull { key -> entries.find { it.key == key } }
            return (saved + entries).distinct()
        }
    }
}
