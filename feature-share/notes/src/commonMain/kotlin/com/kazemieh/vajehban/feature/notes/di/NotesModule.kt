package com.kazemieh.vajehban.feature.notes.di

import com.kazemieh.vajehban.feature.notes.ui.NotesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val notesPresentationModule = module {
    viewModel { NotesViewModel(get(), get()) }
}
