package com.example.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class McpToolSpec(
    val name: String,
    val description: String = ""
)

data class McpServerConfig(
    val id: String,
    val name: String,
    val category: String,
    val endpointUrl: String = "",
    val authToken: String = "",
    val enabled: Boolean = false,
    val description: String = "",
    val discoveredTools: List<McpToolSpec> = emptyList()
)

data class McpConnectionResult(
    val ok: Boolean,
    val serverName: String,
    val protocolVersion: String = "2024-11-05",
    val tools: List<McpToolSpec> = emptyList(),
    val message: String
)

/**
 * Real Model Context Protocol (MCP) JSON-RPC 2.0 client over Streamable HTTP / SSE.
 * Performs live `initialize`, `tools/list`, and `tools/call` calls against any HTTPS MCP server.
 */
object McpClientManager {

    const val PROTOCOL_VERSION = "2024-11-05"

    fun defaultBlueprints(): List<McpServerConfig> = listOf(
        McpServerConfig(
            id = "mcp_slack",
            name = "Slack MCP",
            category = "Messaging",
            endpointUrl = "",
            description = "Post channel updates, read threads, and search Slack workspace history."
        ),
        McpServerConfig(
            id = "mcp_gmail",
            name = "Gmail & Workspace MCP",
            category = "Email & Calendar",
            endpointUrl = "",
            description = "Search Gmail threads, send drafts, and manage Google Calendar & Drive."
        ),
        McpServerConfig(
            id = "mcp_github",
            name = "GitHub MCP",
            category = "Engineering",
            endpointUrl = "",
            description = "Inspect repositories, open issues, review pull requests, and check CI."
        ),
        McpServerConfig(
            id = "mcp_notion",
            name = "Notion MCP",
            category = "Knowledge",
            endpointUrl = "",
            description = "Search workspace pages, update project docs, and sync task databases."
        ),
        McpServerConfig(
            id = "mcp_postgres",
            name = "PostgreSQL / DB MCP",
            category = "Database",
            endpointUrl = "",
            description = "Inspect database schemas and run read-only analytical SQL queries."
        ),
        McpServerConfig(
            id = "mcp_custom",
            name = "Custom HTTPS MCP",
            category = "Custom",
            endpointUrl = "",
            description = "Connect any self-hosted or cloud Streamable HTTP MCP server endpoint."
        )
    )

