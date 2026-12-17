@file:Suppress("UndocumentedPublicClass", "UndocumentedPublicProperty")
package io.supabase

import io.supabase.logging.LogLevel
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Duration

/**
 * The configuration of a [SupabaseClient], built by the [SupabaseClientBuilder]
 * @property supabaseUrl The Supabase project url, without the protocol
 * @property supabaseKey The Supabase project key
 * @property loggingConfig The default logging configuration
 * @property networkConfig The network configuration
 * @property defaultSerializer The default serializer for custom data types
 * @property coroutineDispatcher The dispatcher used for launching long running jobs
 * @property accessToken The custom access token provider, if a third-party authentication system is used
 * @property plugins The installed plugins, by their key
 * @property osInformation The current operating system information, sent with requests
 */
data class SupabaseClientConfig(
    val supabaseUrl: String,
    val supabaseKey: String,
    val loggingConfig: SupabaseLoggingConfig,
    val networkConfig: SupabaseNetworkConfig,
    val defaultSerializer: SupabaseSerializer,
    val coroutineDispatcher: CoroutineDispatcher,
    val accessToken: AccessTokenProvider?,
    val plugins: Map<String, PluginProvider>,
    val osInformation: OSInformation?
)

/**
 * The default logging configuration of a [SupabaseClient]
 * @property defaultLogLevel The default log level used for plugins
 * @property defaultLoggingFactory The default factory for creating a [io.supabase.logging.SupabaseLoggingProcessor]
 */
data class SupabaseLoggingConfig(
    val defaultLogLevel: LogLevel,
    val defaultLoggingFactory: SupabaseLoggingProcessorFactory
)

/**
 * The network configuration of a [SupabaseClient]
 * @property useHTTPS Whether to use HTTPS for network requests
 * @property httpEngine The custom ktor http client engine. If null, an engine from the dependencies is used
 * @property httpConfigOverrides Custom configuration applied to the ktor http client
 * @property requestTimeout The [Duration] after which network requests time out
 */
data class SupabaseNetworkConfig(
    val useHTTPS: Boolean,
    val httpEngine: HttpClientEngine?,
    val httpConfigOverrides: List<HttpConfigOverride>,
    val requestTimeout: Duration
)
