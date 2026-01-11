package com.example.pengolahantbs

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Role
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {
    private lateinit var tvName: TextView
    private lateinit var tvRole: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var btnEditProfile: LinearLayout
    private lateinit var btnChangePassword: LinearLayout
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tvName = findViewById(R.id.tvName)
        tvRole = findViewById(R.id.tvRole)
        tvEmail = findViewById(R.id.tvEmail)
        tvPhone = findViewById(R.id.tvPhone)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        btnLogout = findViewById(R.id.btnLogout)

        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        if (intent.hasExtra("id_user")) {
            val idUser = intent.getIntExtra("id_user", -1)
            val username = intent.getStringExtra("username") ?: "N/A"
            val email = intent.getStringExtra("email") ?: "N/A"
            val nohp = intent.getStringExtra("no_hp") ?: "N/A"
            val idRole = intent.getIntExtra("id_role", -1)

            val editor = sharedPreferences.edit()
            editor.putInt("id_user", idUser)
            editor.putString("username", username)
            editor.putString("email", email)
            editor.putString("no_hp", nohp)
            editor.putInt("id_role", idRole)
            editor.apply()

            Log.d("ProfilActivity", "Data from intent saved to SharedPrefs: $username, $email, $nohp")
        }

        loadUserData()

        btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        btnEditProfile.setOnClickListener{
            val idUser = sharedPreferences.getInt("id_user", -1)
            val username = sharedPreferences.getString("username", "N/A") ?: "N/A"
            val email = sharedPreferences.getString("email", "N/A") ?: "N/A"
            val nohp = sharedPreferences.getString("no_hp", "N/A") ?: "N/A"

            val intent = Intent(this@ProfileActivity, EditProfileActivity::class.java)
            intent.putExtra("id_user", idUser)
            intent.putExtra("username", username)
            intent.putExtra("email", email)
            intent.putExtra("no_hp", nohp)
            startActivity(intent)

            Log.d("ProfilActivity", "Sending to Edit: $username, $email, $nohp")
        }

        btnChangePassword.setOnClickListener{
            val idUser = sharedPreferences.getInt("id_user", -1)
            val username = sharedPreferences.getString("username", "N/A") ?: "N/A"

            val intent = Intent(this@ProfileActivity, ChangePasswordActivity::class.java)
            intent.putExtra("id_user", idUser)
            intent.putExtra("username", username)
            startActivity(intent)

            Log.d("ProfilActivity", "Sending to Edit: $username")
        }

        setupBottomNav()
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    private fun loadUserData() {
        val username = sharedPreferences.getString("username", "N/A")
        val email = sharedPreferences.getString("email", "N/A")
        val nohp = sharedPreferences.getString("no_hp", "N/A")
        val idRole = sharedPreferences.getInt("id_role", -1)

        tvName.text = username
        tvEmail.text = email
        tvPhone.text = nohp

        if (idRole != -1) {
            loadRole(idRole)
        } else {
            tvRole.text = "Role Tidak Diketahui"
        }
    }

    private fun loadRole(idRole: Int) {

        if (idRole != -1) {
            ApiClient.instance.getRoles().enqueue(object : Callback<List<Role>> {
                override fun onResponse(call: Call<List<Role>>, response: Response<List<Role>>) {
                    if (response.isSuccessful) {
                        val roles = response.body()
                        val roleName = roles?.find { it.idrole == idRole }?.namarole ?: "Role Tidak Diketahui"
                        tvRole.text = roleName
                    } else {
                        tvRole.text = "Role Tidak Ada"
                    }
                }

                override fun onFailure(call: Call<List<Role>>, t: Throwable) {
                    tvRole.text = "Gagal mengambil data role"
                }
            })
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { dialog, _ ->
                logout()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun logout() {
        sharedPreferences.edit().clear().apply()
        Log.d("ProfilActivity", "SharedPreferences Cleared")
        val intent = Intent(this@ProfileActivity, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupBottomNav() {
        val btnHome = findViewById<ImageButton>(R.id.btnHome)
        val btnProfil = findViewById<ImageButton>(R.id.btnProfil)

        setActiveBottom(btnProfil, btnHome)

        btnHome.setOnClickListener {
            setActiveBottom(btnHome, btnProfil)

            val roleId = sharedPreferences.getInt("id_role", -1)
            Log.d("ProfileActivity", "Navigating to Home with Role ID: $roleId")

            val intent = when (roleId) {
                6 -> Intent(this, OperatorMesinDashboardActivity::class.java)
                7 -> Intent(this, KeraniPengolahanDashboardActivity::class.java)
                8 -> Intent(this, KeraniPengisianCPODashboardActivity::class.java)
                else -> Intent(this, MainActivity::class.java)
            }

            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        btnProfil.setOnClickListener {
            setActiveBottom(btnProfil, btnHome)
            Toast.makeText(this, "Navigasi ke Profil", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setActiveBottom(active: ImageButton, vararg others: ImageButton) {
        active.isSelected = true
        others.forEach { it.isSelected = false }
    }
}