package io.supabase.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.admin.AdminApi
import io.github.jan.supabase.auth.api.ResolveAccessToken
import io.github.jan.supabase.auth.event.AuthEvent
import io.github.jan.supabase.auth.exception.AuthInvalidJwtException
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.exception.TokenExpiredException
import io.github.jan.supabase.auth.jwt.ClaimsRequestBuilder
import io.github.jan.supabase.auth.jwt.ClaimsResponse
import io.github.jan.supabase.auth.mfa.MfaApi
import io.github.jan.supabase.auth.oauth.OAuthApi
import io.github.jan.supabase.auth.passkey.AuthPasskeyApi
import io.github.jan.supabase.auth.providers.Email
import io.github.jan.supabase.auth.providers.LoginIdentifier
import io.github.jan.supabase.auth.providers.Phone
import io.github.jan.supabase.auth.status.SessionFlag
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.auth.user.UserUpdateConfig
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.network.SupabaseApi
import io.github.jan.supabase.plugins.CustomSerializationPlugin
import io.github.jan.supabase.plugins.MainPlugin
import io.github.jan.supabase.plugins.SupabasePluginProvider
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Plugin to interact with the Supabase Auth API
 *
 * To use it you need to install it to the [SupabaseClient]:
 * ```kotlin
 * val supabase = createSupabaseClient(supabaseUrl, supabaseKey) {
 *    install(Auth)
 * }
 * ```
 *
 * then you can use it like this:
 * ```kotlin
 * val result = supabase.auth.signUpWith(Email) {
 *   email = "example@email.com"
 *   password = "password"
 * }
 * ```
 */
interface Auth : MainPlugin<AuthConfig>, CustomSerializationPlugin {

    /**
     * Returns the current session status
     */
    val sessionStatus: StateFlow<SessionStatus>

    /**
     * Events emitted by the auth plugin
     */
    @SupabaseExperimental
    val events: SharedFlow<AuthEvent>

    /**
     * Whether the [sessionStatus] session is getting refreshed automatically
     */
    val isAutoRefreshRunning: Boolean

    /**
     * Returns the session manager instance
     */
    val sessionManager: SessionManager

    /**
     * Access to the auth admin api where you can manage users. Service role access token is required. Import it via [importAuthToken]. Never share it publicly
     */
    val admin: AdminApi

    /**
     * Access to the [MfaApi] where you can manage multi-factor authentication for the current user.
     */
    val mfa: MfaApi

    /**
     * Access to the [AuthPasskeyApi] where you can manage the user's passkeys
     */
    @SupabaseExperimental
    val passkeys: AuthPasskeyApi

    /**
     * Namespace for the OAuth 2.1 authorization server methods.
     * Only relevant when the OAuth 2.1 server is enabled in Supabase Auth.
     * Used to implement the authorization code flow on the consent page.
     */
    val oauth: OAuthApi

    /**
     * The cache for the code verifier. This is used for PKCE authentication. Can be customized via [AuthConfig.codeVerifierCache]
     */
    val codeVerifierCache: CodeVerifierCache

    /**
     * The coroutine scope used for background auth requests (e.g. session refreshes)
     */
    @SupabaseInternal
    val authScope: CoroutineScope

    @SupabaseInternal
    val userApi: SupabaseApi

