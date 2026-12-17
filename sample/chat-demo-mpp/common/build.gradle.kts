import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id(libs.plugins.kotlin.multiplatform.get().pluginId)
    id(libs.plugins.compose.plugin.get().pluginId)
    alias(libs.plugins.compose.compiler)
    id(libs.plugins.android.kotlin.multiplatform.library.get().pluginId)
    alias(libs.plugins.kotlinx.plugin.serialization)
}

group = "io.github.jan.supabase"
version = "1.0-SNAPSHOT"

kotlin {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("jvmAndAndroid") {
                withJvm()
                withAndroidTarget()
            }
        }
    }
    configuredAndroidTarget(JvmTarget.JVM_11)
    jvmToolchain(11)
    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    js {
        browser()
    }
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach {
        it.binaries.framework {
            baseName = "common"
            isStatic = true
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
                api(libs.supabase.released.postgrest)
                api(libs.supabase.released.realtime)
                api(libs.compose.auth)
                api(libs.compose.auth.ui)
                api(libs.koin.core)
                api(libs.koin.core.viewmodel)
                api(libs.androidx.lifecycle.viewmodel)
            }
        }
        named("jvmAndAndroidMain") {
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
        iosMain {
            dependencies {
                api(libs.ktor.client.ios)
            }
        }
    }
}
