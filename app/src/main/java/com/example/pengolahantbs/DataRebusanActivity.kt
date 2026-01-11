package com.example.pengolahantbs

import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import coil.load
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Rebusan
import kotlinx.coroutines.launch

class DataRebusanActivity : AppCompatActivity(), DataRebusanAdapter.Listener {

    private lateinit var adapter: DataRebusanAdapter
    private lateinit var tvCount: TextView
    private lateinit var swipe: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_rebusan)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        tvCount = findViewById(R.id.tvCount)
        swipe = findViewById(R.id.swipeRefresh)
        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerRebusan)

        rv.layoutManager = LinearLayoutManager(this)

        adapter = DataRebusanAdapter(
            mutableListOf(),
            onHapusClick = { data ->
                showDeleteConfirmation(data)
            }
        )

        rv.adapter = adapter

        swipe.setOnRefreshListener { fetchData() }
        swipe.isRefreshing = true
        fetchData()
    }

    private fun fetchData() {
        lifecycleScope.launch {
            try {
                val resp = ApiClient.instance.getAllRebusan()
                if (resp.success) {
                    adapter.submitList(resp.data)
                    tvCount.text = "Jumlah: ${resp.data.size}"
                } else {
                    Toast.makeText(
                        this@DataRebusanActivity,
                        "Gagal memuat data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@DataRebusanActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                swipe.isRefreshing = false
            }
        }
    }

    override fun onItemClick(item: Rebusan) {
        showImageModal(item)
    }

    private fun showImageModal(item: Rebusan) {
        val imageUrl = item.image_url
        if (imageUrl.isNullOrBlank()) {
            Toast.makeText(this, "Gambar tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_image, null)
        val ivFull = dialogView.findViewById<ImageView>(R.id.ivFullImage)
        val btnClose = dialogView.findViewById<ImageButton>(R.id.btnClose)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )

        ivFull.load(imageUrl) {
            crossfade(true)
            allowHardware(false)
            listener(
                onSuccess = { _, _ ->
                    Log.d("IMAGE_MODAL", "Loaded: $imageUrl")
                },
                onError = { _, result ->
                    Log.e("IMAGE_MODAL", "Error load image", result.throwable)
                    Toast.makeText(
                        this@DataRebusanActivity,
                        "Gagal memuat gambar",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }

        btnClose.setOnClickListener { dialog.dismiss() }
        ivFull.setOnClickListener { dialog.dismiss() }
    }

    private fun showDeleteConfirmation(data: Rebusan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus data tanggal ${data.displayTanggal()} ?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusData(data.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusData(id: Int) {
        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.hapusRebusan(id)
                Toast.makeText(
                    this@DataRebusanActivity,
                    response.message,
                    Toast.LENGTH_SHORT
                ).show()

                if (response.status == "success") {
                    swipe.isRefreshing = true
                    fetchData()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@DataRebusanActivity,
                    "Gagal menghapus data",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}