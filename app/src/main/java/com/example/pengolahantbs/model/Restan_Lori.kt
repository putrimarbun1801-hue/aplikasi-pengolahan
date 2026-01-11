package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Restan_Lori(
    val id_Restan_Lori: Int,
    val Tanggal: String,
    val Restan_Siang: String,
    val Restan_Asumsi_Siang: String,
    val Restan_Malam: String,
    val Restan_Asumsi_Malam: String,
    val Dalam_rebusan: String,
    val Belakang_rebusan: String,
    val Restan_rebusan: String
) : Parcelable {
    fun displayTanggal(): String = Tanggal.ifEmpty { "-" }
}
