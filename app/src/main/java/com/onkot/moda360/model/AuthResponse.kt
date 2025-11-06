package com.onkot.moda360.model

data class AuthUser(
    val id: String?,
    val email: String?
)

data class AuthResponse(
    val accessToken: String?,
    val refreshToken: String?,
    val expiresIn: Int?,
    val tokenType: String?,
    val user: AuthUser?
)
