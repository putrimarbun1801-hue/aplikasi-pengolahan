package com.example.pengolahantbs.datamesinrebusan

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.pengolahantbs.EditDataJumlah_Jam_KerjaActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.adapter.DataJumlahJamKerjaAdapter
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Jumlah_Jam_Kerja
import kotlinx.coroutines.launch

class LihatDataJumlahJamkerjaActivity : AppCompatActivity(){
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DataJumlahJamKerjaAdapter
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var tvCount: TextView
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activty_data_jumlah_jam_kerja)

        recyclerView = findViewById(R.id.recyclerjumlahjamkerja)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        tvCount = findViewById(R.id.tvCount)
        btnBack = findViewById(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DataJumlahJamKerjaAdapter(
            mutableListOf(),
            onEditClick = { data ->
                val intent = Intent(this, EditDataJumlah_Jam_KerjaActivity::class.java)
                intent.putExtra("jumlah_jam_kerja", data)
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
                val response = ApiClient.instance.getAllJumlahJamKerja()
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

    private fun showDeleteConfirmation(data: Jumlah_Jam_Kerja) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus data tanggal ${data.displayTanggal()} ?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusData(data.id_Jumlah_Jam_Kerja)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusData(id: Int) {
        swipeRefresh.isRefreshing = true

        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.hapusJumlahJamKerja(id)

                if (response.status == "success") {
                    Toast.makeText(
                        this@LihatDataJumlahJamkerjaActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                    fetchData()
                } else {
                    Toast.makeText(
                        this@LihatDataJumlahJamkerjaActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@LihatDataJumlahJamkerjaActivity,
                    "Gagal menghapus data",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }
}