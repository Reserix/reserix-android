package com.athenialabs.reserix.core.config

enum class ApiMode {
    REAL
}

data class AppEnvironment(
    val apiMode: ApiMode = ApiMode.REAL,
    val baseUrl: String = DEFAULT_BASE_URL,
    val enableNetworkLogging: Boolean = true
) {
    companion object {
        const val DEFAULT_BASE_URL = "https://reserix-api.athenialabs.com/"
        const val API_PREFIX = "/api/v1"
    }
}
