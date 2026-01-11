package com.example.pengolahantbs.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Rebusan (
    val id: Int,
    val tanggal: String,
    val jam: String,
    val file_name: String?,
    val image_url: String?
) : Parcelable {
    fun displayTanggal(): String = if (tanggal == "0000-00-00" || tanggal.isBlank()) "-" else tanggal
    fun displayJam(): String = if (jam.isBlank()) "-" else jam
}