package com.kazemieh.vajehban.feature.exam.di

import com.kazemieh.vajehban.feature.exam.ui.BagExamViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val examPresentationModule = module {
    viewModel { BagExamViewModel(get(), get(), get(), get()) }
}
