package com.kazemieh.vajehban.feature.addword.di

import com.kazemieh.vajehban.feature.addword.ui.AddWordViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val addWordPresentationModule = module {
    viewModel { AddWordViewModel(get()) }
}
