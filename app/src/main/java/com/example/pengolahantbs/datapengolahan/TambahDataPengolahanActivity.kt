package com.example.pengolahantbs.datapengolahan

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.JamKerjaResponse
import com.example.pengolahantbs.model.ResponseMessage
import com.example.pengolahantbs.model.TotalRestanResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahDataPengolahanActivity : AppCompatActivity() {
    private lateinit var etTanggal: EditText
    private lateinit var etTbsDiolah: EditText
    private lateinit var etRestan: EditText
    private lateinit var etKapasitasOlah: EditText
    private lateinit var btnSimpanData: Button
    private lateinit var btnBack: ImageButton

    private val totalTbs = 652870.0
    private var jamKerja = 0.0
    private var isFormatting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("RESTAN", "ACTIVITY DIBUKA")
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
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        etRestan.isEnabled = false
        etKapasitasOlah.isEnabled = false

        ambilTotalRestanLori(etTanggal.text.toString())
        ambilJamKerja(etTanggal.text.toString())

        pasangListenerTbsDiolah()

        btnSimpanData.setOnClickListener {
            simpanData()
        }
    }

    private fun setTodayDate() {
        val today = Calendar.getInstance().time
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etTanggal.setText(format.format(today))
    }

    private fun ambilTotalRestanLori(tanggal: String) {

        val totalTbs = 652870.0
        ApiClient.instance.getTotalRestanDiolah(tanggal)
            .enqueue(object : Callback<TotalRestanResponse> {

                override fun onResponse(
                    call: Call<TotalRestanResponse>,
                    response: Response<TotalRestanResponse>
                ) {
                    Log.d("RESTAN", "Response code: ${response.code()}")
                    Log.d("RESTAN", "Raw body: ${response.body()}")

                    if (response.isSuccessful && response.body()?.status == "success") {

                        val totalSemua = response.body()?.total_restan_diolah ?: 0.0
                        val totalRebusanDiolah = response.body()?.total_diolah ?: 0.0

                        val totalRebusan = totalRebusanDiolah * 2.5

                        val tbsDiolah = hitungTbsDiolah(
                            totalTbs,
                            totalSemua,
                            totalRebusan
                        )

//                        etTbsDiolah.setText(formatRibuan(tbsDiolah))
                        etTbsDiolah.setText(tbsDiolah.toInt().toString())
                        hitungRestanDariInput()
                    }
                }

                override fun onFailure(call: Call<TotalRestanResponse>, t: Throwable) {
                    Log.e("RESTAN", "ERROR", t)
                }
            })
    }

    private fun ambilJamKerja(tanggal: String) {
        ApiClient.instance.getJamKerja(tanggal)
            .enqueue(object : Callback<JamKerjaResponse> {

                override fun onResponse(
                    call: Call<JamKerjaResponse>,
                    response: Response<JamKerjaResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        jamKerja = response.body()?.total_jam ?: 0.0
                        hitungKapasitasOlah()
                    }
                }

                override fun onFailure(call: Call<JamKerjaResponse>, t: Throwable) {
                    Log.e("JAM", "ERROR", t)
                }
            })
    }

    private fun pasangListenerTbsDiolah() {
        etTbsDiolah.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
//                if (isFormatting) return
//                isFormatting = true
//
//                val value = parseRibuan(s.toString())
//                if (value > 0) {
//                    etTbsDiolah.setText(formatRibuan(value))
//                    etTbsDiolah.setSelection(etTbsDiolah.text.length)
//                }
//
//                isFormatting = false
                hitungRestanDariInput()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun hitungRestanDariInput() {
//        val tbsDiolah = parseRibuan(etTbsDiolah.text.toString())
        val tbsDiolah = etTbsDiolah.text.toString().toDoubleOrNull() ?: return
        if (tbsDiolah > totalTbs) {
            Toast.makeText(
                this,
                "TBS Diolah melebihi Total TBS",
                Toast.LENGTH_SHORT
            ).show()
        }

        val restan = (totalTbs - tbsDiolah).coerceAtLeast(0.0)
//        etRestan.setText(formatRibuan(restan))
        etRestan.setText(restan.toInt().toString())
        hitungKapasitasOlah()
    }

    private fun hitungKapasitasOlah() {
//        val tbsDiolah = parseRibuan(etTbsDiolah.text.toString())
        val tbsDiolah = etTbsDiolah.text.toString().toDoubleOrNull() ?: return
        if (jamKerja <= 0) return
        etTbsDiolah.text.toString().toDoubleOrNull() ?: return
        val kapasitas = tbsDiolah / jamKerja
        etKapasitasOlah.setText(
            String.format(Locale.getDefault(), "%.2f", kapasitas)
        )
    }

    private fun hitungTbsDiolah(
        totalTbs: Double,
        totalSemua: Double,
        totalRebusan: Double
    ): Double {
        if (totalSemua == 0.0) return 0.0
        return (totalTbs / totalSemua) * totalRebusan
    }

    private fun formatRibuan(value: Double): String {
        val symbols = DecimalFormatSymbols(Locale.getDefault()).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val formatter = DecimalFormat("#,###", symbols)
        return formatter.format(value)
    }

    private fun parseRibuan(text: String): Double {
        return text.replace(".", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    }

    private fun simpanData() {
        val tanggal = etTanggal.text.toString()
        val tbsDiolah = etTbsDiolah.text.toString()
        val restan = etRestan.text.toString()
//        val tbsDiolah = parseRibuan(etTbsDiolah.text.toString()).toInt().toString()
//        val restan = parseRibuan(etRestan.text.toString()).toInt().toString()
        val kapasitasOlah = etKapasitasOlah.text.toString()

        if (tanggal.isEmpty() || tbsDiolah.isEmpty() || restan.isEmpty() || kapasitasOlah.isEmpty()) {
            Toast.makeText(this, "Data belum lengkap", Toast.LENGTH_SHORT).show()
            return
        }

        if (jamKerja <= 0) {
            Toast.makeText(this, "Jam kerja belum tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        btnSimpanData.isEnabled = false
        btnSimpanData.text = "Menyimpan..."

        ApiClient.instance.savePengolahan(
            tanggal,
            tbsDiolah,
            restan,
            kapasitasOlah
        ).enqueue(object : Callback<ResponseMessage> {

            override fun onResponse(
                call: Call<ResponseMessage>,
                response: Response<ResponseMessage>
            ) {

                btnSimpanData.isEnabled = true
                btnSimpanData.text = "Simpan Data"

                if (!response.isSuccessful || response.body() == null) {
                    Toast.makeText(
                        this@TambahDataPengolahanActivity,
                        "Gagal menyimpan data",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val body = response.body()!!

                if (body.status == "success") {
                    Toast.makeText(
                        this@TambahDataPengolahanActivity,
                        response.body()?.message ?: "Berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish() // kembali ke list
                } else {
                    Toast.makeText(
                        this@TambahDataPengolahanActivity,
                        body.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "Simpan Data"

                Log.e("SIMPAN", "ERROR", t)

                Toast.makeText(
                    this@TambahDataPengolahanActivity,
                    "Koneksi gagal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}