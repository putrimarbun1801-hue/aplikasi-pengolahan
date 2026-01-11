package com.example.pengolahantbs

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnBack: ImageButton
    private lateinit var btnSave: Button
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        etNewPassword = findViewById(R.id.etNewP)
        etConfirmPassword = findViewById(R.id.etConfP)
        btnBack = findViewById(R.id.btnBack)
        btnSave = findViewById(R.id.btnBuatakun)

        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val email = sharedPreferences.getString("email", "") ?: ""

        btnBack.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(
                    this@ChangePasswordActivity,
                    "Password wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (newPassword.length < 6) {
                Toast.makeText(
                    this@ChangePasswordActivity,
                    "Password minimal 6 karakter",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(
                    this@ChangePasswordActivity,
                    "Konfirmasi password tidak cocok",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            updatePassword(email, newPassword)
        }
    }

    private fun updatePassword(email: String, password: String) {
        ApiClient.instance.updatePassword(email, password).enqueue(object :
            Callback<ResponseMessage> {
            override fun onResponse(
                call: Call<ResponseMessage>,
                response: Response<ResponseMessage>
            ) {
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@ChangePasswordActivity,
                        "Password berhasil diubah",
                        Toast.LENGTH_SHORT
                    ).show()
                    val intent = Intent(this@ChangePasswordActivity, ProfileActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(
                        this@ChangePasswordActivity,
                        "Gagal update password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                Toast.makeText(
                    this@ChangePasswordActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}