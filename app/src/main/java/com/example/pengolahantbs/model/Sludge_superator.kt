package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
class Sludge_superator (
    val id_Sludge_Superator: Int,
    val unit_no: String,
    val tanggal: String,
    val jam: String,
    val shift: String,
    val start_stop: String,
    val temperatur_Air: String,
    val temperature_Lumpur: String,
    val temperature_MKS: String,
    val kapasitas: String,
    val beban: String,
    val keterangan: String,
    val catatan_kejadian_penting: String
) : Parcelable {
    fun displayTanggal(): String = tanggal.ifEmpty { "-" }
}