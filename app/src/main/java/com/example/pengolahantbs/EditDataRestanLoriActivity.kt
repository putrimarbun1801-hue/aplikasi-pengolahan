package com.example.pengolahantbs

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import com.example.pengolahantbs.model.Restan_Lori
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditDataRestanLoriActivity : AppCompatActivity() {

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

    private lateinit var Restan_Lori: Restan_Lori

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_restan_lori)

        etTanggal = findViewById(R.id.etTanggal)
        etRestanSiang = findViewById(R.id.etRestanSiang)
        etRestanAsumsiSiang = findViewById(R.id.etRestanAsumsiSiang)
        etRestanMalam = findViewById(R.id.etRestanMalam)
        etRestanAsumsiMalam = findViewById(R.id.etRestanAsumsiMalam)
        etDalamrebusan = findViewById(R.id.etDalamrebusan)
        etBelakangrebusan = findViewById(R.id.etBelakangrebusan)
        etRestanrebusan = findViewById(R.id.etRestanrebusan)
        btnSimpanData = findViewById(R.id.btnSimpanData)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        Restan_Lori = intent.getParcelableExtra("restan_lori")!!
        isiForm(Restan_Lori)

        etTanggal.isFocusable = false
        etTanggal.isClickable = false

        btnSimpanData.text = "SIMPAN PERUBAHAN"
        btnSimpanData.setOnClickListener {
            updateData()
        }
    }

    private fun isiForm(data: Restan_Lori) {
        etTanggal.setText(data.Tanggal)
        etRestanSiang.setText(data.Restan_Siang)
        etRestanAsumsiSiang.setText(data.Restan_Asumsi_Siang)
        etRestanMalam.setText(data.Restan_Malam)
        etRestanAsumsiMalam.setText(data.Restan_Asumsi_Malam)
        etDalamrebusan.setText(data.Dalam_rebusan)
        etBelakangrebusan.setText(data.Belakang_rebusan)
        etRestanrebusan.setText(data.Restan_rebusan)
    }

    private fun updateData() {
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

        ApiClient.instance.updateRestanLori(
            Restan_Lori.id_Restan_Lori,
            tanggal,
            restansiang,
            restanasumsisiang,
            restanmalam,
            restanasumsimalam,
            dalamrebusan,
            belakangrebusan,
            restanrebusan
        ).enqueue(object : Callback<ResponseMessage> {
            override fun onResponse(
                call: Call<ResponseMessage>,
                response: Response<ResponseMessage>
            ) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "SIMPAN PERUBAHAN"

                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(
                        this@EditDataRestanLoriActivity,
                        "Data berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@EditDataRestanLoriActivity,
                        "Gagal update data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                btnSimpanData.isEnabled = true
                btnSimpanData.text = "SIMPAN PERUBAHAN"
                Toast.makeText(this@EditDataRestanLoriActivity, t.message, Toast.LENGTH_SHORT).show()
            }
        })
    }
}