package com.kazemieh.vajehban.feature.leitner.di

import com.kazemieh.vajehban.feature.leitner.ui.LeitnerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val leitnerPresentationModule = module {
    viewModel { LeitnerViewModel(get(), get()) }
    viewModel { com.kazemieh.vajehban.feature.leitner.ui.ReviewOptionsViewModel(get(), get()) }
}
