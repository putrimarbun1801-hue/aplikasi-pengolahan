package com.example.pengolahantbs

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etNamaLengkap: EditText
    private lateinit var etEmail: EditText
    private lateinit var etNoHandphone: EditText
    private lateinit var btnBack: ImageButton
    private lateinit var btnSimpan: Button

    private var userId: Int = 0
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profil)

        etNamaLengkap = findViewById(R.id.etnamadepan)
        etEmail = findViewById(R.id.etEmail)
        etNoHandphone = findViewById(R.id.etPhone)

        btnBack = findViewById(R.id.btnBack)
        btnSimpan = findViewById(R.id.btnBuatakun)

        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)

        userId = intent.getIntExtra("id_user", 0)
        val username = intent.getStringExtra("username")
        val email = intent.getStringExtra("email")
        val nohp = intent.getStringExtra("no_hp")

        etNamaLengkap.setText(username)
        etEmail.setText(email)
        etNoHandphone.setText(nohp)

        btnBack.setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            updateProfile()
        }
    }

    private fun updateProfile() {
        val namaLengkap = etNamaLengkap.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val noHp = etNoHandphone.text.toString().trim()

        if (namaLengkap.isEmpty() || email.isEmpty() || noHp.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua field terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.instance.updateUserProfile(userId, namaLengkap, email, noHp).enqueue(object : Callback<ResponseMessage> {
            override fun onResponse(call: Call<ResponseMessage>, response: Response<ResponseMessage>) {
                if (response.isSuccessful) {
                    val message = response.body()?.message
                    Toast.makeText(this@EditProfileActivity, message, Toast.LENGTH_SHORT).show()
                    updateSharedPreferences(namaLengkap, email, noHp)
                    val intent = Intent(this@EditProfileActivity, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@EditProfileActivity, "Gagal memperbarui profil", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                Toast.makeText(this@EditProfileActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateSharedPreferences(username: String, email:String, noHp: String) {
        val editor = sharedPreferences.edit()
        editor.putString("username", username)
        editor.putString("email", email)
        editor.putString("no_hp", noHp)
        editor.apply()
    }
}