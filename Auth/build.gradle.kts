plugins {
   // alias(libs.plugins.complete.kotlin)
    id(libs.plugins.kotlin.multiplatform.get().pluginId)
    id(libs.plugins.android.kotlin.multiplatform.library.get().pluginId)
    id(libs.plugins.dokka.get().pluginId)
    alias(libs.plugins.kotlinx.plugin.serialization)
    id(libs.plugins.maven.publish.get().pluginId)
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
                api(libs.okio)
                implementation(libs.crypto)
                implementation(libs.crypto.optimal)
            }
        }

        named("desktopMain") {
            dependencies {
                api(libs.ktor.server.core)
                api(libs.ktor.server.cio)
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
                api(libs.androidx.startup.runtime)
                api(libs.androidx.browser)
            }
        }
        webMain {
            dependencies {
                api(libs.kotlinx.browser)
            }
        }
    }
}

