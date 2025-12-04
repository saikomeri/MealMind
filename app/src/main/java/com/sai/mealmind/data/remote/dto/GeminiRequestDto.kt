package com.sai.mealmind.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GeminiRequestDto(
    @SerializedName("contents") val contents: List<GeminiContent>,
    @SerializedName("generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    @SerializedName("parts") val parts: List<GeminiPart>
)

data class GeminiPart(
    @SerializedName("text") val text: String
)

data class GeminiGenerationConfig(
    @SerializedName("temperature") val temperature: Float = 0.7f,
    @SerializedName("maxOutputTokens") val maxOutputTokens: Int = 8192,
    @SerializedName("topP") val topP: Float = 0.95f
) {
    companion object {
        val DEFAULT = GeminiGenerationConfig()
    }
}

fun buildGeminiRequest(prompt: String): GeminiRequestDto {
    return GeminiRequestDto(
        contents = listOf(
            GeminiContent(
                parts = listOf(GeminiPart(text = prompt))
            )
        ),
        generationConfig = GeminiGenerationConfig.DEFAULT
    )
}
