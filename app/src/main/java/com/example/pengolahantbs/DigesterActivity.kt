package com.example.pengolahantbs

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import coil.load

class DigesterActivity : AppCompatActivity() {
    private val headerRes = R.drawable.header

    private val thumbRes = listOf(
        R.drawable.data,
        R.drawable.tambahdata,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_digester)

        setupImages()
    }

    private fun setupImages() {
        val headerImage = findViewById<ImageView>(R.id.imgLogo)
        val img1 = findViewById<ImageView>(R.id.imgDataDigester)
        val img2 = findViewById<ImageView>(R.id.imgTambahDataDigester)

        headerImage.load(headerRes) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
            error(R.drawable.ic_launcher_foreground)
        }

        img1.load(thumbRes[0]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }
        img2.load(thumbRes[1]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }

        img1.setOnClickListener {
//            Toast.makeText(this, "Data Digester", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, DataDigesterActivity::class.java)
            startActivity(intent)
        }
        img2.setOnClickListener {
//            Toast.makeText(this, "Tambah Data", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, TambahDataDigesterActivity::class.java)
            startActivity(intent)
        }
    }
}