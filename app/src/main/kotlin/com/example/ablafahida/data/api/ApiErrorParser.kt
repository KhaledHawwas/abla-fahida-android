package com.example.ablafahida.data.api

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

/**
 * يستخرج رسالة الخطأ الحقيقية من استجابة السيرفر (ASP.NET Core ProblemDetails أو ApiResponse).
 */
object ApiErrorParser {

  fun parse(throwable: Throwable): String {
    if (throwable is HttpException) {
      val code = throwable.code()
      val rawBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
      val parsed = parseErrorBody(rawBody)
      if (!parsed.isNullOrBlank()) return parsed
      return "خطأ من السيرفر ($code)"
    }
    if (throwable is IOException) {
      return "تعذّر الاتصال بالسيرفر، تأكد من الإنترنت"
    }
    return throwable.message ?: "حدث خطأ غير متوقع"
  }

  fun parseErrorBody(rawBody: String?): String? {
    if (rawBody.isNullOrBlank()) return null
    return runCatching {
      val json = JsonParser.parseString(rawBody).asJsonObject

      // 1. ASP.NET Core ModelState validation errors: { "errors": { "Field": ["msg1", "msg2"] } }
      val errorsObj = json.getAsJsonObject("errors")
      if (errorsObj != null && errorsObj.size() > 0) {
        val messages = mutableListOf<String>()
        for (entry in errorsObj.entrySet()) {
          if (entry.value.isJsonArray) {
            entry.value.asJsonArray.forEach { el ->
              if (el.isJsonPrimitive) messages += el.asString
            }
          } else if (entry.value.isJsonPrimitive) {
            messages += entry.value.asString
          }
        }
        if (messages.isNotEmpty()) return messages.joinToString("\n")
      }

      // 2. ProblemDetails.detail
      json.get("detail")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let { return it }

      // 3. ApiResponse.message
      json.get("message")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let { return it }

      // 4. ProblemDetails.title
      json.get("title")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let { return it }

      rawBody
    }.getOrElse { rawBody }
  }
}
