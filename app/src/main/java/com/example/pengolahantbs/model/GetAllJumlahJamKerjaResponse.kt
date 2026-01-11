package com.example.pengolahantbs.model

data class GetAllJumlahJamKerjaResponse(
    val success: Boolean,
    val data: List<Jumlah_Jam_Kerja> = emptyList()
)
