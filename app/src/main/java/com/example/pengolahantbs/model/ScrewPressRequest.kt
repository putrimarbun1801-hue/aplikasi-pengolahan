package com.example.pengolahantbs.model

data class ScrewPressRequest (
        val unit_no: String,
        val tanggal: String,
        val jam: String,
        val start_stop: String,
        val temperatur_air: String,
        val kapasitas: String,
        val beban: String,
        val keterangan: String,
        val jam_jalan_hari_ini: String,
        val jumlah_jam_sd_hari_ini: String,
        val dari_awal_start: String,
        val catatan_kejadian_penting: String,
    )
