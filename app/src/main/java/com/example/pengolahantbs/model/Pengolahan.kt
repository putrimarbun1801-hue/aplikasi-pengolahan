package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Pengolahan(
    val id_pengolahan : Int,
    val Tanggal: String,
    val TBS_Diolah: String,
    val Restan: String,
    val Kapasitas_Olah: String
) : Parcelable {
    fun displayTanggal(): String = Tanggal.ifEmpty { "-" }
}
