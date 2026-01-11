package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Digester(
    val id_digester: Int,
    val unit_no: String,
    val tanggal: String,
    val jam: String,
    val shift: String,
    val start_stop: String,
    val tekanan_uap: String,
    val temperatur_mesin: String,
    val beban: String,
    val keterangan: String,
    val catatan_kejadian_penting: String
) : Parcelable {
    fun displayTanggal(): String = tanggal.ifEmpty { "-" }
}