package com.kazemieh.vajehban.feature.practice.di

import com.kazemieh.vajehban.feature.practice.ui.PracticeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val practicePresentationModule = module {
    viewModel { PracticeViewModel(get(), get(), get(), get()) }
}
