package com.example.pengolahantbs

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.pengolahantbs.datapengolahan.DataDigesterActivity
import com.example.pengolahantbs.datapengolahan.DataOil_PurifierActivity
import com.example.pengolahantbs.datapengolahan.DataRebusanActivity
import com.example.pengolahantbs.datapengolahan.DataScrewPressActivity
import com.example.pengolahantbs.datapengolahan.DataSludgeSuperatorActivity
import com.example.pengolahantbs.datapengolahan.DataPengolahanActivity
import com.example.pengolahantbs.datapengolahan.LihatDataRekapPengolahanActivity
import com.example.pengolahantbs.datapengolahan.TambahDataPengolahanActivity

class KeraniPengolahanDashboardActivity : AppCompatActivity() {
    private val headerRes = R.drawable.header
    private val thumbRes = listOf(
        R.drawable.datamonotiring,
        R.drawable.datamonotiring,
        R.drawable.datamonotiring,
        R.drawable.datamonotiring,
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
        setContentView(R.layout.activity_kerani_pengolahan)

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
        val img1 = findViewById<ImageView>(R.id.imgDataRebusan)
        val img2 = findViewById<ImageView>(R.id.imgDataDigester)
        val img3 = findViewById<ImageView>(R.id.imgDataScrewPress)
        val img4 = findViewById<ImageView>(R.id.imgDataSludgeSuperator)
        val img5 = findViewById<ImageView>(R.id.imgDataOilPurifier)
        val img6 = findViewById<ImageView>(R.id.imgTambahDataPengolahan)
        val img7 = findViewById<ImageView>(R.id.imglihatdatapengolahan)
        val img8 = findViewById<ImageView>(R.id.imglihatdatarekappengolahan)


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
        img6.load(thumbRes[5]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }
        img7.load(thumbRes[6]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }
        img8.load(thumbRes[7]) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
        }

        img1.setOnClickListener {
//            Toast.makeText(this, "Rebusan", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Rebusan
            val intent = Intent(this, DataRebusanActivity::class.java)
            startActivity(intent)
        }
        img2.setOnClickListener {
//            Toast.makeText(this, "Digester", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Digester
            val intent = Intent(this, DataDigesterActivity::class.java)
            startActivity(intent)
        }
        img3.setOnClickListener {
//            Toast.makeText(this, "Screw Press", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Screw Press
            val intent = Intent(this, DataScrewPressActivity::class.java)
            startActivity(intent)
        }
        img4.setOnClickListener {
//            Toast.makeText(this, "Sludge Superator", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Sludge Superator
            val intent = Intent(this, DataSludgeSuperatorActivity::class.java)
            startActivity(intent)
        }
        img5.setOnClickListener {
//            Toast.makeText(this, "Oil Purifier", Toast.LENGTH_SHORT).show()
            // TODO: navigasi ke detail Oil Purifier
            val intent = Intent(this, DataOil_PurifierActivity::class.java)
            startActivity(intent)
        }
        img6.setOnClickListener {
            val intent = Intent(this, TambahDataPengolahanActivity::class.java)
            startActivity(intent)
        }
        img7.setOnClickListener {
            val intent = Intent(this, DataPengolahanActivity::class.java)
            startActivity(intent)
        }
        img8.setOnClickListener {
            val intent = Intent(this, LihatDataRekapPengolahanActivity::class.java)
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
