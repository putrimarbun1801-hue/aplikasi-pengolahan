package com.example.pengolahantbs.model

data class ResponseMessage(
    val status: String,
    val message: String,
    val user: User? = null
)