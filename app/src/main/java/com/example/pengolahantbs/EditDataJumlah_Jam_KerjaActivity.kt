package com.example.pengolahantbs

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Jumlah_Jam_Kerja
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class EditDataJumlah_Jam_KerjaActivity : AppCompatActivity() {

    private lateinit var etTanggal: EditText
    private lateinit var etStart: EditText
    private lateinit var etStop: EditText
    private lateinit var btnSimpanData: Button
    private lateinit var btnBack: ImageButton

    private lateinit var jumlahjamkerja: Jumlah_Jam_Kerja

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_jumlah_jam_kerja)

        etTanggal = findViewById(R.id.etTanggal)
        etStart = findViewById(R.id.etStart)
        etStop = findViewById(R.id.etStop)
        btnSimpanData = findViewById(R.id.btnSimpanData)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        jumlahjamkerja = intent.getParcelableExtra("jumlah_jam_kerja")!!
        isiForm(jumlahjamkerja)

        etTanggal.isFocusable = false
        etTanggal.isClickable = false

        etStart.setOnClickListener { showTimePicker(etStart) }
        etStop.setOnClickListener { showTimePicker(etStop) }

        btnSimpanData.text = "SIMPAN PERUBAHAN"
        btnSimpanData.setOnClickListener {
            updateData()
        }
    }

    private fun isiForm(data: Jumlah_Jam_Kerja) {
        etTanggal.setText(data.Tanggal)
        etStart.setText(data.Start)
        etStop.setText(data.Stop)
    }

    private fun showTimePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePicker = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                val time = String.format("%02d:%02d", selectedHour, selectedMinute)
                editText.setText(time)
            },
            hour,
            minute,
            true
        )
        timePicker.show()
    }

    private fun updateData() {
        val tanggal = etTanggal.text.toString()
        val start = etStart.text.toString()
        val stop = etStop.text.toString()

        if (tanggal.isEmpty() || start.isEmpty() || stop.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        btnSimpanData.isEnabled = false
        btnSimpanData.text = "Menyimpan..."

        ApiClient.instance.updateJumlahJamKerja(
            jumlahjamkerja.id_Jumlah_Jam_Kerja,
            tanggal,
            start,
            stop
        ).enqueue(object : Callback<ResponseMessage> {
            override fun onResponse(
                call: Call<ResponseMessage>,
                response: Response<ResponseMessage>
            ) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "SIMPAN PERUBAHAN"

                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(
                        this@EditDataJumlah_Jam_KerjaActivity,
                        "Data berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@EditDataJumlah_Jam_KerjaActivity,
                        "Gagal update data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "SIMPAN PERUBAHAN"
                Toast.makeText(this@EditDataJumlah_Jam_KerjaActivity, t.message, Toast.LENGTH_SHORT).show()
            }
        })
    }
}