    /**
     * Creates a new user.
     *
     * Example:
     * ```kotlin
     * supabase.auth.signUp(Email("example@example.com"), "password") {
     *     // Optional config
     *     captchaToken = "..."
     * }
     * ```
     *
     * Be aware that if a user account exists in the system you may get back an
     * error message that attempts to hide this information from the user.
     * This method has support for PKCE via email signups. The PKCE flow cannot be used when autoconfirm is enabled.
     *
     * - By default, the user needs to verify their email address before logging in. To turn this off, disable **Confirm email** in [your project](/dashboard/project/_/auth/providers).
     * - **Confirm email** determines if users need to confirm their email address after signing up.
     *    - If **Confirm email** is enabled, a `user` is returned but `session` is null.
     *    - If **Confirm email** is disabled, both a `user` and a `session` are returned.
     * - When the user confirms their email address, they are redirected to the [`SITE_URL`](/docs/guides/auth/redirect-urls#use-wildcards-in-redirect-urls) by default. You can modify your `SITE_URL` or add additional redirect URLs in [your project](/dashboard/project/_/auth/url-configuration).
     * Note that, if using the Native Auth module, the redirect url automatically gets set. See [defaultRedirectUrl] for more information.
     * - If signUp() is called for an existing confirmed user:
     *    - When both **Confirm email** and **Confirm phone** (even when phone provider is disabled) are enabled in [your project](/dashboard/project/_/auth/providers), an obfuscated/fake user object is returned.
     *    - When either **Confirm email** or **Confirm phone** (even when phone provider is disabled) is disabled, the error message, `User already registered` is returned.
     * - To fetch the currently logged-in user, refer to [`getUser()`](/docs/reference/javascript/auth-getuser).
     *
     * @param identifier The email for the new user
     * @param password The password for the new user
     * @return A logged-in session if the server has "autoconfirm" ON, or only the user, if "autoconfirm" is OFF.
     */
    suspend fun signUp(
        identifier: Email,
        password: String,
        config: EmailSignUpConfig.() -> Unit = {}
    ): AuthResponse

    /**
     * Creates a new user.
     *
     * Example:
     * ```kotlin
     * supabase.auth.signUp(Phone("+1234567890"), "password") {
     *     // Optional config
     *     captchaToken = "..."
     * }
     * ```
     *
     * Be aware that if a user account exists in the system you may get back an
     * error message that attempts to hide this information from the user.
     * This method has support for PKCE via email signups. The PKCE flow cannot be used when autoconfirm is enabled.
     *
     * - By default, the user needs to verify their email address before logging in. To turn this off, disable **Confirm email** in [your project](/dashboard/project/_/auth/providers).
     * - **Confirm email** determines if users need to confirm their email address after signing up.
     *    - If **Confirm email** is enabled, a `user` is returned but `session` is null.
     *    - If **Confirm email** is disabled, both a `user` and a `session` are returned.
     * - When the user confirms their email address, they are redirected to the [`SITE_URL`](/docs/guides/auth/redirect-urls#use-wildcards-in-redirect-urls) by default. You can modify your `SITE_URL` or add additional redirect URLs in [your project](/dashboard/project/_/auth/url-configuration).
     * Note that, if using the Native Auth module, the redirect url automatically gets set. See [defaultRedirectUrl] for more information.
     * - If signUp() is called for an existing confirmed user:
     *    - When both **Confirm email** and **Confirm phone** (even when phone provider is disabled) are enabled in [your project](/dashboard/project/_/auth/providers), an obfuscated/fake user object is returned.
     *    - When either **Confirm email** or **Confirm phone** (even when phone provider is disabled) is disabled, the error message, `User already registered` is returned.
     * - To fetch the currently logged-in user, refer to [`getUser()`](/docs/reference/javascript/auth-getuser).
     *
     * @param identifier The phone number for the new user
     * @param password The password for the new user
     * @return A logged-in session if the server has "autoconfirm" ON, or only the user, if "autoconfirm" is OFF.
     */
    suspend fun signUp(
        identifier: Phone,
        password: String,
        config: PhoneSignUpConfig.() -> Unit = {}
    ): AuthResponse

    /**
     * Log in an existing user with an email and password or phone and password.
     *
     * Example:
     * ```kotlin
     * supabase.auth.signInWithPassword(Email("user@example.com"), "password") {
     *     // Optional config
     *     captchaToken = "..."
     * }
     * ```
     *
     * Be aware that you may get back an error message that will not distinguish
     * between the cases where the account does not exist or that the
     * email/phone and password combination is wrong or that the account can only
     * be accessed via social login.
     *
     * @param identifier Either an [Email] address or a [Phone] number
     * @param password The password for the user
     * @param config Extra configuration
     */
    suspend fun signInWithPassword(
        identifier: LoginIdentifier,
        password: String,
        config: SignInPasswordConfig.() -> Unit = {}
    ): UserSession

