# Supabase-kt

The main Supabase-kt library. It provides a plugin system to extend the client with additional features and provides basic functionality to interact with the Supabase API.

Supported targets:

| Target | **JVM** | **Android** | **JS** | **Wasm** | **Apple** | **Windows** | **Linux** |
|--------|---------|-------------|--------|----------|-----------|-------------|-----------|
| Status | ✅       | ✅           | ✅      | ✅        | ✅         | ✅           | ✅         |

<details>

<summary>In-depth Kotlin targets</summary>

**JS**: Browser, NodeJS

**Wasm**: wasm-js

**Apple:**

- iOS: iosArm64, iosSimulatorArm64, iosX64

- tvOS: tvosArm64, tvosX64, tvosSimulatorArm64

- watchOS: watchosArm64, watchosX64, watchosSimulatorArm64

- MacOS: macosX64, macosArm64

**Windows**: mingwX64

**Linux**: linuxX64

</details>

# Installation

*You don't necessarily need to install this library directly. It is a dependency of the other Supabase-kt libraries.*

Newest version: [![](https://img.shields.io/github/release/supabase/supabase-kt?label=)](https://github.com/supabase/supabase-kt/releases)

```kotlin
dependencies {
    implementation("io.github.jan-tennert.supabase:supabase-kt:VERSION")
}
```

# Usage

```kotlin
//Create a Supabase client
val supabase = createSupabaseClient(
    supabaseUrl = "https://id.supabase.co",
    supabaseKey = "apikey"
) {
    //Change default settings
    defaultSerializer = MyCustomSerializer()
    defaultLogLevel = LogLevel.DEBUG
    
    //Install a plugin
    install(Auth) //from auth-kt

}

//Access a plugin via the client
val auth = supabase.auth
```

# Logging

The client and its plugins log at `LogLevel.WARNING` and above by default, to the platform's log (Logcat on Android, the unified logging system on Apple platforms, the console on JS and Wasm, standard output on the JVM).

```kotlin
val supabase = createSupabaseClient(supabaseUrl, supabaseKey) {
    //Log more for every plugin
    defaultLogLevel = LogLevel.DEBUG

    //Or for one plugin only
    install(Auth) {
        logLevel = LogLevel.VERBOSE
    }

    //Send the logs somewhere else, for example Timber or SLF4J
    logWriter = LogWriter { level, tag, message, throwable ->
        //write the message
    }
}
```

To turn logging off, use `LogWriter.None`:

```kotlin
val supabase = createSupabaseClient(supabaseUrl, supabaseKey) {
    logWriter = LogWriter.None
}
```
