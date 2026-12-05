package com.example.homework1.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

interface TokenStore {
    fun getToken(): String?
    fun saveToken(token: String?)
}

class InMemoryTokenStore : TokenStore {
    private var token: String? = null
    override fun getToken(): String? = token
    override fun saveToken(token: String?) {
        this.token = token
    }
}

class PrefsTokenStore(context: Context) : TokenStore {
    private val prefs = context.getSharedPreferences("digital_verify_emp_prefs", Context.MODE_PRIVATE)
    override fun getToken(): String? = prefs.getString("emp_auth_token", null)
    override fun saveToken(token: String?) {
        prefs.edit().apply {
            if (token.isNullOrBlank()) remove("emp_auth_token") else putString("emp_auth_token", token)
        }.apply()
    }
}

data class EmployeeAuthResult(
    val success: Boolean,
    val token: String = "",
    val userId: Long = 0L,
    val fullName: String = "",
    val email: String = "",
    val role: String = "",
    val errorMessage: String = ""
)

data class KycCaseSummary(
    val id: Long,
    val caseNumber: String,
    val playerName: String,
    val accountNumber: String,
    val status: String,
    val priority: String,
    val reason: String,
    val assignedTo: String,
    val submittedAt: String
)

data class KycDocumentItem(
    val id: Long,
    val documentType: String,
    val fileName: String,
    val status: String
)

data class KycCaseDetail(
    val summary: KycCaseSummary,
    val country: String,
    val accountStatus: String,
    val decisionNotes: String,
    val documents: List<KycDocumentItem>
)

