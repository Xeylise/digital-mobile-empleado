package com.example.homework1

import com.example.homework1.data.EmployeeApiClient
import com.example.homework1.data.InMemoryTokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EmployeeApiClientTest {

    private lateinit var server: MockWebServer
    private lateinit var tokenStore: InMemoryTokenStore
    private lateinit var client: EmployeeApiClient
    private val calledEndpoints = mutableSetOf<String>()

    @Before
    fun setUp() {
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val method = request.method ?: "GET"
                val path = request.path ?: ""
                calledEndpoints.add("$method $path")

                return when {
                    path == "/api/auth/employee/login" -> {
                        val body = request.body.readUtf8()
                        val req = runCatching { JSONObject(body) }.getOrDefault(JSONObject())
                        if ((req.optString("email") == "paola.castro@control-desk.com") && (req.optString("password") == "operator123")) {
                            jsonResponse(200, JSONObject().put("success", true).put("token", "emp.token").put("userId", 7L).put("fullName", "Paola Castro").put("role", "EMPLOYEE").toString())
                        } else {
                            jsonResponse(401, JSONObject().put("success", false).put("message", "Credenciales incorrectas").toString())
                        }
                    }
                    path == "/api/auth/me" -> {
                        jsonResponse(200, JSONObject().put("success", true).put("user", JSONObject().put("role", "EMPLOYEE")).toString())
                    }
                    path == "/api/auth/logout" -> {
                        jsonResponse(200, JSONObject().put("success", true).toString())
                    }
                    path == "/api/stats/dashboard" -> {
                        jsonResponse(200, JSONObject().put("totalCases", 11).put("pendingCases", 3).toString())
                    }
                    path.startsWith("/api/cases?") -> {
                        jsonResponse(200, JSONArray().put(JSONObject().put("id", 1L).put("caseNumber", "DV-1024").put("playerName", "carlos_m99")).toString())
                    }
                    path == "/api/cases" -> {
                        jsonResponse(200, JSONArray().put(JSONObject().put("id", 1L).put("caseNumber", "DV-1024").put("playerName", "carlos_m99")).toString())
                    }
                    path == "/api/cases/1" -> {
                        jsonResponse(200, JSONObject().put("case", JSONObject().put("id", 1L).put("caseNumber", "DV-1024").put("playerName", "carlos_m99")).put("documents", JSONArray()).toString())
                    }
                    path == "/api/cases/99" -> {
                        jsonResponse(404, JSONObject().put("message", "Caso no encontrado").toString())
                    }
                    path == "/api/cases/1/assign" -> {
                        jsonResponse(200, JSONObject().put("success", true).toString())
                    }
                    path == "/api/cases/1/decision" -> {
                        jsonResponse(200, JSONObject().put("success", true).put("status", "approved").toString())
                    }
                    path == "/api/cases/1/request-doc" -> {
                        jsonResponse(200, JSONObject().put("success", true).put("status", "action_required").toString())
                    }
                    path.startsWith("/api/reports/monthly") -> {
                        jsonResponse(200, JSONObject().put("success", true).put("report", JSONObject().put("goal", 20)).toString())
                    }
                    path == "/api/reports/export.csv" -> {
                        MockResponse()
                            .setResponseCode(200)
                            .setHeader("Content-Type", "text/csv")
                            .setBody("ID,CaseNumber,PlayerName\n1,DV-1024,carlos_m99\n")
                    }
                    path == "/api/audit-logs" -> {
                        jsonResponse(200, JSONArray().put(JSONObject().put("action", "Assigned Case")).toString())
                    }
                    path == "/api/activity-logs" -> {
                        jsonResponse(200, JSONArray().put(JSONObject().put("tipoEvento", "APROBACIÓN_EXPEDIENTE")).toString())
                    }
                    path == "/api/notifications" -> {
                        jsonResponse(200, JSONArray().put(JSONObject().put("id", 1L).put("title", "Nuevo Caso")).toString())
                    }
                    path == "/api/notifications/mark-all-read" -> {
                        jsonResponse(200, JSONObject().put("success", true).toString())
                    }
                    path == "/api/employee/settings" -> {
                        jsonResponse(200, JSONObject().put("success", true).toString())
                    }
                    (path == "/api/documents/1/view") || (path == "/api/documents/1/download") -> {
                        MockResponse()
                            .setResponseCode(200)
                            .setHeader("Content-Type", "application/pdf")
                            .setBody(okio.Buffer().write(byteArrayOf(0x25, 0x50, 0x44, 0x46)))
                    }
                    else -> {
                        jsonResponse(404, JSONObject().put("message", "Not Found").toString())
                    }
                }
            }
        }
        server.start()

        val baseUrl = server.url("/api").toString().removeSuffix("/")
        tokenStore = InMemoryTokenStore()
        client = EmployeeApiClient(context = null, baseUrl = baseUrl, tokenStore = tokenStore)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun allEmployeeEndpoints_connectAndRespondProperly() = runBlocking {
        val (badSuccess, _, _, _, _, _, badMsg) = client.loginEmployee("paola.castro@control-desk.com", "wrong")
        assertFalse(badSuccess)
        assertEquals("Credenciales incorrectas", badMsg)

        val (loginSuccess, loginToken, _, fullName) = client.loginEmployee("paola.castro@control-desk.com", "operator123")
        assertTrue(loginSuccess)
        assertEquals("Paola Castro", fullName)
        assertEquals("emp.token", loginToken)
        assertEquals("emp.token", client.getToken())

        assertTrue(client.getMe().first)
        assertTrue(client.getDashboardStats().first)

        val cases = client.getCases()
        assertEquals(1, cases.size)
        assertEquals("carlos_m99", cases[0].playerName)

        val detail = client.getCaseById(1L)
        assertNotNull(detail)
        assertEquals("DV-1024", detail?.summary?.caseNumber)

        assertTrue(client.assignCase(1L, "Paola Castro").first)
        assertTrue(client.makeCaseDecision(1L, "approved", "Approve Verification", "Reactivate Account", "OK").first)
        assertTrue(client.requestAdditionalDoc(1L, "Need clearer ID").first)
        assertTrue(client.getMonthlyReport().first)
        assertTrue(client.exportReportsCsv().second.contains("carlos_m99"))
        assertTrue(client.getAuditLogs().first)
        assertTrue(client.getActivityLogs().first)
        assertTrue(client.getNotifications().first)
        assertTrue(client.markAllNotificationsRead())
        assertTrue(client.updateEmployeeSettings(language = "es", timezone = "utc-5", queueAlertsEnabled = true).first)
        assertArrayEquals(byteArrayOf(0x25, 0x50, 0x44, 0x46), client.viewDocumentBytes(1L).second)
        assertArrayEquals(byteArrayOf(0x25, 0x50, 0x44, 0x46), client.downloadDocumentBytes(1L).second)

        client.logout()
        assertNull(client.getToken())

        val expected = listOf(
            "POST /api/auth/employee/login",
            "GET /api/auth/me",
            "POST /api/auth/logout",
            "GET /api/stats/dashboard",
            "GET /api/cases",
            "GET /api/cases/1",
            "POST /api/cases/1/assign",
            "POST /api/cases/1/decision",
            "POST /api/cases/1/request-doc",
            "GET /api/reports/monthly?goal=20",
            "GET /api/reports/export.csv",
            "GET /api/audit-logs",
            "GET /api/activity-logs",
            "GET /api/notifications",
            "POST /api/notifications/mark-all-read",
            "PUT /api/employee/settings",
            "GET /api/documents/1/view",
            "GET /api/documents/1/download",
        )
        for (ep in expected) {
            assertTrue("Missing endpoint: $ep", calledEndpoints.contains(ep))
        }
    }

    @Test
    fun getCases_withFilterAndSearch_queriesCorrectParams() = runBlocking {
        val cases = client.getCases(status = "pending", search = "carlos")
        assertEquals(1, cases.size)
        assertTrue(calledEndpoints.contains("GET /api/cases?status=pending&search=carlos"))
    }

    @Test
    fun getCaseById_notFound_returnsNull() = runBlocking {
        val detail = client.getCaseById(99L)
        assertNull(detail)
    }

    private fun jsonResponse(code: Int, json: String): MockResponse {
        return MockResponse()
            .setResponseCode(code)
            .setHeader("Content-Type", "application/json; charset=UTF-8")
            .setBody(json)
    }
}
