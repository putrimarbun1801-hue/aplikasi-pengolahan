package com.example.pengolahantbs.model

class GetAllPengolahanResponse (
    val success: Boolean,
    val data: List<Pengolahan> = emptyList()
)