    suspend fun testAndDiscover(server: McpServerConfig): McpConnectionResult = withContext(Dispatchers.IO) {
        val url = server.endpointUrl.trim()
        if (url.isBlank() || (!url.startsWith("https://") && !url.startsWith("http://"))) {
            return@withContext McpConnectionResult(
                ok = false,
                serverName = server.name,
                message = "Enter a valid MCP server URL starting with https:// before testing."
            )
        }

        try {
            val initPayload = JSONObject().apply {
                put("jsonrpc", "2.0")
                put("id", 1)
                put("method", "initialize")
                put("params", JSONObject().apply {
                    put("protocolVersion", PROTOCOL_VERSION)
                    put("capabilities", JSONObject())
                    put("clientInfo", JSONObject().apply {
                        put("name", "QORIX Android")
                        put("version", "2.0.0")
                    })
                })
            }

            val initResp = postJsonRpc(url, server.authToken, initPayload)
            val initResult = initResp.optJSONObject("result")
            val negotiatedVersion = initResult?.optString("protocolVersion").orEmpty().ifBlank { PROTOCOL_VERSION }
            val remoteName = initResult?.optJSONObject("serverInfo")?.optString("name").orEmpty().ifBlank { server.name }

            val listPayload = JSONObject().apply {
                put("jsonrpc", "2.0")
                put("id", 2)
                put("method", "tools/list")
                put("params", JSONObject())
            }
            val listResp = postJsonRpc(url, server.authToken, listPayload)
            val toolsArray = listResp.optJSONObject("result")?.optJSONArray("tools") ?: JSONArray()
            val tools = mutableListOf<McpToolSpec>()
            for (i in 0 until toolsArray.length()) {
                val obj = toolsArray.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isNotEmpty()) {
                    tools.add(McpToolSpec(name = name, description = obj.optString("description").trim()))
                }
            }

            McpConnectionResult(
                ok = true,
                serverName = remoteName,
                protocolVersion = negotiatedVersion,
                tools = tools,
                message = "Connected to $remoteName (MCP $negotiatedVersion) · ${tools.size} tool(s) discovered."
            )
        } catch (e: Exception) {
            val formatted = DeepfindErrorFormatter.format(e, "${server.name} handshake")
            McpConnectionResult(
                ok = false,
                serverName = server.name,
                message = formatted.asInlineNotice()
            )
        }
    }

    suspend fun callTool(
        server: McpServerConfig,
        toolName: String,
        arguments: JSONObject = JSONObject()
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("jsonrpc", "2.0")
                put("id", System.currentTimeMillis() % 100_000)
                put("method", "tools/call")
                put("params", JSONObject().apply {
                    put("name", toolName)
                    put("arguments", arguments)
                })
            }
            val resp = postJsonRpc(server.endpointUrl.trim(), server.authToken, payload)
            val errorObj = resp.optJSONObject("error")
            if (errorObj != null) {
                throw IllegalStateException(errorObj.optString("message", "MCP tool call returned an error"))
            }
            val contentArr = resp.optJSONObject("result")?.optJSONArray("content")
            if (contentArr != null && contentArr.length() > 0) {
                buildString {
                    for (i in 0 until contentArr.length()) {
                        val item = contentArr.optJSONObject(i)
                        val text = item?.optString("text").orEmpty()
                        if (text.isNotBlank()) {
                            if (isNotEmpty()) append("\n")
                            append(text)
                        }
                    }
                }.ifBlank { resp.toString() }
            } else {
                resp.optJSONObject("result")?.toString() ?: "Tool executed successfully."
            }
        }
    }

    private fun postJsonRpc(endpointUrl: String, authToken: String, body: JSONObject): JSONObject {
        val conn = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12_000
            readTimeout = 20_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json, text/event-stream")
            if (authToken.isNotBlank()) {
                val headerVal = if (authToken.startsWith("Bearer ", ignoreCase = true)) authToken else "Bearer $authToken"
                setRequestProperty("Authorization", headerVal)
            }
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val raw = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }.trim()
            if (status !in 200..299) {
                throw IllegalStateException("HTTP $status from MCP endpoint: ${raw.take(180)}")
            }
            // Handle either standard JSON response or SSE `data: {...}` response
            val jsonText = if (raw.startsWith("{")) {
                raw
            } else {
                raw.lineSequence()
                    .map { it.trim() }
                    .filter { it.startsWith("data:") }
                    .map { it.removePrefix("data:").trim() }
                    .lastOrNull { it.startsWith("{") }
                    ?: throw IllegalStateException("MCP server returned an unsupported payload format.")
            }
            return JSONObject(jsonText)
        } finally {
            conn.disconnect()
        }
    }

    fun serializeConfigs(configs: List<McpServerConfig>): String {
        val arr = JSONArray()
        configs.forEach { s ->
            val toolsArr = JSONArray()
            s.discoveredTools.forEach { t ->
                toolsArr.put(JSONObject().apply {
                    put("name", t.name)
                    put("description", t.description)
                })
            }
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("category", s.category)
                put("endpointUrl", s.endpointUrl)
                put("authToken", s.authToken)
                put("enabled", s.enabled)
                put("description", s.description)
                put("discoveredTools", toolsArr)
            })
        }
        return arr.toString()
    }

    fun deserializeConfigs(rawJson: String?): List<McpServerConfig> {
        if (rawJson.isNullOrBlank()) return defaultBlueprints()
        return try {
            val arr = JSONArray(rawJson)
            val list = mutableListOf<McpServerConfig>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val toolsArr = o.optJSONArray("discoveredTools") ?: JSONArray()
                val tools = mutableListOf<McpToolSpec>()
                for (j in 0 until toolsArr.length()) {
                    val to = toolsArr.optJSONObject(j) ?: continue
                    val tn = to.optString("name").trim()
                    if (tn.isNotEmpty()) tools.add(McpToolSpec(tn, to.optString("description")))
                }
                list.add(
                    McpServerConfig(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        category = o.optString("category"),
                        endpointUrl = o.optString("endpointUrl"),
                        authToken = o.optString("authToken"),
                        enabled = o.optBoolean("enabled", false),
                        description = o.optString("description"),
                        discoveredTools = tools
                    )
                )
            }
            if (list.isEmpty()) defaultBlueprints() else list
        } catch (_: Exception) {
            defaultBlueprints()
        }
    }
}
