package com.example.pengolahantbs.datapengolahan

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.JamKerjaResponse
import com.example.pengolahantbs.model.Pengolahan
import com.example.pengolahantbs.model.RestanLoriResponse
import java.text.NumberFormat
import java.util.Locale

class DetailDataPengolahanActivity : AppCompatActivity() {

    private lateinit var tvTanggal: TextView
    private lateinit var tvRestanCol3: TextView
    private lateinit var tvDiolahCol3: TextView
    private lateinit var tvDiolahCol4: TextView
    private lateinit var tvJamOlah2: TextView
    private lateinit var tvJamOlah4: TextView
    private lateinit var tvKapasitas2: TextView
    private lateinit var tvKapasitas4: TextView
    private lateinit var tvOlah2: TextView
    private lateinit var tvOlah4: TextView
    private lateinit var tvOlah6: TextView
    private lateinit var tvOlah8: TextView
    private lateinit var tvRes2: TextView
    private lateinit var tvRes4: TextView
    private lateinit var tvRes6: TextView
    private lateinit var tvRes8: TextView
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_data_pengolahan)

        btnBack = findViewById(R.id.btnBack)
        tvTanggal = findViewById(R.id.tvTanggal)
        tvRestanCol3 = findViewById(R.id.restanCol3)
        tvDiolahCol3 = findViewById(R.id.diolahCol3)
        tvDiolahCol4 = findViewById(R.id.diolahCol4)
        tvJamOlah2 = findViewById(R.id.jamOlah2)
        tvJamOlah4 = findViewById(R.id.jamOlah4)
        tvKapasitas2 = findViewById(R.id.kapasitas2)
        tvKapasitas4 = findViewById(R.id.kapasitas4)
        tvOlah2 = findViewById(R.id.olah2)
        tvOlah4 = findViewById(R.id.olah4)
        tvOlah6 = findViewById(R.id.olah6)
        tvOlah8 = findViewById(R.id.olah8)
        tvRes2 = findViewById(R.id.res2)
        tvRes4 = findViewById(R.id.res4)
        tvRes6 = findViewById(R.id.res6)
        tvRes8 = findViewById(R.id.res8)

        btnBack.setOnClickListener {
            finish()
        }

        val data = intent.getParcelableExtra<Pengolahan>("data_pengolahan")
        Log.d("DetailDataPengolahanActivity", "Data: $data")
        data?.let { bindData(it) }
    }

    private fun bindData(data: Pengolahan) {
        tvTanggal.text = data.displayTanggal()
        tvRestanCol3.text = formatAngka(data.Restan)
        tvDiolahCol3.text = formatAngka(data.TBS_Diolah)
        tvDiolahCol4.text = formatAngka(data.TBS_Diolah)
        tvKapasitas2.text = data.Kapasitas_Olah
        tvKapasitas4.text = data.Kapasitas_Olah

        fetchJamOlah(data.displayTanggal())
        fetchRestanLori(data.displayTanggal())
    }

    private fun formatAngka(nilai: Any?): String {
        if (nilai == null) return "0"

        val number = when (nilai) {
            is Int -> nilai.toDouble()
            is Long -> nilai.toDouble()
            is Float -> nilai.toDouble()
            is Double -> nilai
            is String -> nilai.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }

        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        formatter.maximumFractionDigits = 0
        return formatter.format(number)
    }

    private fun fetchJamOlah(tanggal: String) {

        ApiClient.instance.getJamKerja(tanggal)
            .enqueue(object : retrofit2.Callback<JamKerjaResponse> {

                override fun onResponse(
                    call: retrofit2.Call<JamKerjaResponse>,
                    response: retrofit2.Response<JamKerjaResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {

                        val totalJam = response.body()?.total_jam ?: 0.0

                        tvJamOlah2.text = formatJam(totalJam)
                        tvJamOlah4.text = formatJam(totalJam)

                    } else {
                        tvJamOlah2.text = "-"
                        tvJamOlah4.text = "-"
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<JamKerjaResponse>,
                    t: Throwable
                ) {
                    tvJamOlah2.text = "-"
                    tvJamOlah4.text = "-"
                }
            })
    }

    private fun formatJam(jam: Double): String {
        return if (jam % 1 == 0.0) {
            jam.toInt().toString()
        } else {
            String.format(Locale("id", "ID"), "%.2f", jam)
        }
    }

    private fun toInt(value: String?): Int {
        return value
            ?.replace(".", "")   // hilangkan pemisah ribuan
            ?.toIntOrNull()
            ?: 0
    }

    private fun fetchRestanLori(tanggal: String) {

        ApiClient.instance.getRestanLori(tanggal)
            .enqueue(object : retrofit2.Callback<RestanLoriResponse> {

                override fun onResponse(
                    call: retrofit2.Call<RestanLoriResponse>,
                    response: retrofit2.Response<RestanLoriResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {

                        val data = response.body()!!

                        val totalDiolah1 = toInt(data.restan_siang)
                        val totalDiolah2 = toInt(data.restan_malam)
                        val totalDiolah6 = totalDiolah1 + totalDiolah2
                        // DIOLAH
                        tvOlah2.text = formatAngka(data.restan_siang)
                        tvOlah4.text = formatAngka(data.restan_malam)
                        tvOlah6.text = formatAngka(totalDiolah6)
                        tvOlah8.text = formatAngka(data.total_restan)


                        val restan1 = toInt(data.restan_siang)
                        val restan2 = toInt(data.restan_malam)
                        val restan3 = toInt(data.restan_rebusan)
                        val restan6 = restan1 + restan2 + restan3
                        // RESTAN
                        tvRes2.text = formatAngka(data.restan_rebusan)
                        tvRes4.text = formatAngka(data.restan_siang)
                        tvRes6.text = formatAngka(data.restan_malam)
                        tvRes8.text = formatAngka(restan6)


                    } else {
                        setRestanKosong()
                    }
                }

                override fun onFailure(call: retrofit2.Call<RestanLoriResponse>, t: Throwable) {
                    setRestanKosong()
                }
            })
    }

    private fun setRestanKosong() {
        tvOlah2.text = "-"
        tvOlah4.text = "-"
        tvOlah6.text = "-"
        tvOlah8.text = "-"

        tvRes2.text = "-"
        tvRes4.text = "-"
        tvRes6.text = "-"
        tvRes8.text = "-"
    }
}