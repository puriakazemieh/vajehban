package com.kazemieh.vajehban.feature.home.di

import com.kazemieh.vajehban.feature.home.ui.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val homePresentationModule = module {
    viewModel { HomeViewModel(get(), get(), get(), get()) }
}
