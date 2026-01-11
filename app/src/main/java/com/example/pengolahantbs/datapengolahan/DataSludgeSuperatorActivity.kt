package com.example.pengolahantbs.datapengolahan

import android.app.DatePickerDialog
import android.content.Intent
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
import com.example.pengolahantbs.adapter.SludgeSuperatorSectionAdapter
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.GetAllSludgesuperatorResponse
import com.example.pengolahantbs.model.Sludge_superator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DataSludgeSuperatorActivity : AppCompatActivity() {
    private val TAG = "DataSludgeSuperatorActivity"

    private lateinit var btnBack: ImageButton
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnAwalTanggal: Button
    private lateinit var btnAkhirTanggal: Button
    private lateinit var btnTerapkanFilter: Button

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerSludge_Superator: RecyclerView
    private lateinit var sectionAdapter: SludgeSuperatorSectionAdapter

    private val parseFormats = listOf(
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()), // your sample uses this
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    )

    private val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val sdfDisplay = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    private var startCalendar: Calendar? = null
    private var endCalendar: Calendar? = null

    private val groupedData = mutableMapOf<String, List<Sludge_superator>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.datasludgesuperator_pengolahan)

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
        recyclerSludge_Superator = findViewById(R.id.recyclerSludge_Superator)
    }

    private fun setupRecyclerView() {
        sectionAdapter = SludgeSuperatorSectionAdapter { dateIso ->

            // ambil SEMUA data sampai tanggal yang diklik
            val allUntilDate = groupedData
                .filterKeys { key -> key <= dateIso }   // yyyy-MM-dd aman untuk string compare
                .values
                .flatten()

            Log.d(TAG, "Open detail for $dateIso with ${allUntilDate.size} items")

            val intent = Intent(this@DataSludgeSuperatorActivity, DetailSludgeSuperator::class.java)
            intent.putParcelableArrayListExtra(
                "items",
                ArrayList(allUntilDate)
            )
            intent.putExtra("dateIso", dateIso)
            startActivity(intent)
        }
        recyclerSludge_Superator.layoutManager = LinearLayoutManager(this)
        recyclerSludge_Superator.adapter = sectionAdapter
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
                val response: GetAllSludgesuperatorResponse = api.getAllsludge_superator()
                Log.d(
                    TAG,
                    "API response received: success=${response.success} total=${response.data.size}"
                )

                if (response.success) {
                    val allSludgeSuperator = response.data

                    // groupedMap: key(normalized date) -> list of Pair(Digester, timestamp)
                    val groupedMap = mutableMapOf<String, MutableList<Pair<Sludge_superator, Long>>>()
                    var parseFailures = 0

                    for (r in allSludgeSuperator) {
                        Log.d(
                            TAG,
                            "Processing item id=${r.id_Sludge_Superator}' unit_no='${r.unit_no}'  " +
                                    "tanggal='${r.tanggal}' start_stop='${r.start_stop}' shift='${r.shift} jam='${r.jam}'tekanan_uap='${r.temperatur_Air}' " +
                                    "temperatur_mesin='${r.kapasitas}' beban='${r.beban}' keterangan='${r.keterangan}' catatan_kejadian_penting='${r.catatan_kejadian_penting}"
                        )
                        val t = r.tanggal
                        if (t == "0000-00-00" || t.isBlank()) {
                            Log.d(TAG, " - skipping no-date item id=${r.id_Sludge_Superator}")
                            continue
                        }
                        val date = parseDateFromApi(t)
                        if (date == null) {
                            Log.e(
                                TAG,
                                " - failed to parse tanggal for id=${r.id_Sludge_Superator} tanggal='${r.tanggal}'"
                            )
                            parseFailures++
                            continue
                        }

                        val timeOffset = parseTimeToMillis(r.jam)
                        val timestamp = date.time + timeOffset
                        Log.d(
                            TAG,
                            " - parsed date=${date} timestamp=$timestamp (offset=$timeOffset)"
                        )

                        if (timestamp < startMillis || timestamp   > endMillis) {
                            Log.d(TAG, " - out of range (skipped) id=${r.id_Sludge_Superator}")
                            continue
                        }

                        val key = sdfKey.format(date) // normalized key e.g. 2025-11-16
                        val list = groupedMap.getOrPut(key) { mutableListOf() }
                        list.add(Pair(r, timestamp))
                    }
                    Log.d(
                        TAG,
                        "Parsing finished. groups=${groupedMap.size} parseFailures=$parseFailures"
                    )

                    // build sectioned list sorted by date desc, and items by timestamp asc
                    val simpleGrouped = mutableMapOf<String, List<Sludge_superator>>()
                    for ((key, listPairs) in groupedMap) {
                        val sludgeSuperatorList = listPairs.sortedBy { it.second }.map { it.first }
                        simpleGrouped[key] = sludgeSuperatorList
                    }
                    groupedData.clear()
                    groupedData.putAll(simpleGrouped)

                    val sortedKeys = groupedMap.keys.mapNotNull { key ->
                        try {
                            val d = sdfKey.parse(key)
                            Pair(key, d)
                        } catch (ex: Exception) {
                            null
                        }
                    }.sortedBy { it.second }.map { it.first }

                    val headerList = sortedKeys.map { SludgeSuperatorSectionAdapter.Header(it) }

                    withContext(Dispatchers.Main) {
                        swipeRefresh.isRefreshing = false
                        if (headerList.isEmpty()) {
                            Toast.makeText(this@DataSludgeSuperatorActivity, "Tidak ada data untuk rentang tanggal tersebut", Toast.LENGTH_SHORT).show()
                        }
                        Log.d(TAG, "Updating adapter with ${headerList.size} headers")
                        sectionAdapter.updateData(headerList)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        swipeRefresh.isRefreshing = false
                        Toast.makeText(
                            this@DataSludgeSuperatorActivity,
                            "Gagal mengambil data dari server",
                            Toast.LENGTH_LONG
                        ).show()
                        Log.e(TAG, "API responded success=false")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    swipeRefresh.isRefreshing = false
                    Toast.makeText(
                        this@DataSludgeSuperatorActivity,
                        "Error: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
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