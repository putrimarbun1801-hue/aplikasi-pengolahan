package com.example.pengolahantbs

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnReset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot)

        etEmail = findViewById(R.id.etEmail)
        btnReset = findViewById(R.id.BtnResetEmail)

        btnReset.setOnClickListener {
            resetPassword()
        }
    }

    private fun resetPassword() {
        val email = etEmail.text.toString().trim()

        if (email.isEmpty()) {
            Toast.makeText(this@ForgotActivity,
                "Email wajib diisi",
                Toast.LENGTH_SHORT).show()
            return
        }

        checkEmail(email)
    }

    private fun checkEmail(email: String) {
        ApiClient.instance.checkEmail(email).enqueue(object : Callback<ResponseMessage> {
            override fun onResponse(call: Call<ResponseMessage>, response: Response<ResponseMessage>) {
                if (response.isSuccessful) {
                    val result = response.body()
                    if (result?.status == "success") {
                        Toast.makeText(this@ForgotActivity, "Email ditemukan", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@ForgotActivity, ResetPasswordActivity::class.java)
                        intent.putExtra("email", email)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@ForgotActivity, result?.message ?: "Email tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ForgotActivity, "Response Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                Toast.makeText(this@ForgotActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}