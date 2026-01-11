package com.example.pengolahantbs

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.pengolahantbs.adapter.DataOilpurifierAdapter
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Oil_purifier
import kotlinx.coroutines.launch

class DataOil_PurifierActivity : AppCompatActivity(){
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DataOilpurifierAdapter
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var tvCount: TextView
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_oil_purifier)

        recyclerView = findViewById(R.id.recyclerOil_purifier)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        tvCount = findViewById(R.id.tvCount)
        btnBack = findViewById(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DataOilpurifierAdapter(
            mutableListOf(),
            onEditClick = { data ->
                val intent = Intent(this, EditDataOil_PurifierActivity::class.java)
                intent.putExtra("oil_purifier", data)
                editLauncher.launch(intent)
            },
            onHapusClick = { data ->
                showDeleteConfirmation(data)
            })
        recyclerView.adapter = adapter

        btnBack.setOnClickListener {
            Toast.makeText(this, "Back clicked", Toast.LENGTH_SHORT).show()
            onBackPressedDispatcher.onBackPressed()
        }
        swipeRefresh.setOnRefreshListener { fetchData() }
        swipeRefresh.isRefreshing = true
        fetchData()
    }

    private val editLauncher =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                // Refresh data setelah edit
                fetchData()
            }
        }

    private fun fetchData() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getAlloil_purifier()
                if (response.success) {
                    adapter.updateData(response.data)
                    tvCount.text = "Jumlah: ${response.data.size}"
                } else {
                    adapter.updateData(emptyList())
                    tvCount.text = "Jumlah: 0"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                adapter.updateData(emptyList())
                tvCount.text = "Jumlah: 0"
            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }
    private fun showDeleteConfirmation(data: Oil_purifier) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus data tanggal ${data.displayTanggal()} ?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusData(data.id_Oil_purifier)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusData(id: Int) {
        swipeRefresh.isRefreshing = true

        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.hapusOilpurifier(id)

                if (response.status == "success") {
                    Toast.makeText(
                        this@DataOil_PurifierActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                    fetchData()
                } else {
                    Toast.makeText(
                        this@DataOil_PurifierActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@DataOil_PurifierActivity,
                    "Gagal menghapus data",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }
}