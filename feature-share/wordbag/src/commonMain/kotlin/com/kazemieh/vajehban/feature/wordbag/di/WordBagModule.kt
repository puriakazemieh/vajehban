package com.kazemieh.vajehban.feature.wordbag.di

import com.kazemieh.vajehban.feature.wordbag.ui.WordBagViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val wordBagPresentationModule = module {
    viewModel { WordBagViewModel(get()) }
}
