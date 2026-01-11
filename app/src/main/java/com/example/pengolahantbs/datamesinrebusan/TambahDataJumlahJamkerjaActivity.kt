package com.example.pengolahantbs.datamesinrebusan

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahDataJumlahJamkerjaActivity : AppCompatActivity() {
    private lateinit var etTanggal: EditText
    private lateinit var etStart: EditText
    private lateinit var etStop: EditText
    private lateinit var btnSimpanData: Button
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_jumlah_jam_kerja)

        etTanggal = findViewById(R.id.etTanggal)

        etTanggal.setOnClickListener {
        }

        setTodayDate()
        etTanggal.isFocusable = false
        etTanggal.isClickable = false

        etStart = findViewById(R.id.etStart)
        etStart.setOnClickListener{
            showTimePicker(etStart)
        }
        etStop = findViewById(R.id.etStop)
        etStop.setOnClickListener{
            showTimePicker(etStop)
        }

        btnSimpanData = findViewById(R.id.btnSimpanData)

        btnSimpanData.setOnClickListener {
            SimpanData()
        }

        btnBack = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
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

    private fun setTodayDate() {
        val today = Calendar.getInstance().time
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etTanggal.setText(format.format(today))
    }

        private fun showTimePicker(editText: EditText) {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePicker = android.app.TimePickerDialog(
                this,
                { _, selectedHour, selectedMinute ->
                    val time = String.format("%02d:%02d", selectedHour, selectedMinute)
                    editText.setText(time)
                },
                hour,
                minute,
                true // true = format 24 jam
            )
            timePicker.show()
        }

        private fun SimpanData() {
            val tanggal = etTanggal.text.toString()
            val start = etStart.text.toString()
            val stop = etStop.text.toString()

            if (tanggal.isEmpty() || start.isEmpty() || stop.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
                return
            }

            btnSimpanData.isEnabled = false
            btnSimpanData.text = "Menyimpan..."

            ApiClient.instance.saveJumlahJamkerja(tanggal, start, stop)
                .enqueue(object : Callback<ResponseMessage> {
                    override fun onResponse(
                        call: Call<ResponseMessage>,
                        response: Response<ResponseMessage>
                    ) {
                        btnSimpanData.isEnabled = true
                        btnSimpanData.text = "Simpan Data"

                        if (response.isSuccessful && response.body()?.status == "success") {
                            Toast.makeText(
                                this@TambahDataJumlahJamkerjaActivity,
                                "Data berhasil disimpan",
                                Toast.LENGTH_SHORT
                            ).show()
                            clearForm()
                            finish()
                        } else {
                            Toast.makeText(
                                this@TambahDataJumlahJamkerjaActivity,
                                "Gagal menyimpan data",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                        btnSimpanData.isEnabled = true
                        btnSimpanData.text = "Simpan Data"
                        Toast.makeText(
                            this@TambahDataJumlahJamkerjaActivity,
                            "Error: ${t.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        }

        private fun clearForm() {
            etTanggal.text.clear()
            etStart.text.clear()
            etStop.text.clear()
        }
}
