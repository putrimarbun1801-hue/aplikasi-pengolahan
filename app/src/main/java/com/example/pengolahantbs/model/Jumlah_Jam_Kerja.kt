package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Jumlah_Jam_Kerja(
    val id_Jumlah_Jam_Kerja: Int,
    val Tanggal: String,
    val Start: String,
    val Stop: String
) : Parcelable {
    fun displayTanggal(): String = Tanggal.ifEmpty { "-" }
}

