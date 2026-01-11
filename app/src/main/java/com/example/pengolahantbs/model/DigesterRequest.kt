package com.example.pengolahantbs.model

data class DigesterRequest (
    val unit_no: String,
    val tanggal: String,
    val jam: String,
    val shift: String,
    val start_stop: String,
    val tekanan_uap: String,
    val kapasitas: String,
    val beban: String,
    val keterangan: String,
    val jam_jalan_hari_ini: String,
    val jumlah_jam_sd_hari_ini: String,
    val dari_awal_start: String,
    val catatan_kejadian_penting: String,
)