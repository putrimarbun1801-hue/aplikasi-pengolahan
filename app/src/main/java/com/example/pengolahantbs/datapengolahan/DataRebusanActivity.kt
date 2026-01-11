package com.example.pengolahantbs.datapengolahan

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.pengolahantbs.R
import com.example.pengolahantbs.adapter.RebusanSectionAdapter
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.GetAllRebusanResponse
import com.example.pengolahantbs.model.Rebusan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class DataRebusanActivity : AppCompatActivity() {

    private val TAG = "DataRebusanActivity"

    private lateinit var btnBack: ImageButton
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnAwalTanggal: Button
    private lateinit var btnAkhirTanggal: Button
    private lateinit var btnTerapkanFilter: Button

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerRebusan: RecyclerView
    private lateinit var sectionAdapter: RebusanSectionAdapter

    // Formats to try for incoming API tanggal
    private val parseFormats = listOf(
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    )

    // key format for grouping and display format
    private val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val sdfDisplay = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    private var startCalendar: Calendar? = null
    private var endCalendar: Calendar? = null

    // Simpan grouped data untuk dikirim ke detail
    private val groupedData = mutableMapOf<String, List<Rebusan>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.datarebunsan_pengolahan)

        initViews()
        setupRecyclerView()
        updateDisplayedRange()

        btnBack.setOnClickListener { finish() }

        btnAwalTanggal.setOnClickListener { openDatePicker(isStart = true) }
        btnAkhirTanggal.setOnClickListener { openDatePicker(isStart = false) }

        btnTerapkanFilter.setOnClickListener { fetchAndFilterLocally() }

        swipeRefresh.setOnRefreshListener {
            fetchAndFilterLocally()
        }
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnAwalTanggal = findViewById(R.id.btnStartDate)
        btnAkhirTanggal = findViewById(R.id.btnEndDate)
        btnTerapkanFilter = findViewById(R.id.btnApplyFilter)

        swipeRefresh = findViewById(R.id.swipeRefresh)
        recyclerRebusan = findViewById(R.id.recyclerRebusan)
    }

    private fun setupRecyclerView() {
        sectionAdapter = RebusanSectionAdapter { dateIso ->
            val list = groupedData[dateIso] ?: emptyList()
            val intent = android.content.Intent(this@DataRebusanActivity, DetailRebusanActivity::class.java)
            intent.putParcelableArrayListExtra("items", ArrayList(list))
            intent.putExtra("dateIso", dateIso)
            startActivity(intent)
        }
        recyclerRebusan.layoutManager = LinearLayoutManager(this)
        recyclerRebusan.adapter = sectionAdapter
    }

    private fun openDatePicker(isStart: Boolean) {
        val cal = Calendar.getInstance()
        val useCal = if (isStart) startCalendar ?: cal else endCalendar ?: cal

        val listener = DatePickerDialog.OnDateSetListener { _, y, m, d ->
            val c = Calendar.getInstance()
            c.set(y, m, d, 0, 0, 0)
            c.set(Calendar.MILLISECOND, 0)
            if (isStart) startCalendar = c else endCalendar = c
            updateDisplayedRange()
        }

        DatePickerDialog(
            this,
            listener,
            useCal.get(Calendar.YEAR),
            useCal.get(Calendar.MONTH),
            useCal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDisplayedRange() {
        val start = startCalendar?.let { sdfDisplay.format(it.time) } ?: "-"
        val end = endCalendar?.let { sdfDisplay.format(it.time) } ?: "-"
        tvSelectedDate.text = "Tanggal Terpilih: $start - $end"

        btnAwalTanggal.text = startCalendar?.let { sdfDisplay.format(it.time) } ?: "Tanggal Awal"
        btnAkhirTanggal.text = endCalendar?.let { sdfDisplay.format(it.time) } ?: "Tanggal Akhir"
    }

    private fun fetchAndFilterLocally() {
        if (startCalendar == null && endCalendar == null) {
            Toast.makeText(this, "Pilih rentang tanggal terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val startMillis = startCalendar?.timeInMillis ?: Long.MIN_VALUE
        val endMillis = endCalendar?.let {
            val e = it.clone() as Calendar
            e.set(Calendar.HOUR_OF_DAY, 23)
            e.set(Calendar.MINUTE, 59)
            e.set(Calendar.SECOND, 59)
            e.set(Calendar.MILLISECOND, 999)
            e.timeInMillis
        } ?: Long.MAX_VALUE

        if (startCalendar != null && endCalendar != null && startMillis > endMillis) {
            Toast.makeText(this, "Tanggal awal tidak boleh setelah tanggal akhir", Toast.LENGTH_SHORT).show()
            return
        }

        swipeRefresh.isRefreshing = true
        Log.d(TAG, "Fetching all rebusan from API... startMillis=$startMillis endMillis=$endMillis")

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.instance
                val response: GetAllRebusanResponse = api.getAllRebusan()
                Log.d(TAG, "API response received: success=${response.success} total=${response.data.size}")

                if (response.success) {
                    val allRebusan = response.data

                    // groupedMap: key(normalized date) -> list of Pair(Rebusan, timestamp)
                    val groupedMap = mutableMapOf<String, MutableList<Pair<Rebusan, Long>>>()
                    var parseFailures = 0

                    for (r in allRebusan) {
                        Log.d(TAG, "Processing item id=${r.id} tanggal='${r.tanggal}' jam='${r.jam}'")
                        val t = r.tanggal
                        if (t == "0000-00-00" || t.isBlank()) {
                            Log.d(TAG, " - skipping no-date item id=${r.id}")
                            continue
                        }

                        val date = parseDateFromApi(t)
                        if (date == null) {
                            Log.e(TAG, " - failed to parse tanggal for id=${r.id} tanggal='${r.tanggal}'")
                            parseFailures++
                            continue
                        }

                        val timeOffset = parseTimeToMillis(r.jam)
                        val timestamp = date.time + timeOffset
                        Log.d(TAG, " - parsed date=${date} timestamp=$timestamp (offset=$timeOffset)")

                        if (timestamp < startMillis || timestamp > endMillis) {
                            Log.d(TAG, " - out of range (skipped) id=${r.id}")
                            continue
                        }

                        val key = sdfKey.format(date)
                        val list = groupedMap.getOrPut(key) { mutableListOf() }
                        list.add(Pair(r, timestamp))
                    }

                    Log.d(TAG, "Parsing finished. groups=${groupedMap.size} parseFailures=$parseFailures")

                    // Simpan groupedData untuk dikirim ke detail
                    val simpleGrouped = mutableMapOf<String, List<Rebusan>>()
                    for ((key, listPairs) in groupedMap) {
                        val rebusanList = listPairs.sortedBy { it.second }.map { it.first }
                        simpleGrouped[key] = rebusanList
                    }
                    groupedData.clear()
                    groupedData.putAll(simpleGrouped)

                    // Buat list header untuk adapter
                    val sortedKeys = groupedMap.keys.mapNotNull { key ->
                        try {
                            val d = sdfKey.parse(key)
                            Pair(key, d)
                        } catch (ex: Exception) {
                            null
                        }
                    }.sortedBy { it.second }.map { it.first }

                    val headerList = sortedKeys.map { RebusanSectionAdapter.Header(it) }

                    withContext(Dispatchers.Main) {
                        swipeRefresh.isRefreshing = false
                        if (headerList.isEmpty()) {
                            Toast.makeText(this@DataRebusanActivity, "Tidak ada data untuk rentang tanggal tersebut", Toast.LENGTH_SHORT).show()
                        }
                        Log.d(TAG, "Updating adapter with ${headerList.size} headers")
                        sectionAdapter.updateData(headerList)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        swipeRefresh.isRefreshing = false
                        Toast.makeText(this@DataRebusanActivity, "Gagal mengambil data dari server", Toast.LENGTH_LONG).show()
                        Log.e(TAG, "API responded success=false")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    swipeRefresh.isRefreshing = false
                    Toast.makeText(this@DataRebusanActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    Log.e(TAG, "Exception fetching data", e)
                }
            }
        }
    }

    private fun parseDateFromApi(dateStr: String): Date? {
        for (fmt in parseFormats) {
            try {
                fmt.isLenient = false
                return fmt.parse(dateStr)
            } catch (e: ParseException) {
                // try next
            } catch (e: Exception) {
                // ignore
            }
        }
        return null
    }

    private fun parseTimeToMillis(timeStr: String?): Long {
        if (timeStr.isNullOrBlank()) return 0L
        try {
            val parts = timeStr.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val s = parts.getOrNull(2)?.toIntOrNull() ?: 0
            return (h * 3600 + m * 60 + s) * 1000L
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse jam='$timeStr'", e)
            return 0L
        }
    }
}