    /**
     * Allows signing in with an OIDC ID token. The authentication provider used
     * should be enabled and configured.
     *
     * Example:
     * ```kotlin
     * supabase.auth.signInWithIdToken(OAuthProviders.GOOGLE, "id_token") {
     *     // Optional config
     *     captchaToken = "..."
     *     nonce = ".."
     * }
     * ```
     *
     * @param provider The OIDC provider
     * @param token The ID token to use
     * @param config Extra configuration
     */
    suspend fun signInWithIdToken(
        provider: IDTokenProvider,
        token: String,
        config: IdTokenConfig.() -> Unit = {}
    ): UserSession {
        val config = DefaultIdTokenConfig(provider, token).apply(config)
        return signInWithIdToken(config)
    }

    /**
     * Allows signing in with an OIDC ID token. The authentication provider used
     * should be enabled and configured.
     * @param config The configuration for the ID token
     */
    suspend fun signInWithIdToken(
        config: IdTokenConfig
    ): UserSession

    /**
     * Log in a user using magiclink or a one-time password (OTP).
     *
     * Example:
     * ```kotlin
     * supabase.auth.signInWithOtp(Phone("+1234567890")) {
     *     // Optional config
     *     data(myCustomData)
     *     shouldCreateUser = true
     * }
     * ```
     *
     * If the `{{ .ConfirmationURL }}` variable is specified in the email template, a magiclink will be sent.
     * If the `{{ .Token }}` variable is specified in the email template, an OTP will be sent.
     * If you're using phone sign-ins, only an OTP will be sent. You won't be able to send a magiclink for phone sign-ins.
     *
     * Be aware that you may get back an error message that will not distinguish
     * between the cases where the account does not exist or, that the account
     * can only be accessed via social login.
     *
     * Do note that you will need to configure a Whatsapp sender on Twilio
     * if you are using phone sign in with the [Phone.Channel.WHATSAPP] channel. The whatsapp
     * channel is not supported on other providers
     * at this time.
     * This method supports PKCE when an email is passed.
     * @param email The email to send the magiclink or OTP to.
     * @param config The configuration for the sign-in with OTP.
     */
    suspend fun signInWithOtp(
        email: Email,
        config: EmailSignInOtpConfig.() -> Unit
    )

    /**
     * Log in a user using magiclink or a one-time password (OTP).
     *
     * Example:
     * ```kotlin
     * supabase.auth.signInWithOtp(Phone("+1234567890")) {
     *     // Optional config
     *     data(myCustomData)
     *     shouldCreateUser = true
     * }
     * ```
     *
     * If the `{{ .ConfirmationURL }}` variable is specified in the email template, a magiclink will be sent.
     * If the `{{ .Token }}` variable is specified in the email template, an OTP will be sent.
     * If you're using phone sign-ins, only an OTP will be sent. You won't be able to send a magiclink for phone sign-ins.
     *
     * Be aware that you may get back an error message that will not distinguish
     * between the cases where the account does not exist or, that the account
     * can only be accessed via social login.
     *
     * Do note that you will need to configure a Whatsapp sender on Twilio
     * if you are using phone sign in with the [Phone.Channel.WHATSAPP] channel. The whatsapp
     * channel is not supported on other providers
     * at this time.
     * This method supports PKCE when an email is passed.
     * @param phone The phone number to send the magiclink or OTP to.
     */
    suspend fun signInWithOtp(
        phone: Phone,
        config: PhoneSignInOtpConfig.() -> Unit
    )

