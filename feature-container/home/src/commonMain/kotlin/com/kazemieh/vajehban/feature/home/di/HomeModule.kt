package com.kazemieh.vajehban.feature.home.di

import com.kazemieh.vajehban.feature.home.ui.HomeViewModel
import com.kazemieh.vajehban.feature.home.ui.ExploreViewModel
import com.kazemieh.vajehban.feature.home.ui.WidgetOptionsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val homePresentationModule = module {
    viewModel { ExploreViewModel() }
    viewModel { WidgetOptionsViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
}
