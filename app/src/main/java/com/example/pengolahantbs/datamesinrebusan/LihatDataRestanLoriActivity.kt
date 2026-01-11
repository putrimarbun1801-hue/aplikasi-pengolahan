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
import com.example.pengolahantbs.EditDataRestanLoriActivity
import com.example.pengolahantbs.R
import com.example.pengolahantbs.adapter.DataRestanLoriAdapter
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Restan_Lori
import kotlinx.coroutines.launch

class LihatDataRestanLoriActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DataRestanLoriAdapter
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var tvCount: TextView
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_restan_lori)

        recyclerView = findViewById(R.id.recyclerRestanLori)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        tvCount = findViewById(R.id.tvCount)
        btnBack = findViewById(R.id.btnBack)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DataRestanLoriAdapter(
            mutableListOf(),
            onEditClick = { data ->
                val intent = Intent(this, EditDataRestanLoriActivity::class.java)
                intent.putExtra("restan_lori", data)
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
                val response = ApiClient.instance.getAllRestanLori()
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

    private fun showDeleteConfirmation(data: Restan_Lori) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus data tanggal ${data.displayTanggal()} ?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusData(data.id_Restan_Lori)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusData(id: Int) {
        swipeRefresh.isRefreshing = true

        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.hapusrestanlori(id)

                if (response.status == "success") {
                    Toast.makeText(
                        this@LihatDataRestanLoriActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                    fetchData()
                } else {
                    Toast.makeText(
                        this@LihatDataRestanLoriActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@LihatDataRestanLoriActivity,
                    "Gagal menghapus data",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }
}