    /**
     * Signs in the user without any credentials. This will create a new user session with a new access token.
     *
     * If you want to upgrade this anonymous user to a real user, use [linkIdentity] to link an OAuth identity or [updateUser] to add an email or phone.
     *
     * @param config Extra configuration
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun signInAnonymously(config: AnonymousSignInConfig.() -> Unit = {}): UserSession

    /**
     * Links an identity to the current user using an ID token.
     *
     * Example:
     * ```kotlin
     * supabase.auth.linkIdentityWithIdToken(provider = Google, idToken = "idToken") {
     *     // Optional nonce
     *     nonce = "nonce"
     * }
     * ```
     *
     * @param provider One of the [IDTokenProvider] providers.
     * @param idToken The ID token to use
     * @param config Extra configuration
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun linkIdentityWithIdToken(
        provider: IDTokenProvider,
        idToken: String,
        config: (IdTokenConfig).() -> Unit = {}
    ): UserSession

    /**
     * Unlinks an OAuth Identity from an existing user.
     * @param identityId The id of the OAuth identity
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun unlinkIdentity(
        identityId: String,
    )

    /**
     * Retrieves the sso url for the given [config]
     * @param identifier The SSO identifier to use
     * @param config The configuration to use
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun getSSOUrl(identifier: SSOIdentifier, config: SSOConfig.() -> Unit): String

    /**
     * Modifies the current user
     * @param updateCurrentUser Whether to update the current user in the [SupabaseClient]
     * @param config The configuration to use
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun updateUser(
        updateCurrentUser: Boolean = true,
        redirectUrl: String? = defaultRedirectUrl(),
        config: UserUpdateConfig.() -> Unit
    ): UserInfo

    /**
     * Resends an existing signup confirmation email, email change email
     * @param type The email otp type
     * @param email The email to resend the otp to
     * @param config The configuration to use
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun resend(type: OtpType.Email, email: Email, config: ResendConfig.Email.() -> Unit = {})

    /**
     * Resends an existing SMS OTP or phone change OTP.
     * @param type The phone otp type
     * @param phone The phone to resend the otp to
     * @param config The configuration to use
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun resend(type: OtpType.Phone, phone: Phone, config: ResendConfig.Phone.() -> Unit = {})

    /**
     * Sends a password reset email to the user with the specified [email]
     * @param email The email to send the password reset email to
     * @param config The builder to configure the reset password request
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun resetPasswordForEmail(email: String, config: ResetPasswordConfig.() -> Unit = {})

    /**
     * Sends a nonce to the user's email (preferred) or phone
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun reauthenticate()

    /**
     * Verifies a email otp
     * @param type The type of the verification
     * @param email The email to verify
     * @param token The token used to verify
     * @param config The builder to configure the verification request
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @return [OtpVerifyResult.Authenticated] if the OTP was verified and a session was returned.
     *
     * [OtpVerifyResult.VerifiedNoSession] if the session was verified but no session was returned (for example when changing the E-Mail with the "Secure email change enabled" option enabled)
     * @see OtpVerifyResult.VerifiedNoSession
     * @see OtpVerifyResult.Authenticated
     */
    suspend fun verifyOtp(type: OtpType.Email, email: Email, token: String, config: VerifyOtpConfig.() -> Unit = {}): OtpVerifyResult

    /**
     * Verifies an email otp token hash received via email
     * @param type The type of the verification
     * @param tokenHash The token hash used to verify
     * @param config The builder to configure the verification request
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @return [OtpVerifyResult.Authenticated] if the OTP was verified and a session was returned.
     *
     * [OtpVerifyResult.VerifiedNoSession] if the session was verified but no session was returned (for example when changing the E-Mail with the "Secure email change enabled" option enabled)
     * @see OtpVerifyResult.VerifiedNoSession
     * @see OtpVerifyResult.Authenticated
     */
    suspend fun verifyOtp(type: OtpType.Email, tokenHash: TokenHash, config: VerifyOtpConfig.() -> Unit = {}): OtpVerifyResult

