package com.kazemieh.vajehban.feature.stats.di

import com.kazemieh.vajehban.feature.stats.ui.StatsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val statsPresentationModule = module {
    viewModel { StatsViewModel(get(), get(), get()) }
}
