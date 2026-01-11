package com.example.pengolahantbs.model

data class RekapPengolahan(
    val Tanggal: String,

    val tbs_diolah_hari_ini: Double,
    val tbs_diolah_sd_hi: Double,

    val kapasitas_olah_hari_ini: Double,
    val kapasitas_olah_sd_hi: Double,

    val restan: Double,

    val jam_olah_hari_ini: Double,
    val jam_olah_sd_hi: Double
)
