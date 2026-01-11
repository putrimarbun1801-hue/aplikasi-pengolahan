package com.example.pengolahantbs

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.content.Intent
import android.graphics.Paint
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MainActivity : AppCompatActivity() {
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvCreateSuffix: TextView
    private lateinit var tvForgotPassword: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.BtnLogin)
        tvCreateSuffix = findViewById(R.id.tv_create_suffix)
        tvForgotPassword = findViewById(R.id.tvforgotPasswod)

        tvCreateSuffix.paintFlags = tvCreateSuffix.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        tvForgotPassword.paintFlags = tvForgotPassword.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        tvCreateSuffix.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        tvForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotActivity::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
            loginUser()
        }
    }

    private fun loginUser() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.instance.loginUser(email, password)
            .enqueue(object : Callback<ResponseMessage> {
                override fun onResponse(
                    call: Call<ResponseMessage>,
                    response: Response<ResponseMessage>
                ) {
                    if (response.isSuccessful) {
                        val loginResponse = response.body()
                        if (loginResponse?.status == "success") {
                            val user = loginResponse.user
                            Log.d("MainActivity", "User data: $user")
                            val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
                            with(sharedPref.edit()) {
                                putInt("id_user", user?.iduser ?: -1)
                                putString("username", user?.username)
                                putString("email", user?.email)
                                putString("no_hp", user?.no_hp)
                                putInt("id_role", user?.role_id ?: -1)
                                apply()
                            }

                            if (user != null) {
                                when (user.role_id) {
                                    6 -> { // contoh: 1 = admin
                                        val intent = Intent(this@MainActivity, OperatorMesinDashboardActivity::class.java)
                                        intent.putExtra("user_name", user.username)
                                        startActivity(intent)
                                        finish()
                                    }
                                    7 -> { // contoh: 2 = pegawai / user biasa
                                        Toast.makeText(this@MainActivity, "Hai ${user.username}!", Toast.LENGTH_SHORT).show()
                                        val intent = Intent(this@MainActivity, KeraniPengolahanDashboardActivity::class.java)
                                        intent.putExtra("user_name", user.username)
                                        startActivity(intent)
                                        finish()
                                    }
                                    8 -> { // contoh: 2 = pegawai / user biasa
                                        Toast.makeText(this@MainActivity, "Hai ${user.username}!", Toast.LENGTH_SHORT).show()
                                        val intent = Intent(this@MainActivity, KeraniPengisianCPODashboardActivity::class.java)
                                        intent.putExtra("user_name", user.username)
                                        startActivity(intent)
                                        finish()
                                    }
                                    else -> {
                                        Toast.makeText(this@MainActivity, "Akun Anda tidak memiliki akses!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }

                        } else {
                            Toast.makeText(this@MainActivity, loginResponse?.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@MainActivity, "Response Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}