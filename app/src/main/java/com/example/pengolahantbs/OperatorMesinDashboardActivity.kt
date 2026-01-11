package com.example.pengolahantbs

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import coil.load
import android.widget.ImageView
import android.widget.ImageButton

class OperatorMesinDashboardActivity : AppCompatActivity() {

    private val headerRes = R.drawable.header
    private val thumbRes = listOf(
        R.drawable.rebusan,
        R.drawable.digester,
        R.drawable.screwpress,
        R.drawable.sludgeseperator,
        R.drawable.oilpurifier
    )

    private var idUser: Int = -1
    private var username: String = "-"
    private var email: String = "-"
    private var nohp: String = "-"
    private var idRole: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_mesin)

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
        val img1 = findViewById<ImageView>(R.id.imgRebusan)
        val img2 = findViewById<ImageView>(R.id.imgDigester)
        val img3 = findViewById<ImageView>(R.id.imgScrewPress)
        val img4 = findViewById<ImageView>(R.id.imgSludgeSuperator)
        val img5 = findViewById<ImageView>(R.id.imgOilPurifier)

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
        img3.load(thumbRes[2]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }
        img4.load(thumbRes[3]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }
        img5.load(thumbRes[4]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }

        img1.setOnClickListener {
//            Toast.makeText(this, "Rebusan", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Rebusan
            val intent = Intent(this, RebusanActivity::class.java)
            startActivity(intent)
        }
        img2.setOnClickListener {
//            Toast.makeText(this, "Digester", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, DigesterActivity::class.java)
            startActivity(intent)
        }
        img3.setOnClickListener {
//            Toast.makeText(this, "Screw Press", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Screw Press
            val intent = Intent(this, Screw_pressActivity::class.java)
            startActivity(intent)
        }
        img4.setOnClickListener {
//            Toast.makeText(this, "Sludge Superator", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Sludge Superator
            val intent = Intent(this, Sludge_superatorActivity::class.java)
            startActivity(intent)
        }
        img5.setOnClickListener {
//            Toast.makeText(this, "Oil Purifier", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Oil Purifier
            val intent = Intent(this, Oil_PurifierActivity::class.java)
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