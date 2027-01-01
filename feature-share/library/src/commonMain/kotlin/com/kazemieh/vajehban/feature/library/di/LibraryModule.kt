package com.kazemieh.vajehban.feature.library.di

import com.kazemieh.vajehban.feature.library.ui.LibraryViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val libraryPresentationModule = module {
    viewModel { LibraryViewModel(get(), get(), get(), get(), get(), get()) }
}
