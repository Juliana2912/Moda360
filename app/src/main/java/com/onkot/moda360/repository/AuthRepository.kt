package com.onkot.moda360.repository

import android.content.Context
import android.util.Log
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.onkot.moda360.network.VolleySingleton
import com.onkot.moda360.model.AuthResponse
import org.json.JSONException
import org.json.JSONObject

class AuthRepository(private val context: Context) {

    private val supabaseUrlRaw = com.onkot.moda360.BuildConfig.SUPABASE_URL
    private val supabaseUrl = supabaseUrlRaw.trimEnd('/')
    private val supabaseKey = com.onkot.moda360.BuildConfig.SUPABASE_KEY

    fun signIn(email: String, password: String, callback: (Result<AuthResponse>) -> Unit) {
        // Usar JSON directamente porque en algunos entornos el form-urlencoded da 400 (bad_json)
        signInJson(email, password, callback)
    }

    private fun signInJson(email: String, password: String, callback: (Result<AuthResponse>) -> Unit) {
        val url = "$supabaseUrl/auth/v1/token?grant_type=password"
        val body = JSONObject()
        body.put("email", email)
        body.put("password", password)

        Log.d("AuthRepository", "signInJson will call url=$url apiKeyPresent=${!supabaseKey.isNullOrEmpty()}")

        val req = object : JsonObjectRequest(
            Request.Method.POST,
            url,
            body,
            Response.Listener { response ->
                try {
                    Log.d("AuthRepository", "signInJson response: $response")
                    val access = if (response.has("access_token")) response.optString("access_token") else null
                    val refresh = if (response.has("refresh_token")) response.optString("refresh_token") else null
                    val expiresIn = if (response.has("expires_in")) response.optInt("expires_in") else null
                    val tokenType = if (response.has("token_type")) response.optString("token_type") else null
                    val userObj = if (response.has("user")) response.optJSONObject("user") else null
                    val user = if (userObj != null) {
                        val id = if (userObj.has("id")) userObj.optString("id") else null
                        val emailR = if (userObj.has("email")) userObj.optString("email") else null
                        com.onkot.moda360.model.AuthUser(id, emailR)
                    } else null

                    val authResponse = AuthResponse(access, refresh, expiresIn, tokenType, user)
                    callback(Result.success(authResponse))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            Response.ErrorListener { error ->
                val body = error.networkResponse?.data?.let { String(it, Charsets.UTF_8) }
                val status = error.networkResponse?.statusCode
                var msg = error.message ?: "unknown"
                if (!body.isNullOrEmpty()) {
                    try {
                        val json = JSONObject(body)
                        if (json.has("error")) msg = json.optString("error")
                        else if (json.has("message")) msg = json.optString("message")
                        else if (json.has("error_description")) msg = json.optString("error_description")
                        else msg = body
                    } catch (je: JSONException) {
                        msg = body
                    }
                }
                Log.d("AuthRepository", "signInJson error status=$status body=$body message=$msg")
                callback(Result.failure(Exception("$status: $msg")))
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                if (!supabaseKey.isNullOrEmpty()) headers["apikey"] = supabaseKey
                headers["Content-Type"] = "application/json"
                headers["Authorization"] = "Bearer $supabaseKey"
                headers["Accept"] = "application/json"
                return headers
            }
        }

        VolleySingleton.getRequestQueue(context).add(req)
    }

    // Nuevo: registro (signup)
    fun signUp(email: String, password: String, nombreCompleto: String, callback: (Result<AuthResponse>) -> Unit) {
        val url = "$supabaseUrl/auth/v1/signup"
        val body = JSONObject()
        body.put("email", email)
        body.put("password", password)
        val data = JSONObject()
        data.put("nombre_completo", nombreCompleto)
        body.put("data", data)

        Log.d("AuthRepository", "signUp will call url=$url apiKeyPresent=${!supabaseKey.isNullOrEmpty()}")

        val req = object : JsonObjectRequest(
            Request.Method.POST,
            url,
            body,
            Response.Listener { response ->
                try {
                    Log.d("AuthRepository", "signUp response: $response")
                    // Supabase puede devolver {"user":{...}, "access_token":..., "refresh_token":...} o sólo user
                    val access = if (response.has("access_token")) response.optString("access_token") else null
                    val refresh = if (response.has("refresh_token")) response.optString("refresh_token") else null
                    val expiresIn = if (response.has("expires_in")) response.optInt("expires_in") else null
                    val tokenType = if (response.has("token_type")) response.optString("token_type") else null
                    val userObj = if (response.has("user")) response.optJSONObject("user") else null
                    val user = if (userObj != null) {
                        val id = if (userObj.has("id")) userObj.optString("id") else null
                        val emailR = if (userObj.has("email")) userObj.optString("email") else null
                        com.onkot.moda360.model.AuthUser(id, emailR)
                    } else null

                    val authResponse = AuthResponse(access, refresh, expiresIn, tokenType, user)
                    callback(Result.success(authResponse))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            Response.ErrorListener { error ->
                val bodyStr = error.networkResponse?.data?.let { String(it, Charsets.UTF_8) }
                val status = error.networkResponse?.statusCode
                var msg = error.message ?: "unknown"
                if (!bodyStr.isNullOrEmpty()) {
                    try {
                        val json = JSONObject(bodyStr)
                        if (json.has("error")) msg = json.optString("error")
                        else if (json.has("message")) msg = json.optString("message")
                        else if (json.has("msg")) msg = json.optString("msg")
                        else msg = bodyStr
                    } catch (je: JSONException) {
                        msg = bodyStr
                    }
                }
                Log.d("AuthRepository", "signUp error status=$status body=$bodyStr message=$msg")
                callback(Result.failure(Exception("$status: $msg")))
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                if (!supabaseKey.isNullOrEmpty()) headers["apikey"] = supabaseKey
                headers["Content-Type"] = "application/json"
                headers["Accept"] = "application/json"
                return headers
            }
        }

        VolleySingleton.getRequestQueue(context).add(req)
    }

    fun refreshToken(refreshToken: String, callback: (Result<AuthResponse>) -> Unit) {
        val url = "$supabaseUrl/auth/v1/token"
        val body = JSONObject()
        body.put("grant_type", "refresh_token")
        body.put("refresh_token", refreshToken)

        val req = object : JsonObjectRequest(
            Request.Method.POST,
            url,
            body,
            Response.Listener { response ->
                try {
                    val access = if (response.has("access_token")) response.optString("access_token") else null
                    val refresh = if (response.has("refresh_token")) response.optString("refresh_token") else null
                    val expiresIn = if (response.has("expires_in")) response.optInt("expires_in") else null
                    val tokenType = if (response.has("token_type")) response.optString("token_type") else null
                    val userObj = if (response.has("user")) response.optJSONObject("user") else null
                    val user = if (userObj != null) {
                        val id = if (userObj.has("id")) userObj.optString("id") else null
                        val emailR = if (userObj.has("email")) userObj.optString("email") else null
                        com.onkot.moda360.model.AuthUser(id, emailR)
                    } else null

                    val authResponse = AuthResponse(access, refresh, expiresIn, tokenType, user)
                    callback(Result.success(authResponse))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            Response.ErrorListener { error ->
                val msg = error.networkResponse?.statusCode?.toString() ?: error.message ?: "unknown"
                callback(Result.failure(Exception(msg)))
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["apikey"] = supabaseKey
                headers["Content-Type"] = "application/json"
                return headers
            }
        }

        VolleySingleton.getRequestQueue(context).add(req)
    }

    fun getProfile(userId: String, accessToken: String, callback: (Result<String>) -> Unit) {
        val url = "$supabaseUrl/rest/v1/usuarios?select=*,roles_usuario()&id=eq.$userId"

        val req = object : JsonArrayRequest(
            Request.Method.GET,
            url,
            null,
            Response.Listener { jsonArray ->
                try {
                    callback(Result.success(jsonArray.toString()))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            Response.ErrorListener { error ->
                val msg = error.networkResponse?.statusCode?.toString() ?: error.message ?: "unknown"
                callback(Result.failure(Exception(msg)))
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Authorization"] = "Bearer $accessToken"
                headers["apikey"] = supabaseKey
                headers["Accept"] = "application/json"
                return headers
            }
        }

        VolleySingleton.getRequestQueue(context).add(req)
    }

    fun signOut(accessToken: String, callback: (Result<Unit>) -> Unit) {
        val url = "$supabaseUrl/auth/v1/logout"
        val req = object : JsonObjectRequest(
            Request.Method.POST,
            url,
            JSONObject(),
            Response.Listener { _ ->
                callback(Result.success(Unit))
            },
            Response.ErrorListener { error ->
                val msg = error.networkResponse?.statusCode?.toString() ?: error.message ?: "unknown"
                callback(Result.failure(Exception(msg)))
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Authorization"] = "Bearer $accessToken"
                headers["apikey"] = supabaseKey
                return headers
            }
        }

        VolleySingleton.getRequestQueue(context).add(req)
    }

}