class EmployeeApiClient(
    private val context: Context?,
    val baseUrl: String = overrideBaseUrl ?: getSavedBaseUrl(context),
    private val tokenStore: TokenStore = context?.let { PrefsTokenStore(it) } ?: InMemoryTokenStore()
) {

    fun getDocumentViewUrl(id: Long): String = "$baseUrl/documents/$id/view"

    companion object {
        const val BASE_URL = "http://192.168.40.26:8080/api"

        @Volatile
        var overrideBaseUrl: String? = null

        fun getSavedBaseUrl(context: Context?): String {
            if (context == null) return overrideBaseUrl ?: BASE_URL
            val prefs = context.getSharedPreferences("digital_verify_emp_prefs", Context.MODE_PRIVATE)
            return prefs.getString("emp_server_url", null) ?: overrideBaseUrl ?: BASE_URL
        }

        fun saveServerUrl(context: Context, newUrl: String) {
            var url = newUrl.trim()
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            if (!url.endsWith("/api")) {
                url = url.trimEnd('/') + "/api"
            }
            overrideBaseUrl = url
            val prefs = context.getSharedPreferences("digital_verify_emp_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("emp_server_url", url).apply()
        }
    }

    fun getToken(): String? = tokenStore.getToken()
    fun saveToken(token: String?) = tokenStore.saveToken(token)

    suspend fun loginEmployee(email: String, password: String): EmployeeAuthResult = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("email", email.trim())
            put("password", password)
        }
        val (code, json) = requestJson("POST", "/auth/employee/login", body, includeAuth = false)
        if (code in 200..299 && json.optBoolean("success", false)) {
            val token = json.optString("token", "")
            saveToken(token)
            EmployeeAuthResult(
                success = true,
                token = token,
                userId = json.optLong("userId", 0L),
                fullName = json.optString("fullName", "Operator"),
                email = json.optString("email", email),
                role = json.optString("role", "EMPLOYEE")
            )
        } else {
            EmployeeAuthResult(
                success = false,
                errorMessage = json.optString("message", "Error de autenticación ($code)")
            )
        }
    }

    suspend fun getMe(): Pair<Boolean, JSONObject> = withContext(Dispatchers.IO) {
        val (code, json) = requestJson("GET", "/auth/me", null, includeAuth = true)
        Pair(code in 200..299 && json.optBoolean("success", false), json)
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        runCatching { requestJson("POST", "/auth/logout", JSONObject(), includeAuth = true) }
        saveToken(null)
    }

    suspend fun getDashboardStats(): Pair<Boolean, JSONObject> = withContext(Dispatchers.IO) {
        val (code, json) = requestJson("GET", "/stats/dashboard", null, includeAuth = true)
        Pair(code in 200..299, json)
    }

    suspend fun getCases(status: String = "", search: String = ""): List<KycCaseSummary> = withContext(Dispatchers.IO) {
        val params = mutableListOf<String>()
        if (status.isNotBlank()) params.add("status=$status")
        if (search.isNotBlank()) params.add("search=$search")
        val qs = if (params.isEmpty()) "" else "?${params.joinToString("&")}"
        val (code, arr) = requestJsonArray("GET", "/cases$qs")
        if (code !in 200..299) return@withContext emptyList()
        val list = mutableListOf<KycCaseSummary>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            list.add(
                KycCaseSummary(
                    id = o.optLong("id", 0L),
                    caseNumber = o.optString("caseNumber", ""),
                    playerName = o.optString("playerName", ""),
                    accountNumber = o.optString("accountNumber", ""),
                    status = o.optString("status", "pending"),
                    priority = o.optString("priority", "medium"),
                    reason = o.optString("reason", "proactive_kyc"),
                    assignedTo = o.optString("assignedTo", "Unassigned"),
                    submittedAt = o.optString("submittedAt", "")
                )
            )
        }
        list
    }

    suspend fun getCaseById(id: Long): KycCaseDetail? = withContext(Dispatchers.IO) {
        val (code, json) = requestJson("GET", "/cases/$id", null, includeAuth = true)
        if (code !in 200..299) return@withContext null
        val c = json.optJSONObject("case") ?: return@withContext null
        val docsArr = json.optJSONArray("documents") ?: JSONArray()
        val docs = mutableListOf<KycDocumentItem>()
        for (i in 0 until docsArr.length()) {
            val d = docsArr.optJSONObject(i) ?: continue
            docs.add(
                KycDocumentItem(
                    id = d.optLong("id", 0L),
                    documentType = d.optString("documentType", ""),
                    fileName = d.optString("fileName", ""),
                    status = d.optString("status", "PENDING")
                )
            )
        }
        KycCaseDetail(
            summary = KycCaseSummary(
                id = c.optLong("id", id),
                caseNumber = c.optString("caseNumber", ""),
                playerName = c.optString("playerName", ""),
                accountNumber = c.optString("accountNumber", ""),
                status = c.optString("status", "pending"),
                priority = c.optString("priority", "medium"),
                reason = c.optString("reason", "proactive_kyc"),
                assignedTo = c.optString("assignedTo", "Unassigned"),
                submittedAt = c.optString("submittedAt", "")
            ),
            country = c.optString("country", "CO"),
            accountStatus = c.optString("accountStatus", "Active"),
            decisionNotes = c.optString("decisionNotes", ""),
            documents = docs
        )
    }

    suspend fun assignCase(id: Long, operatorName: String): Pair<Boolean, JSONObject> = withContext(Dispatchers.IO) {
        val body = JSONObject().put("operatorName", operatorName)
        val (code, json) = requestJson("POST", "/cases/$id/assign", body, includeAuth = true)
        Pair(code in 200..299 && json.optBoolean("success", false), json)
    }

    suspend fun makeCaseDecision(
        id: Long,
        status: String,
        verificationDecision: String,
        accountStatusDecision: String,
        decisionNotes: String
    ): Pair<Boolean, JSONObject> = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("status", status)
            put("verificationDecision", verificationDecision)
            put("accountStatusDecision", accountStatusDecision)
            put("decisionNotes", decisionNotes)
        }
        val (code, json) = requestJson("POST", "/cases/$id/decision", body, includeAuth = true)
        Pair(code in 200..299 && json.optBoolean("success", false), json)
    }

    suspend fun requestAdditionalDoc(id: Long, note: String): Pair<Boolean, JSONObject> = withContext(Dispatchers.IO) {
        val body = JSONObject().put("note", note)
        val (code, json) = requestJson("POST", "/cases/$id/request-doc", body, includeAuth = true)
        Pair(code in 200..299 && json.optBoolean("success", false), json)
    }

    suspend fun getMonthlyReport(originMonth: String = "", compMonth: String = "", goal: Int = 20): Pair<Boolean, JSONObject> =
        withContext(Dispatchers.IO) {
            val params = mutableListOf("goal=$goal")
            if (originMonth.isNotBlank()) params.add("originMonth=$originMonth")
            if (compMonth.isNotBlank()) params.add("compMonth=$compMonth")
            val (code, json) = requestJson("GET", "/reports/monthly?${params.joinToString("&")}", null, includeAuth = true)
            Pair(code in 200..299 && json.optBoolean("success", false), json)
        }

    suspend fun exportReportsCsv(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        requestText("GET", "/reports/export.csv")
    }

    suspend fun getAuditLogs(): Pair<Boolean, JSONArray> = withContext(Dispatchers.IO) {
        val (code, arr) = requestJsonArray("GET", "/audit-logs")
        Pair(code in 200..299, arr)
    }

    suspend fun getActivityLogs(): Pair<Boolean, JSONArray> = withContext(Dispatchers.IO) {
        val (code, arr) = requestJsonArray("GET", "/activity-logs")
        Pair(code in 200..299, arr)
    }

    suspend fun getNotifications(): Pair<Boolean, JSONArray> = withContext(Dispatchers.IO) {
        val (code, arr) = requestJsonArray("GET", "/notifications")
        Pair(code in 200..299, arr)
    }

    suspend fun markAllNotificationsRead(): Boolean = withContext(Dispatchers.IO) {
        val (code, _) = requestJson("POST", "/notifications/mark-all-read", JSONObject(), includeAuth = true)
        code in 200..299
    }

    suspend fun getEmployeeSettings(): Pair<Boolean, JSONObject> = withContext(Dispatchers.IO) {
        val (code, json) = requestJson("GET", "/employee/settings", null, includeAuth = true)
        Pair(code in 200..299, json)
    }

    suspend fun updateEmployeeSettings(language: String, timezone: String, queueAlertsEnabled: Boolean): Pair<Boolean, JSONObject> =
        withContext(Dispatchers.IO) {
            val body = JSONObject().apply {
                put("language", language)
                put("timezone", timezone)
                put("queueAlertsEnabled", queueAlertsEnabled)
            }
            val (code, json) = requestJson("PUT", "/employee/settings", body, includeAuth = true)
            Pair(code in 200..299 && json.optBoolean("success", false), json)
        }

    suspend fun changePassword(currentPassword: String, newPassword: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val body = JSONObject().apply {
                put("currentPassword", currentPassword)
                put("newPassword", newPassword)
            }
            val (code, json) = requestJson("POST", "/employee/change-password", body, includeAuth = true)
            val success = code in 200..299 && json.optBoolean("success", false)
            val msg = json.optString("message", if (success) "Contraseña actualizada exitosamente" else "Error al cambiar contraseña ($code)")
            Pair(success, msg)
        }

    suspend fun viewDocumentBytes(id: Long): Pair<Boolean, ByteArray> = withContext(Dispatchers.IO) {
        requestRawBytes("GET", "/documents/$id/view")
    }

    suspend fun downloadDocumentBytes(id: Long): Pair<Boolean, ByteArray> = withContext(Dispatchers.IO) {
        requestRawBytes("GET", "/documents/$id/download")
    }

    private fun requestJson(method: String, path: String, body: JSONObject?, includeAuth: Boolean): Pair<Int, JSONObject> {
        return try {
            val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 20000
                readTimeout = 25000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "DigitalVerifyAndroid/1.0")
                setRequestProperty("bypass-tunnel-reminder", "true")
                if (includeAuth) getToken()?.let { setRequestProperty("Authorization", "Bearer $it") }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }
            if (body != null) conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
            conn.disconnect()
            Pair(code, runCatching { JSONObject(text) }.getOrDefault(JSONObject()))
        } catch (e: Exception) {
            Pair(0, JSONObject().put("message", e.message ?: "No se pudo conectar al servidor"))
        }
    }

    private fun requestJsonArray(method: String, path: String): Pair<Int, JSONArray> {
        return try {
            val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 20000
                readTimeout = 25000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "DigitalVerifyAndroid/1.0")
                setRequestProperty("bypass-tunnel-reminder", "true")
                getToken()?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: "[]"
            conn.disconnect()
            Pair(code, runCatching { JSONArray(text) }.getOrDefault(JSONArray()))
        } catch (e: Exception) {
            Pair(0, JSONArray())
        }
    }

    private fun requestText(method: String, path: String): Pair<Boolean, String> {
        return try {
            val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 8000
                readTimeout = 10000
                getToken()?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            conn.disconnect()
            Pair(code in 200..299, text)
        } catch (e: Exception) {
            Pair(false, e.message ?: "")
        }
    }

    private fun requestRawBytes(method: String, path: String): Pair<Boolean, ByteArray> {
        return try {
            val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 8000
                readTimeout = 10000
                getToken()?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val bytes = stream?.use { it.readBytes() } ?: ByteArray(0)
            conn.disconnect()
            Pair(code in 200..299, bytes)
        } catch (e: Exception) {
            Pair(false, ByteArray(0))
        }
    }
}
