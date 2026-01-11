package com.example.pengolahantbs.datapengolahan

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Oil_purifier

class DetailOilPurifier : AppCompatActivity() {

    private var items: List<Oil_purifier> = emptyList()
    private var currentIndex = 0

    private lateinit var rowsContainer: LinearLayout
    private lateinit var tvTanggal: TextView
    private lateinit var tvUnit: TextView
    private lateinit var tvJamJalan: TextView
    private lateinit var tvJumlahJam: TextView
    private lateinit var tvDariAwalStart: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_oil_purifier)

        rowsContainer = findViewById(R.id.rowsContainer)
        tvTanggal = findViewById(R.id.tvTanggal)
        tvUnit = findViewById(R.id.tvUnit)
        tvJamJalan = findViewById(R.id.tvJamJalan)
        tvJumlahJam = findViewById(R.id.tvJumlahJam)
        tvDariAwalStart = findViewById(R.id.dariawalstart)

        val btnBack = findViewById<View>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        val arr = intent.getParcelableArrayListExtra<Oil_purifier>("items")
        items = arr ?: emptyList()

        if (items.isNotEmpty()) {
            updateDisplay()
        } else {
            tvTanggal.text = "-"
            tvJamJalan.text = "0 jam"
            tvJumlahJam.text = "0 jam"
            tvDariAwalStart.text = "0 jam"
        }
    }
    private fun generateJamList(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int): List<String> {
        val list = mutableListOf<String>()
        var hour = startHour
        var minute = startMinute

        while (true) {
            list.add(String.format("%02d:%02d", hour, minute))

            // Tambahkan 30 menit
            minute += 30
            if (minute >= 60) {
                minute = 0
                hour += 1
            }

            // Jika sudah sampai jam akhir → break
            if (hour == endHour && minute == endMinute) {
                list.add(String.format("%02d:%02d", hour, minute))
                break
            }

            // Lewat jam 23 → pindah ke 00
            if (hour == 24) hour = 0
        }

        return list
    }
    private fun hitungJamPerTanggal(
        items: List<Oil_purifier>,
        tanggalTarget: java.time.LocalDate
    ): Double {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")

        val dataTanggal = items.filter {
            java.time.LocalDate.parse(it.tanggal, formatter) == tanggalTarget
        }

        if (dataTanggal.size < 2) return 0.0

        val sorted = dataTanggal.sortedBy { it.jam }

        val (sh, sm) = sorted.first().jam.split(":").map { it.toInt() }
        val (eh, em) = sorted.last().jam.split(":").map { it.toInt() }

        val selisihMenit = (eh * 60 + em) - (sh * 60 + sm)
        return if (selisihMenit > 0) selisihMenit / 60.0 else 0.0
    }

    private fun hitungJamDenganHariKosong(items: List<Oil_purifier>): Double {
        val TAG = "HitungJam"

        if (items.isEmpty()) {
            Log.d(TAG, "Data kosong → total 0 jam")
            return 0.0
        }
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")

        val groupPerTanggal = items.groupBy {
            java.time.LocalDate.parse(it.tanggal, formatter)
        }

        var totalMenit = 0L

        Log.d(TAG, "===================================")
        Log.d(TAG, "Mulai hitung jam (${groupPerTanggal.size} tanggal)")

        for ((tanggal, listHarian) in groupPerTanggal) {

            Log.d(TAG, "-----------------------------------")
            Log.d(TAG, "Tanggal : $tanggal")
            Log.d(TAG, "Jumlah data : ${listHarian.size}")

            if (listHarian.size < 2) {
                Log.d(TAG, "Data kurang dari 2 → dilewati (0 jam)")
                continue
            }

            val sorted = listHarian.sortedBy { it.jam }

            val start = sorted.first().jam
            val end = sorted.last().jam

            val (sh, sm) = start.split(":").map { it.toInt() }
            val (eh, em) = end.split(":").map { it.toInt() }

            val startMenit = sh * 60 + sm
            val endMenit = eh * 60 + em

            val selisihMenit =
                if (endMenit >= startMenit) {
                    Log.d(TAG, "Normal (tidak lewat tengah malam)")
                    endMenit - startMenit
                } else {
                    Log.d(TAG, "Lewat tengah malam")
                    (24 * 60 - startMenit) + endMenit
                }

            Log.d(TAG, "Start : $start ($startMenit menit)")
            Log.d(TAG, "End   : $end ($endMenit menit)")
            Log.d(TAG, "Selisih menit : $selisihMenit")

            if (selisihMenit > 0) {
                totalMenit += selisihMenit
                Log.d(TAG, "Akumulasi total menit : $totalMenit")
            } else {
                Log.d(TAG, "Selisih <= 0 → tidak ditambahkan")
            }
        }

        val totalJam = totalMenit / 60.0

        Log.d(TAG, "===================================")
        Log.d(TAG, "TOTAL MENIT : $totalMenit")
        Log.d(TAG, "TOTAL JAM   : $totalJam")
        Log.d(TAG, "===================================")

        return totalJam
    }
    private fun updateDisplay() {
        val r = items[currentIndex]
        tvTanggal.text = r.displayTanggal()

        tvUnit.text = "Unit No. : ${r.unit_no}"

        rowsContainer.removeAllViews()

        val jamIList = generateJamList(6, 0, 17, 30)
        val jamIIList = generateJamList(18, 0, 5, 30)

        val total = minOf(jamIList.size, jamIIList.size)

//        val allJam = items.map { it.jam }
//        val firstDataJam = allJam.firstOrNull { jamIList.contains(it) }
//        val lastDataJam = allJam.lastOrNull { jamIIList.contains(it) }

        val sortedItems = items.sortedBy {
            val (h, m) = it.jam.split(":").map { it.toInt() }
            h * 60 + m
        }

        val firstDataJam = sortedItems.firstOrNull()?.jam
        val lastDataJam = sortedItems.lastOrNull()?.jam

        for (i in 0 until total) {
            val row = layoutInflater.inflate(R.layout.item_oil_purifier_row, rowsContainer, false)

            val jamI = jamIList[i]
            val jamII = jamIIList[i]

            row.findViewById<TextView>(R.id.tvJamI).text = jamI
            row.findViewById<TextView>(R.id.tvJamII).text = jamII

            val dataI = items.find { it.jam == jamI}

            if (dataI != null) {

                val startStopText = when (dataI.jam) {
                    firstDataJam -> "Start"
                    lastDataJam -> "Stop"
                    else -> "Lanjut"
                }

                row.findViewById<TextView>(R.id.tvStartStopI).text = startStopText
                row.findViewById<TextView>(R.id.tvTemperaturMKS).text = dataI.temperatur_MKS
                row.findViewById<TextView>(R.id.tvTemperaturOilTank).text = dataI.temperatur_OilTank
                row.findViewById<TextView>(R.id.tvKapasitas).text = dataI.kapasitas
                row.findViewById<TextView>(R.id.tvBebanI).text = dataI.beban
                row.findViewById<TextView>(R.id.tvKeterangan).text = dataI.keterangan
            }

            val dataII = items.find { it.jam == jamII}

            if (dataII != null) {

                val startStopText = when (dataII.jam) {
                    firstDataJam -> "Start"
                    lastDataJam -> "Stop"
                    else -> "Lanjut"
                }

                row.findViewById<TextView>(R.id.tvStartStopII).text = startStopText
                row.findViewById<TextView>(R.id.tvBebanII).text = dataII.beban
            }

            rowsContainer.addView(row)
        }
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")

        val tanggalHariIni =
            java.time.LocalDate.parse(r.tanggal, formatter)

        val jamHariIni = hitungJamPerTanggal(items, tanggalHariIni)

        val jamDariAwal = hitungJamDenganHariKosong(items)
        tvJamJalan.text = String.format("%.1f jam", jamHariIni)
        tvJumlahJam.text = String.format("%.1f jam", jamHariIni)
        tvDariAwalStart.text = String.format("%.1f jam", jamDariAwal)
    }
}