package io.github.jan.supabase.common.di

import io.github.jan.supabase.common.ChatViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { ChatViewModel(get(), get(), get()) }
}