    /**
     * Verifies a phone/sms otp
     * @param type The type of the verification
     * @param token The otp to verify
     * @param phone The phone number the token was sent to
     * @param config The builder to configure the verification request
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun verifyOtp(type: OtpType.Phone, phone: Phone, token: String, config: VerifyOtpConfig.() -> Unit = {})

    /**
     * Retrieves the user attached to the specified [jwt]. If [jwt] is null, the access token from the [currentSessionOrNull] will be used.
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun getUser(jwt: String? = null): UserInfo

    /**
     * Signs out the current user, which means [sessionStatus] will be [SessionStatus.NotAuthenticated] and the access token will be revoked
     * @param scope The scope of the sign-out.
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     * @see SignOutScope
     */
    suspend fun signOut(scope: SignOutScope = SignOutScope.LOCAL)

    /**
     * Imports a user session and starts auto-refreshing if [autoRefresh] is true
     */
    suspend fun importSession(session: UserSession, autoRefresh: Boolean = config.alwaysAutoRefresh, flag: SessionFlag = SessionFlag.SIGN_IN)

    /**
     * Imports the jwt token and retrieves the user profile.
     * Be aware auto-refreshing is not available when importing **only** a jwt token.
     * @param accessToken The jwt token to import
     * @param retrieveUser Whether to retrieve the user profile or not
     */
    suspend fun importAuthToken(accessToken: String, refreshToken: String = "", retrieveUser: Boolean = false, autoRefresh: Boolean = if(refreshToken.isNotBlank()) config.alwaysAutoRefresh else false) = importSession(UserSession(accessToken, refreshToken, "", "", 0L, "", if(retrieveUser) tryToGetUser(accessToken) else null), autoRefresh)

    /**
     * Retrieves the latest session from storage and starts auto-refreshing if [autoRefresh] is true or [AuthConfig.alwaysAutoRefresh] as the default parameter
     * @return true, if a session was found, false otherwise
     */
    suspend fun loadFromStorage(autoRefresh: Boolean = config.alwaysAutoRefresh): Boolean

    /**
     * Refreshes a session using the refresh token
     * @param refreshToken The refresh token to use
     * @return A new session
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun refreshSession(refreshToken: String): UserSession

    /**
     * Refreshes the current session
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun refreshCurrentSession()

    /**
     * Deletes the current session from storage and sets [sessionStatus] to [SessionStatus.NotAuthenticated]
     */
    suspend fun clearSession()

    /**
     * Sets the session status to the specified [status]
     */
    @SupabaseInternal
    fun setSessionStatus(status: SessionStatus)

    /**
     * Emits an event to the [events] flow
     */
    @SupabaseInternal
    fun emitEvent(event: AuthEvent)

    /**
     * Exchanges a code for a session. Used when using the [FlowType.PKCE] flow
     * @param code The code to exchange
     * @param builder The builder to configure the request
     * @see ExchangeCodeConfig.flowId
     * @throws RestException or one of its subclasses if receiving an error response. If the error response contains a error code, an [AuthRestException] will be thrown which can be used to easier identify the problem.
     * @throws HttpRequestTimeoutException if the request timed out
     * @throws HttpRequestException on network related issues
     */
    suspend fun exchangeCodeForSession(code: String, builder: ExchangeCodeConfig.() -> Unit = {}): UserSession

    /**
     * Starts auto refreshing the current session
     */
    suspend fun startAutoRefreshForCurrentSession()

