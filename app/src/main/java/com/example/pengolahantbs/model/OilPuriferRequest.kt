package com.example.pengolahantbs.model

class OilPuriferRequest (
    val unit_no: String,
    val tanggal: String,
    val jam: String,
    val start_stop: String,
    val temperaturMKS: String,
    val temperaturOilTank: String,
    val kapasitas: String,
    val beban: String,
    val keterangan: String,
    val jam_jalan_hari_ini: String,
    val jumlah_jam_sd_hari_ini: String,
    val dari_awal_start: String,
    val catatan_kejadian_penting: String,
)
