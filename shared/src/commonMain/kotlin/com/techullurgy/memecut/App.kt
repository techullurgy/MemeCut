package com.techullurgy.memecut

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.techullurgy.memecut.di.AppModule
import com.techullurgy.memecut.navigation.MemeGallery
import com.techullurgy.memecut.navigation.Nav3App
import com.techullurgy.memecut.ui.theme.MemeCreatorTheme
import org.koin.compose.KoinApplication
import org.koin.dsl.KoinConfiguration
import org.koin.dsl.includes
import org.koin.dsl.koinConfiguration
import org.koin.plugin.module.dsl.modules

@Composable
@Preview
fun App(
    config: KoinConfiguration = koinConfiguration {}
) {
    KoinApplication(
        configuration = koinConfiguration {
            modules(AppModule::class)
            includes(config)
        }
    ) {
        MemeCreatorTheme {
            Nav3App(MemeGallery)
        }
    }
}