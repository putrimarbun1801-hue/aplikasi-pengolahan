package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
class Oil_purifier(
    val id_Oil_purifier: Int,
    val unit_no: String,
    val tanggal: String,
    val jam: String,
    val shift: String,
    val start_stop: String,
    val temperatur_MKS: String,
    val temperatur_OilTank: String,
    val kapasitas: String,
    val beban: String,
    val keterangan: String,
    val catatan_kejadian_penting: String
) : Parcelable {
    fun displayTanggal(): String = tanggal.ifEmpty { "-" }
}