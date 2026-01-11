package com.example.pengolahantbs

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.Role
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class RegisterActivity  : AppCompatActivity() {
    private lateinit var spinnerRole: Spinner
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnRegister: Button

    private var rolesList = mutableListOf<Role>()
    private var selectedRole: Role? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        spinnerRole = findViewById(R.id.spinner_role)
        swipeRefreshLayout = findViewById(R.id.swipe_refresh)
        etName = findViewById(R.id.etnamadepan)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnRegister = findViewById(R.id.BtnLogin)

        loadRoles()

        swipeRefreshLayout.setOnRefreshListener {
            loadRoles()
        }

        btnRegister.setOnClickListener{
            insertUser()
        }
    }

    private fun loadRoles() {
        swipeRefreshLayout.isRefreshing = true

        ApiClient.instance.getRoles().enqueue(object : Callback<List<Role>> {
            override fun onResponse(call: Call<List<Role>>, response: Response<List<Role>>) {
                swipeRefreshLayout.isRefreshing = false

                if (response.isSuccessful) {
                    response.body()?.let { roles ->

                        val filteredRoles = roles.filter { it.appname == "Pengolahan" }
                        rolesList.clear()
                        rolesList.addAll(filteredRoles)

                        val roleNames = filteredRoles.map { it.namarole }
                        val adapter = ArrayAdapter(
                            this@RegisterActivity,
                            android.R.layout.simple_spinner_item,
                            roleNames
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

                        spinnerRole.adapter = adapter

                        spinnerRole.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {
                                selectedRole = rolesList[position]
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {
                                selectedRole = null
                            }
                        }
                    }
                } else {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Gagal memuat data role",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<List<Role>>, t: Throwable) {
                swipeRefreshLayout.isRefreshing = false
                Toast.makeText(
                    this@RegisterActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun insertUser() {
        val nama = etName.text.toString()
        val email = etEmail.text.toString()
        val password = etPassword.text.toString()
        val roleId = selectedRole?.idrole ?: -1

        if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || roleId == -1) {
            Toast.makeText(this@RegisterActivity, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        ApiClient.instance.registerUser(nama, email, password, roleId)
            .enqueue(object : Callback<ResponseMessage> {
                override fun onResponse(call: Call<ResponseMessage>, response: Response<ResponseMessage>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.status == "success") {
                            Toast.makeText(this@RegisterActivity, body.message, Toast.LENGTH_LONG).show()
                            clearInput()
                        } else {
                            Toast.makeText(this@RegisterActivity, body?.message ?: "Gagal membuat akun", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@RegisterActivity, "Response gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                    Toast.makeText(this@RegisterActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })

    }

    private fun clearInput() {
        etName.text.clear()
        etEmail.text.clear()
        etPassword.text.clear()
        spinnerRole.setSelection(0)
    }
}