import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id(libs.plugins.android.kotlin.multiplatform.library.get().pluginId)
    id(libs.plugins.compose.plugin.get().pluginId)
    alias(libs.plugins.compose.compiler)
    id(libs.plugins.kotlin.multiplatform.get().pluginId)
    alias(libs.plugins.kotlinx.plugin.serialization)
}

group = "io.github.jan.supabase"
version = "1.0-SNAPSHOT"

@OptIn(ExperimentalKotlinGradlePluginApi::class)
kotlin {
    jvmToolchain(11)
    configuredAndroidTarget(JvmTarget.JVM_11)
    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    js {
        browser()
    }
    applyDefaultHierarchyTemplate {
        common {
            group("nonJs") {
                withJvm()
                withAndroidTarget()
            }
        }
    }
    sourceSets {
        commonMain {
            dependencies {
                api(libs.compose.runtime)
                api(libs.compose.foundation)
                api(libs.compose.material3)
                api(libs.compose.material.icons.extended)
                api(libs.supabase.released.auth)
                api(libs.koin.core)
                api(libs.koin.core.viewmodel)
                api(libs.androidx.lifecycle.viewmodel)
            }
        }
        named("nonJsMain") {
            dependencies {
                api(libs.ktor.client.cio)
            }
        }
        androidMain {
            dependencies {
                api(libs.androidx.compat)
                api(libs.androidx.core)
                api(libs.koin.android)
                api(libs.androidx.lifecycle.viewmodel.compose)
                api(libs.coil2.svg)
                api(libs.coil2.compose)
                api(libs.coil2)
            }
        }
        named("desktopMain") {
            dependencies {
                api(libs.compose.ui.tooling.preview)
            }
        }
        jsMain {
            dependencies {
                api(libs.ktor.client.js)
            }
        }
    }
}

