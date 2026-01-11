package com.example.pengolahantbs.model

data class GetAllRestanLoriResponse(
    val success: Boolean,
    val data: List<Restan_Lori> = emptyList()
)