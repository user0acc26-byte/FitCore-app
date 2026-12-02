package com.fitcore.companion.data.remote

import com.fitcore.companion.data.model.FitnessPlanRequest
import com.fitcore.companion.data.model.FitnessPlanResponse
import com.fitcore.companion.data.model.FitnessPlanSplitDay
import com.fitcore.companion.data.model.HealthChatRequest
import com.fitcore.companion.data.model.HealthChatResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class FitCoreApiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateFitnessPlan(
        idToken: String,
        requestPayload: FitnessPlanRequest
    ): Result<FitnessPlanResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyString = json.encodeToString(requestPayload)
            val request = Request.Builder()
                .url(FitCoreConfig.FITNESS_PLAN_ENDPOINT)
                .addHeader("Authorization", "Bearer $idToken")
                .addHeader("Content-Type", "application/json")
                .post(bodyString.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("FitCore AI error (${response.code}): ${extractError(raw)}")
                }
                parseFitnessPlan(raw)
            }
        }
    }

    suspend fun sendHealthChat(
        idToken: String,
        requestPayload: HealthChatRequest
    ): Result<HealthChatResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyString = json.encodeToString(requestPayload)
            val request = Request.Builder()
                .url(FitCoreConfig.HEALTH_CHAT_ENDPOINT)
                .addHeader("Authorization", "Bearer $idToken")
                .addHeader("Content-Type", "application/json")
                .post(bodyString.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("FitCore Health Coach error (${response.code}): ${extractError(raw)}")
                }
                val root = json.parseToJsonElement(raw).jsonObject
                val reply = root["reply"]?.jsonPrimitive?.contentOrNull
                    ?: root["response"]?.jsonPrimitive?.contentOrNull
                    ?: root["message"]?.jsonPrimitive?.contentOrNull
                    ?: raw
                HealthChatResponse(reply = reply)
            }
        }
    }

    private fun parseFitnessPlan(raw: String): FitnessPlanResponse {
        val root = json.parseToJsonElement(raw).jsonObject
        val payload = root["plan"]?.takeIf { it is JsonObject }?.jsonObject ?: root

        val estimatedDays = payload["estimatedDays"]?.jsonPrimitive?.intOrNull ?: 0
        val estimatedTimelineLabel = payload["estimatedTimelineLabel"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val weeklyPace = payload["weeklyPace"]?.jsonPrimitive?.contentOrNull.orEmpty()

        val milestones = payload["milestones"]?.jsonArray?.mapNotNull { el ->
            when (el) {
                is JsonPrimitive -> el.contentOrNull
                is JsonObject -> el["title"]?.jsonPrimitive?.contentOrNull
                    ?: el["description"]?.jsonPrimitive?.contentOrNull
                    ?: el.toString()
                else -> el.toString()
            }
        }.orEmpty()

        val weeklySplit = payload["weeklySplit"]?.jsonArray?.map { el ->
            when (el) {
                is JsonObject -> FitnessPlanSplitDay(
                    day = el["day"]?.jsonPrimitive?.contentOrNull
                        ?: el["name"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    focus = el["focus"]?.jsonPrimitive?.contentOrNull
                        ?: el["workout"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    summary = el["summary"]?.jsonPrimitive?.contentOrNull
                        ?: el["exercises"]?.let(::joinElement).orEmpty()
                )
                is JsonPrimitive -> FitnessPlanSplitDay(day = "Session", focus = el.content, summary = "")
                else -> FitnessPlanSplitDay(day = "Session", focus = el.toString(), summary = "")
            }
        }.orEmpty()

        val nutritionTips = payload["nutritionTips"]?.jsonArray?.mapNotNull { el ->
            when (el) {
                is JsonPrimitive -> el.contentOrNull
                else -> el.toString()
            }
        }.orEmpty()

        return FitnessPlanResponse(
            estimatedDays = estimatedDays,
            estimatedTimelineLabel = estimatedTimelineLabel,
            weeklyPace = weeklyPace,
            milestones = milestones,
            weeklySplit = weeklySplit,
            nutritionTips = nutritionTips
        )
    }

    private fun joinElement(el: JsonElement): String = when (el) {
        is JsonArray -> el.joinToString(", ") { it.jsonPrimitive.contentOrNull ?: it.toString() }
        is JsonPrimitive -> el.contentOrNull.orEmpty()
        else -> el.toString()
    }

    private fun extractError(raw: String): String {
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            obj["error"]?.jsonPrimitive?.contentOrNull
                ?: obj["message"]?.jsonPrimitive?.contentOrNull
                ?: raw
        }.getOrElse { raw.ifBlank { "Request failed" } }
    }
}
