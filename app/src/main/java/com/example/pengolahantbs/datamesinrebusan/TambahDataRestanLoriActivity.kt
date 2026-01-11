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

class TambahDataRestanLoriActivity : AppCompatActivity() {

    private lateinit var etTanggal: EditText
    private lateinit var etRestanSiang: EditText
    private lateinit var etRestanAsumsiSiang: EditText
    private lateinit var etRestanMalam: EditText
    private lateinit var etRestanAsumsiMalam: EditText
    private lateinit var etDalamrebusan: EditText
    private lateinit var etBelakangrebusan: EditText
    private lateinit var etRestanrebusan: EditText
    private lateinit var btnSimpanData: Button
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_restan_dan_lori)

        etTanggal = findViewById(R.id.etTanggal)

        etTanggal.setOnClickListener {
        }

        setTodayDate()
        etTanggal.isFocusable = false
        etTanggal.isClickable = false

        etTanggal = findViewById(R.id.etTanggal)
        etRestanSiang = findViewById(R.id.etRestanSiang)
        etRestanAsumsiSiang = findViewById(R.id.etRestanAsumsiSiang)
        etRestanMalam = findViewById(R.id.etRestanMalam)
        etRestanAsumsiMalam = findViewById(R.id.etRestanAsumsiMalam)
        etDalamrebusan = findViewById(R.id.etDalamrebusan)
        etBelakangrebusan = findViewById(R.id.etBelakangrebusan)
        etRestanrebusan = findViewById(R.id.etRestanrebusan)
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

        private fun SimpanData() {
            val tanggal = etTanggal.text.toString()
            val restansiang = etRestanSiang.text.toString()
            val restanasumsisiang = etRestanAsumsiSiang.text.toString()
            val restanmalam = etRestanMalam.text.toString()
            val restanasumsimalam = etRestanAsumsiMalam.text.toString()
            val dalamrebusan = etDalamrebusan.text.toString()
            val belakangrebusan = etBelakangrebusan.text.toString()
            val restanrebusan = etRestanrebusan.text.toString()


            if (tanggal.isEmpty() || restansiang.isEmpty() || restanasumsisiang.isEmpty() || restanmalam.isEmpty() || restanasumsimalam.isEmpty() || dalamrebusan.isEmpty() || belakangrebusan.isEmpty()
                ||  restanrebusan.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
                return
            }
            btnSimpanData.isEnabled = false
            btnSimpanData.text = "Menyimpan..."

            ApiClient.instance.saveRestanLori(tanggal, restansiang, restanasumsisiang, restanmalam, restanasumsimalam, dalamrebusan, belakangrebusan, restanrebusan).enqueue(
                object : Callback<ResponseMessage> {
                    override fun onResponse(
                        call: Call<ResponseMessage>,
                        response: Response<ResponseMessage>
                    ) {
                        btnSimpanData.isEnabled = true
                        btnSimpanData.text = "Simpan Data"

                        if (response.isSuccessful) {
                            val body = response.body()
                            if (body?.status == "success") {
                                Toast.makeText(
                                    this@TambahDataRestanLoriActivity,
                                    body.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                                clearForm()
                                finish()
                            } else {
                                Toast.makeText(
                                    this@TambahDataRestanLoriActivity,
                                    body?.message ?: "Gagal menyimpan data",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@TambahDataRestanLoriActivity,
                                "Response gagal: ${response.code()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(p0: Call<ResponseMessage>, p1: Throwable) {
                        btnSimpanData.isEnabled = true
                        btnSimpanData.text = "Simpan Data"
                        Toast.makeText(
                            this@TambahDataRestanLoriActivity,
                            "Error: ${p1.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }

        private fun clearForm() {
            etTanggal.text.clear()
            etRestanSiang.text.clear()
            etRestanAsumsiSiang.text.clear()
            etRestanMalam.text.clear()
            etRestanAsumsiMalam.text.clear()
            etDalamrebusan.text.clear()
            etBelakangrebusan.text.clear()
            etRestanrebusan.text.clear()
        }
}