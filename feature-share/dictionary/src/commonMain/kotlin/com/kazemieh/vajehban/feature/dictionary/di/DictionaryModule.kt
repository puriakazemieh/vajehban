package com.kazemieh.vajehban.feature.dictionary.di

import com.kazemieh.vajehban.feature.dictionary.ui.DictionaryViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dictionaryPresentationModule = module {
    viewModel { DictionaryViewModel(get(), get()) }
}
