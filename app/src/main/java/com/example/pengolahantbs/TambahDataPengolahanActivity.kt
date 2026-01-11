package com.example.pengolahantbs

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahDataPengolahanActivity : AppCompatActivity() {
    private lateinit var etTanggal: EditText
    private lateinit var etTbsDiolah: EditText
    private lateinit var etRestan: EditText
    private lateinit var etKapasitasOlah: EditText
    private lateinit var btnSimpanData: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_pengolahan)

        etTanggal = findViewById(R.id.etTanggal)

        etTanggal.setOnClickListener {
        }

        setTodayDate()
        etTanggal.isFocusable = false
        etTanggal.isClickable = false


        etTanggal = findViewById(R.id.etTanggal)
        etTbsDiolah = findViewById(R.id.etTbsDiolah)
        etRestan = findViewById(R.id.etRestan)
        etKapasitasOlah = findViewById(R.id.etKapasitasOlah)
        btnSimpanData = findViewById(R.id.btnSimpanData)

    }
    private fun setTodayDate() {
        val today = Calendar.getInstance().time
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etTanggal.setText(format.format(today))
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                etTanggal.setText(format.format(selectedDate.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }
}