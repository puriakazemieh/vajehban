package com.kazemieh.vajehban.feature.home.di

import com.kazemieh.vajehban.feature.home.ui.HomeViewModel
import com.kazemieh.vajehban.feature.home.ui.ExploreViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val homePresentationModule = module {
    viewModel { ExploreViewModel() }
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
}
