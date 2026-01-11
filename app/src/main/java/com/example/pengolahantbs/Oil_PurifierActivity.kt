package com.example.pengolahantbs

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import coil.load

class Oil_PurifierActivity : AppCompatActivity(){
    private val headerRes = R.drawable.header

    private val thumbRes = listOf(
        R.drawable.data,
        R.drawable.tambahdata,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_oil_purifier)

        setupImages()
    }

    private fun setupImages() {
        val headerImage = findViewById<ImageView>(R.id.imgLogo)
        val img1 = findViewById<ImageView>(R.id.imgDataOil_Purifier)
        val img2 = findViewById<ImageView>(R.id.imgOil_Purifier)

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
            Toast.makeText(this, "Data Oil Purifier", Toast.LENGTH_SHORT).show()
//            val intent = Intent(this, Oil PurifierActivity::class.java)
//            startActivity(intent)
            val intent = Intent(this, DataOil_PurifierActivity::class.java)
            startActivity(intent)
        }
        img2.setOnClickListener {
//            Toast.makeText(this, "Tambah Data", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, TambahDataOil_PurifierActivity::class.java)
            startActivity(intent)
        }

    }
}