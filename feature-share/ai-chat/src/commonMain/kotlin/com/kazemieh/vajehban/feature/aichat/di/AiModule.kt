package com.kazemieh.vajehban.feature.aichat.di

import com.kazemieh.vajehban.feature.aichat.ui.AiStudioViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val aiPresentationModule = module {
    viewModel { AiStudioViewModel(get(), get(), get(), get(), get()) }
}
