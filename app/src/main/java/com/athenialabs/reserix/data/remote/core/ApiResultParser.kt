package com.athenialabs.reserix.data.remote.core

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiResultParser @Inject constructor(
    private val gson: Gson
) {
    fun body(response: Response<JsonElement>): JsonElement {
        val rawBody = response.body()

        if (!response.isSuccessful) {
            val errorMessage = response.errorBody()?.string().orEmpty()
            throw ApiException(
                statusCode = response.code(),
                message = extractMessage(errorMessage).ifBlank {
                    "Request failed with status ${response.code()}"
                },
                code = extractCode(errorMessage)
            )
        }

        if (rawBody == null || rawBody.isJsonNull) {
            return gson.toJsonTree(emptyMap<String, Any>())
        }

        if (!rawBody.isJsonObject) {
            return rawBody
        }

        val obj = rawBody.asJsonObject
        val explicitSuccess = obj.booleanOrNull("success")
            ?: obj.booleanOrNull("ok")

        if (explicitSuccess == false) {
            throw ApiException(
                statusCode = response.code(),
                message = obj.firstStringOrNull(
                    "message",
                    "error",
                    "errorMessage",
                    "detail"
                ) ?: "Request failed",
                code = obj.firstStringOrNull("code", "errorCode")
            )
        }

        for (name in BODY_FIELDS) {
            val value = obj.get(name)
            if (value != null && !value.isJsonNull) {
                return value
            }
        }

        return rawBody
    }

    fun <T> fromJson(element: JsonElement, type: Class<T>): T {
        return gson.fromJson(element, type)
    }

    private fun extractMessage(raw: String): String {
        return runCatching {
            gson.fromJson(raw, JsonObject::class.java)?.firstStringOrNull(
                "message",
                "error",
                "errorMessage",
                "detail"
            )
        }.getOrNull().orEmpty()
    }

    private fun extractCode(raw: String): String? {
        return runCatching {
            gson.fromJson(raw, JsonObject::class.java)?.firstStringOrNull("code", "errorCode")
        }.getOrNull()
    }

    private companion object {
        val BODY_FIELDS = listOf("data", "result", "payload", "body")
    }
}

fun JsonObject.stringOrNull(name: String): String? {
    val value = get(name) ?: return null
    if (!value.isJsonPrimitive) return null
    return value.asString.takeIf { it.isNotBlank() }
}

fun JsonObject.booleanOrNull(name: String): Boolean? {
    val value = get(name) ?: return null
    if (!value.isJsonPrimitive) return null
    return runCatching { value.asBoolean }.getOrNull()
}

fun JsonObject.firstStringOrNull(vararg names: String): String? {
    for (name in names) {
        val value = stringOrNull(name)
        if (!value.isNullOrBlank()) return value
    }
    return null
}