    /**
     * Extracts the JWT claims present in the access token by first verifying the
     * JWT against the server's JSON Web Key Set endpoint
     * `/.well-known/jwks.json` which is often cached, resulting in significantly
     * faster responses. Prefer this method over [getUser] which always
     * sends a request to the Auth server for each JWT.
     *
     * If the project is not using an asymmetric JWT signing key (like ECC or
     * RSA) it always sends a request to the Auth server (similar to [getUser]) to verify the JWT.
     *
     * @param jwt An optional specific JWT you wish to verify, not the one you
     *            can obtain from [currentSessionOrNull].
     * @param options Various additional options that allow you to customize the
     *                behavior of this method.
     * @throws TokenExpiredException when trying to get the claims of an expired [jwt] and [ClaimsRequestBuilder.allowExpired] is set to false
     * @throws AuthInvalidJwtException if the [jwt] is invalid
     * @throws AuthRestException on any REST-related error responses during the fetching of the JWKs or retrieving of the current user data
     */
    suspend fun getClaims(
        jwt: String? = null,
        options: ClaimsRequestBuilder.() -> Unit = {}
    ): ClaimsResponse

    /**
     * Returns the url to use for oAuth
     * @param provider The provider to use
     * @param redirectUrl The redirect url to use
     * @param url The url suffix.
     *
     * For normal OAuth it would be "authorize".
     *
     * For linking identities it would be "user/identities/authorize"
     */
    fun getOAuthUrl(provider: OAuthProvider, url: String = "authorize", additionalConfig: OAuthConfig.() -> Unit = {}): String =
        getOAuthUrl(provider, url, DefaultOAuthConfig().apply(additionalConfig))

    fun getOAuthUrl(provider: OAuthProvider, url: String = "authorize", additionalConfig: OAuthConfig): String

    suspend fun getIdentityLinkingUrl(provider: OAuthProvider, additionalConfig: OAuthConfig): String

    suspend fun getIdentityLinkingUrl(provider: OAuthProvider, additionalConfig: OAuthConfig.() -> Unit): String =
        getIdentityLinkingUrl(provider, DefaultOAuthConfig().apply(additionalConfig))

    /**
     * Stops auto-refreshing the current session
     */
    fun stopAutoRefreshForCurrentSession()

    /**
     * Returns debug information about the state of the auto-refresher.
     * If the value is null, the auto-refresh never started.
     */
    @SupabaseInternal
    fun autoRefreshInformation(): SessionRefreshInformation?

    /**
     * Returns the current access token, or null if no session is available
     */
    fun currentAccessTokenOrNull() = currentSessionOrNull()?.accessToken

    /**
     * Returns the current session or null
     */
    fun currentSessionOrNull() = when(val status = sessionStatus.value) {
        is SessionStatus.Authenticated -> status.session
        else -> null
    }

    /**
     * Returns the current user or null
     */
    fun currentUserOrNull() = currentSessionOrNull()?.user

    /**
     * Returns the connected identities to the current user or null
     */
    fun currentIdentitiesOrNull() = currentUserOrNull()?.identities

    @SupabaseInternal
    fun defaultRedirectUrl(): String?

    /**
     * Blocks the current coroutine until the plugin is initialized.
     *
     * This will make sure that the [SessionStatus] is set to [SessionStatus.Authenticated], [SessionStatus.NotAuthenticated] or [SessionStatus.RefreshError].
     */
    suspend fun awaitInitialization()

    companion object : SupabasePluginProvider<AuthConfig, Auth> {

        override val key = "auth"

        /**
         * The tag for the Auth logger.
         */
        const val LOGGING_TAG = "Supabase-Auth"

        /**
         * The auth api version to use
         */
        const val API_VERSION = 1

        @SupabaseInternal
        fun defaultResolveAccessToken(supabaseClient: SupabaseClient): ResolveAccessToken = { token, fallback -> supabaseClient.resolveAccessToken(token, fallback) }

        override fun createConfig(init: AuthConfig.() -> Unit) = AuthConfig().apply(init)

        override fun create(supabaseClient: SupabaseClient, config: AuthConfig): Auth = AuthImpl(supabaseClient, config)

    }

}

/**
 * The Auth plugin handles everything related to Supabase's authentication system
 */
val SupabaseClient.auth: Auth
    get() = pluginManager.getPlugin(Auth)