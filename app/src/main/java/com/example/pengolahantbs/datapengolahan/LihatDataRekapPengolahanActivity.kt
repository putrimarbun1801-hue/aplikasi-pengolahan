package com.example.pengolahantbs.datapengolahan

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.FrameLayout
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.RekapPengolahan
import com.example.pengolahantbs.model.RekapPengolahanResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class LihatDataRekapPengolahanActivity : AppCompatActivity() {

    private lateinit var spBulan: Spinner
    private lateinit var spTahun: Spinner
    private lateinit var btnFilter: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filter_rekap)

        initView()
        setupSpinner()
        setupAction()
    }

    private fun initView() {
        spBulan = findViewById(R.id.spBulan)
        spTahun = findViewById(R.id.spTahun)
        btnFilter = findViewById(R.id.btnFilter)
    }

    private fun setupSpinner() {
        // ===== BULAN =====
        val bulanList = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )

        val bulanAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            bulanList
        )
        spBulan.adapter = bulanAdapter

        // ===== TAHUN =====
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val tahunList = (currentYear - 5..currentYear + 1).map { it.toString() }

        val tahunAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            tahunList
        )
        spTahun.adapter = tahunAdapter

        // ===== DEFAULT BULAN & TAHUN SEKARANG =====
        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        spBulan.setSelection(currentMonth)
        spTahun.setSelection(tahunList.indexOf(currentYear.toString()))
    }

    private fun setupAction() {
        btnFilter.setOnClickListener {
            val bulanNama = spBulan.selectedItem.toString()
            val tahun = spTahun.selectedItem.toString()

            loadDetail(bulanNama, tahun)
        }
    }

    /**
     * Inflate tabel + panggil API
     */
    private fun loadDetail(bulanNama: String, tahun: String) {

        val bulanAngka = (spBulan.selectedItemPosition + 1)
            .toString().padStart(2, '0')

        val container = findViewById<FrameLayout>(R.id.containerDetail)
        container.removeAllViews()

        val view = LayoutInflater.from(this)
            .inflate(R.layout.rekap_pengolahan, container, false)

        val tvJudul = view.findViewById<TextView>(R.id.tvJudul)
        tvJudul.text =
            "REKAPITULASI PENERIMAAN DAN PENGOLAHAN T.B.S\nBulan : $bulanNama $tahun"

        container.addView(view)

        // ===== PANGGIL API =====
        ApiClient.instance.getRekapPengolahan(bulanAngka, tahun)
            .enqueue(object : Callback<RekapPengolahanResponse> {
                override fun onResponse(
                    call: Call<RekapPengolahanResponse>,
                    response: Response<RekapPengolahanResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == true) {
                        isiTabel(view, response.body()!!.data)
                    } else {
                        Toast.makeText(
                            this@LihatDataRekapPengolahanActivity,
                            "Data tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<RekapPengolahanResponse>, t: Throwable) {
                    Toast.makeText(
                        this@LihatDataRekapPengolahanActivity,
                        "Gagal memuat data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    /**
     * Mengisi baris tabel sesuai HEADER XML (16 kolom)
     */
    private fun isiTabel(view: View, data: List<RekapPengolahan>) {

        val table = view.findViewById<TableLayout>(R.id.tableData)

        data.forEach { item ->
            val row = TableRow(this)

            // 1. Tanggal
            row.addView(cell(item.Tanggal))

            // 2–3. TBS Sendiri (BELUM ADA)
            row.addView(cell("-"))
            row.addView(cell("-"))

            // 4–5. TBS Luar Beli (BELUM ADA)
            row.addView(cell("-"))
            row.addView(cell("-"))

            // 6–7. TBS Luar Titip (BELUM ADA)
            row.addView(cell("-"))
            row.addView(cell("-"))

            // 8–9. Total (BELUM ADA)
            row.addView(cell("-"))
            row.addView(cell("-"))

            // 10–11. TBS Diolah
            row.addView(cell(item.tbs_diolah_hari_ini))
            row.addView(cell(item.tbs_diolah_sd_hi))

            // 12. Restan
            row.addView(cell(item.restan))

            // 13–14. Jam Olah
            row.addView(cell(item.jam_olah_hari_ini))
            row.addView(cell(item.jam_olah_sd_hi))

            // 15–16. Kapasitas Olah
            row.addView(cell(item.kapasitas_olah_hari_ini))
            row.addView(cell(item.kapasitas_olah_sd_hi))

            table.addView(row)
        }
    }

    /**
     * Helper cell
     */
    private fun cell(value: Any): TextView {
        return TextView(this).apply {
            text = value.toString()
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 8)
            textSize = 12f

            if (value.toString() == "-") {
                setTextColor(Color.GRAY)
            }
        }
    }
}