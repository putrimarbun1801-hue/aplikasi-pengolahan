package com.example.pengolahantbs

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnResetPassword: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_password)

        etNewPassword = findViewById(R.id.etnew_password)
        etConfirmPassword = findViewById(R.id.etconfir_Password)
        btnResetPassword = findViewById(R.id.BtnResetNew)

        val email = intent.getStringExtra("email") ?: ""

        btnResetPassword.setOnClickListener {
            val newPassword = etNewPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this@ResetPasswordActivity, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(this@ResetPasswordActivity, "Password tidak sama", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            updatePassword(email, newPassword)
        }

    }

    private fun updatePassword(email: String, password: String) {
        ApiClient.instance.updatePassword(email, password).enqueue(object : Callback<ResponseMessage> {
            override fun onResponse(call: Call<ResponseMessage>, response: Response<ResponseMessage>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ResetPasswordActivity,
                        response.body()?.message, Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@ResetPasswordActivity, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@ResetPasswordActivity,
                        "Gagal update password", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                Toast.makeText(this@ResetPasswordActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}