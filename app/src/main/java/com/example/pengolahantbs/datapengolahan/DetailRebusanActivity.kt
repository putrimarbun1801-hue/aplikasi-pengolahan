package com.example.pengolahantbs.datapengolahan

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Rebusan

class DetailRebusanActivity : AppCompatActivity() {

    private var items: List<Rebusan> = emptyList()
    private var currentIndex = 0

    private lateinit var ivImage: ImageView
    private lateinit var tvFile: TextView
    private lateinit var tvTanggalJam: TextView

    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_rebusan)

        btnBack = findViewById(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        ivImage = findViewById(R.id.ivDetailImage)
        tvFile = findViewById(R.id.tvDetailFile)
        tvTanggalJam = findViewById(R.id.tvDetailTanggalJam)

        val arr = intent.getParcelableArrayListExtra<Rebusan>("items")
        items = arr ?: emptyList()

        if (items.isEmpty()) {
            tvFile.text = "Tidak ada gambar"
            tvTanggalJam.text = ""
            ivImage.setImageResource(R.drawable.logo)
        } else {
            currentIndex = 0
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        val r = items[currentIndex]
        tvFile.text = r.file_name ?: "-"
        tvTanggalJam.text = "${r.displayTanggal()} • ${r.displayJam()}"
        // load image with Coil (dependency sudah ada)
        val url = r.image_url
        if (!url.isNullOrBlank()) {
            ivImage.load(url) {
                crossfade(true)
                placeholder(R.drawable.logo) // pastikan ada drawable placeholder
                error(R.drawable.logo)
            }
        } else {
            ivImage.setImageResource(R.drawable.logo)
        }
    }
}