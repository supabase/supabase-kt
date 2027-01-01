package io.github.jan.supabase.common.di

import io.github.jan.supabase.common.AppViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { AppViewModel(get()) }
}
