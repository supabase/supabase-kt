plugins {
   // alias(libs.plugins.complete.kotlin)
    id(libs.plugins.kotlin.multiplatform.get().pluginId)
    id(libs.plugins.android.kotlin.multiplatform.library.get().pluginId)
}

description = "Extends supabase-kt with a Auth Client"

repositories {
    mavenCentral()
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
kotlin {
    defaultConfig()
    applyDefaultHierarchyTemplate {
        common {
            settingsGroup()
            group("desktop") {
                withJvm()
                withMacos()
                withLinux()
                withMingw()
            }
            group("nonDesktop") {
                //withAndroidTarget() android has its own implementation
                withIos()
                withTvos()
                withWatchos()
                //withMingw()
                withJs()
                withWasmJs()
            }
            group("apple") {
                group("uikit") {
                    withIos()
                    withTvos()
                }
            }
        }
    }
    allTargets()
    sourceSets {
        commonMain {
            dependencies {
                addModules(SupabaseModule.SUPABASE)
             //   implementation(libs.krypto)
             //   implementation(libs.secure.random) replaced by crypto
             //   api(libs.bundles.jwt)
                implementation(libs.okio)
                implementation(libs.crypto)
                implementation(libs.crypto.optimal)
            }
        }

        named("desktopMain") {
            dependencies {
                implementation(libs.ktor.server.core)
                implementation(libs.ktor.server.cio)
            }
        }
        named("settingsMain") {
            dependencies {
                api(libs.bundles.multiplatform.settings)
            }
        }
        commonTest {
            dependencies {
                implementation(libs.bundles.testing)
                implementation(libs.turbine)
                implementation(project(":test-common"))
            }
        }
        androidMain {
            dependencies {
                implementation(libs.androidx.startup.runtime)
                implementation(libs.android.lifecycle.process)
                api(libs.androidx.browser)
            }
        }
        webMain {
            dependencies {
                implementation(libs.kotlinx.browser)
            }
        }
    }
}

