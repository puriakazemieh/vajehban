package com.kazemieh.vajehban.feature.lessons.di

import com.kazemieh.vajehban.feature.lessons.ui.LessonsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val lessonsPresentationModule = module {
    viewModel { LessonsViewModel(get(), get(), get(), get()) }
}
