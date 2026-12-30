package com.kazemieh.vajehban.feature.settings.di

import com.kazemieh.vajehban.feature.settings.ui.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val settingsPresentationModule = module {
    viewModel { SettingsViewModel(get(), get(), get(), get(), get()) }
}
