package com.sai.mealmind.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GeminiResponseDto(
    @SerializedName("candidates") val candidates: List<GeminiCandidate>? = null,
    @SerializedName("error") val error: GeminiError? = null
)

data class GeminiCandidate(
    @SerializedName("content") val content: GeminiContent? = null,
    @SerializedName("finishReason") val finishReason: String? = null
)

data class GeminiError(
    @SerializedName("code") val code: Int? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("status") val status: String? = null
)

fun GeminiResponseDto.extractText(): String? {
    return candidates?.firstOrNull()
        ?.content?.parts?.firstOrNull()
        ?.text?.trim()
}

fun GeminiResponseDto.extractJson(): String? {
    val text = extractText() ?: return null
    val jsonStart = text.indexOfFirst { it == '{' || it == '[' }
    val jsonEnd = text.indexOfLast { it == '}' || it == ']' }
    return if (jsonStart >= 0 && jsonEnd > jsonStart) {
        text.substring(jsonStart, jsonEnd + 1)
    } else {
        null
    }
}
