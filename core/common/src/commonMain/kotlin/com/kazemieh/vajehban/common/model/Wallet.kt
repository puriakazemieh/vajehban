package com.kazemieh.vajehban.common.model

enum class WalletItem { Freeze, Refill, DailyXp, DailyReviews, DailyRun, DailyLessons }

data class WalletChange(
    val item: WalletItem,
    val date: String,
    val coins: Int,
    val target: Int = 0,
)

enum class WalletResult { Applied, AlreadyClaimed, Incomplete, Full, Insufficient, Unavailable }
