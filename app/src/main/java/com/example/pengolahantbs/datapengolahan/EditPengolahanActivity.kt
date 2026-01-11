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
import com.example.pengolahantbs.model.Pengolahan
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class EditPengolahanActivity : AppCompatActivity() {
    private lateinit var etTanggal: EditText
    private lateinit var etTbsDiolah: EditText
    private lateinit var etRestan: EditText
    private lateinit var etKapasitasOlah: EditText
    private lateinit var btnSimpanData: Button
    private lateinit var btnBack: ImageButton

    private val totalTbs = 652870.0
    private var jamKerja = 0.0
    private var isFormatting = false

    private lateinit var data: Pengolahan
    private val TAG = "EDIT_PENGOLAHAN"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_pengolahan)

        Log.d(TAG, "EditPengolahanActivity dibuka")

        etTanggal = findViewById(R.id.etTanggal)
        etTbsDiolah = findViewById(R.id.etTbsDiolah)
        etRestan = findViewById(R.id.etRestan)
        etKapasitasOlah = findViewById(R.id.etKapasitasOlah)
        btnSimpanData = findViewById(R.id.btnSimpanData)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        data = intent.getParcelableExtra("data_pengolahan")
            ?: run {
                Log.e(TAG, "DATA PENGOLAHAN NULL dari intent")
                Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

        Log.d(TAG, "DATA DITERIMA: $data")

        etTanggal.setText(data.Tanggal)
        etTanggal.isEnabled = false

        etTbsDiolah.setText(data.TBS_Diolah?.toInt()?.toString() ?: "")
        etRestan.setText(data.Restan?.toInt()?.toString() ?: "")
        etKapasitasOlah.setText(data.Kapasitas_Olah)

        etRestan.isEnabled = false
        etKapasitasOlah.isEnabled = false

        Log.d(TAG, "AMBIL JAM KERJA TANGGAL: ${data.Tanggal}")
        ambilJamKerja(data.Tanggal)

        pasangListenerTbsDiolah()

        btnSimpanData.setOnClickListener {
            updateData()
        }
    }

    private fun ambilJamKerja(tanggal: String) {
        Log.d(TAG, "REQUEST JAM KERJA: $tanggal")

        ApiClient.instance.getJamKerja(tanggal)
            .enqueue(object : Callback<JamKerjaResponse> {

                override fun onResponse(
                    call: Call<JamKerjaResponse>,
                    response: Response<JamKerjaResponse>
                ) {
                    Log.d(TAG, "RESPONSE CODE JAM: ${response.code()}")
                    Log.d(TAG, "BODY JAM: ${response.body()}")

                    if (response.isSuccessful && response.body()?.status == "success") {
                        jamKerja = response.body()?.total_jam ?: 0.0
                        Log.d(TAG, "JAM KERJA = $jamKerja")
                        hitungKapasitasOlah()
                    } else {
                        Log.e(TAG, "GAGAL AMBIL JAM KERJA")
                    }
                }

                override fun onFailure(call: Call<JamKerjaResponse>, t: Throwable) {
                    Log.e(TAG, "ERROR JAM KERJA", t)
                }
            })
    }

    private fun pasangListenerTbsDiolah() {
        etTbsDiolah.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                Log.d(TAG, "INPUT TBS: ${s.toString()}")
                hitungRestanDariInput()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun hitungRestanDariInput() {
        val tbsText = etTbsDiolah.text.toString()
        val tbsDiolah = tbsText.toDoubleOrNull()

        if (tbsDiolah == null) {
            Log.e(TAG, "FORMAT TBS SALAH: $tbsText")
            return
        }

        Log.d(TAG, "HITUNG RESTAN | TBS: $tbsDiolah")

        if (tbsDiolah > totalTbs) {
            Toast.makeText(this, "TBS Diolah melebihi Total TBS", Toast.LENGTH_SHORT).show()
        }

        val restan = (totalTbs - tbsDiolah).coerceAtLeast(0.0)
        etRestan.setText(restan.toInt().toString())

        hitungKapasitasOlah()
    }

    private fun hitungKapasitasOlah() {
        val tbsDiolah = etTbsDiolah.text.toString().toDoubleOrNull() ?: return

        if (jamKerja <= 0) {
            Log.e(TAG, "JAM KERJA 0 / BELUM ADA")
            return
        }

        val kapasitas = tbsDiolah / jamKerja
        Log.d(TAG, "KAPASITAS OLAH: $kapasitas")

        etKapasitasOlah.setText(
            String.format(Locale.getDefault(), "%.2f", kapasitas)
        )
    }

    private fun updateData() {
        val tbsDiolah = etTbsDiolah.text.toString().trim()
        val restan = etRestan.text.toString().trim()
        val kapasitas = etKapasitasOlah.text.toString().trim()

        if (tbsDiolah.isEmpty() || restan.isEmpty() || kapasitas.isEmpty()) {
            Toast.makeText(this, "Data belum lengkap", Toast.LENGTH_SHORT).show()
            return
        }

        if (jamKerja <= 0) {
            Toast.makeText(this, "Jam kerja belum tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, """
        UPDATE DATA
        ID        : ${data.id_pengolahan}
        TBS       : $tbsDiolah
        Restan    : $restan
        Kapasitas : $kapasitas
    """.trimIndent())

        btnSimpanData.isEnabled = false
        btnSimpanData.text = "Menyimpan..."

        ApiClient.instance.updatePengolahan(
            data.id_pengolahan,
            tbsDiolah,
            restan,
            kapasitas
        ).enqueue(object : Callback<com.example.pengolahantbs.model.ResponseMessage> {

            override fun onResponse(
                call: Call<com.example.pengolahantbs.model.ResponseMessage>,
                response: Response<com.example.pengolahantbs.model.ResponseMessage>
            ) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "Simpan Data"

                if (!response.isSuccessful || response.body() == null) {
                    Toast.makeText(
                        this@EditPengolahanActivity,
                        "Gagal update data",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val body = response.body()!!

                if (body.status == "success") {
                    Toast.makeText(
                        this@EditPengolahanActivity,
                        body.message,
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@EditPengolahanActivity,
                        body.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<com.example.pengolahantbs.model.ResponseMessage>,
                t: Throwable
            ) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "Simpan Data"

                Log.e(TAG, "ERROR UPDATE", t)

                Toast.makeText(
                    this@EditPengolahanActivity,
                    "Koneksi gagal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}