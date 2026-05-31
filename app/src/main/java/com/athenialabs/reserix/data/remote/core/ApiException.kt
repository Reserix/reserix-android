package com.athenialabs.reserix.data.remote.core

class ApiException(
    val statusCode: Int,
    override val message: String,
    val code: String? = null
) : RuntimeException(message)
