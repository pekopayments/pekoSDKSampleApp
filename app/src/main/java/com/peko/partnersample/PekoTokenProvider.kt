package com.peko.partnersample

object PekoTokenProvider {
    /**
     * TODO: Replace the test token with a call to your server that returns the signed Peko token
     * for the logged-in user.
     *
     * Sign the token on your server, never in the app. Tokens are short-lived and single use,
     * so request a new one every time Peko is opened.
     *
     * @return the token, or null if it couldn't be fetched.
     */
    suspend fun fetchToken(): String? = BuildConfig.PEKO_TEST_TOKEN.ifEmpty { null }
}
