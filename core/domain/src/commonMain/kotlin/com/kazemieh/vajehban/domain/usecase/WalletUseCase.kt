package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.WalletChange
import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.domain.repository.StatsRepository

class WalletUseCase(private val repository: StatsRepository) {
    companion object {
        fun offer(item: WalletItem, date: String) = when (item) {
            WalletItem.Freeze -> WalletChange(item, date, -80)
            WalletItem.Refill -> WalletChange(item, date, -50)
            WalletItem.DailyRun -> WalletChange(item, date, 10, target = 5)
            WalletItem.DailyXp -> WalletChange(item, date, 20, target = 50)
            WalletItem.DailyLessons -> WalletChange(item, date, 15, target = 2)
            WalletItem.DailyReviews -> WalletChange(item, date, 15, target = 10)
        }
    }

    suspend operator fun invoke(item: WalletItem) =
        repository.applyWalletChange(offer(item, activityDate().toString()))
}
