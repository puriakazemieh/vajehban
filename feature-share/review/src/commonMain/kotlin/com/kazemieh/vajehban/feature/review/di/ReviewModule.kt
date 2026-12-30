package com.kazemieh.vajehban.feature.review.di

import com.kazemieh.vajehban.feature.review.ui.ReviewViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val reviewPresentationModule = module {
    viewModel { ReviewViewModel(get(), get(), get()) }
}
