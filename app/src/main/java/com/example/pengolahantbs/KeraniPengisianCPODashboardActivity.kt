package com.example.pengolahantbs

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.pengolahantbs.datamesinrebusan.LihatDataJumlahJamkerjaActivity
import com.example.pengolahantbs.datamesinrebusan.LihatDataRestanLoriActivity
import com.example.pengolahantbs.datamesinrebusan.TambahDataJumlahJamkerjaActivity
import com.example.pengolahantbs.datamesinrebusan.TambahDataRestanLoriActivity


class KeraniPengisianCPODashboardActivity : AppCompatActivity() {
    private val headerRes = R.drawable.header
    private val thumbRes = listOf(
        R.drawable.datamonotiring,
        R.drawable.datamonotiring,
        R.drawable.datamonotiring,
        R.drawable.datamonotiring
    )

    private var idUser: Int = -1
    private var username: String = "-"
    private var email: String = "-"
    private var nohp: String = "-"
    private var idRole: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kerani_pengisian_cpo)

        val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
        idUser = sharedPref.getInt("id_user", -1)
        username = sharedPref.getString("username", "Guest") ?: "-"
        email = sharedPref.getString("email", "") ?: "-"
        nohp = sharedPref.getString("no_hp", "") ?: "-"
        idRole = sharedPref.getInt("id_role", -1)

        setupImages()

        setupBottomNav()
    }

    private fun setupImages() {
        val headerImage = findViewById<ImageView>(R.id.imgLogo)
        val img1 = findViewById<ImageView>(R.id.imgTambahDataJumlahJamkerja)
        val img2 = findViewById<ImageView>(R.id.imgTambahDataRestanLori)
        val img3 = findViewById<ImageView>(R.id.imgLihatDataJumlahJamkerja)
        val img4 = findViewById<ImageView>(R.id.imgLihatDataRestanLori)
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
//            Toast.makeText(this, "Rebusan", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Rebusan
            val intent = Intent(this, TambahDataJumlahJamkerjaActivity::class.java)
            startActivity(intent)
        }
        img2.setOnClickListener {
//            Toast.makeText(this, "Digester", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, TambahDataRestanLoriActivity::class.java)
            startActivity(intent)
        }
        img3.setOnClickListener {
//            Toast.makeText(this, "Digester", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, LihatDataJumlahJamkerjaActivity::class.java)
            startActivity(intent)
        }
        img4.setOnClickListener {
//            Toast.makeText(this, "Digester", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, LihatDataRestanLoriActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupBottomNav() {
        val btnHome = findViewById<ImageButton>(R.id.btnHome)
        val btnProfil = findViewById<ImageButton>(R.id.btnProfil)

        btnHome.isSelected = true

        btnHome.setOnClickListener {
            setActiveBottom(btnHome, btnProfil)
        }

        btnProfil.setOnClickListener {
            setActiveBottom(btnProfil, btnHome)
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("id_user", idUser)
            intent.putExtra("username", username)
            intent.putExtra("email", email)
            intent.putExtra("no_hp", nohp)
            intent.putExtra("id_role", idRole)
            startActivity(intent)
//            Toast.makeText(this, "Navigasi ke Profil", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setActiveBottom(active: ImageButton, vararg others: ImageButton) {
        active.isSelected = true
        others.forEach { it.isSelected = false }
    }
}
