package com.example.pengolahantbs.model

data class GetAllRebusanResponse(
    val success: Boolean,
    val data: List<Rebusan> = emptyList()
)