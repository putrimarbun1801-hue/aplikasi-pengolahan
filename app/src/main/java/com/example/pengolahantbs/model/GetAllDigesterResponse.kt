package com.example.pengolahantbs.model

data class GetAllDigesterResponse(
    val success: Boolean,
    val data: List<Digester> = emptyList()
)