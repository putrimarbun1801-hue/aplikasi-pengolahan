package com.example.pengolahantbs

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import java.text.SimpleDateFormat
import java.util.*
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import java.io.File
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody.Companion.asRequestBody

class TambahDataRebusanActivity : AppCompatActivity() {

    private lateinit var etTanggal: EditText
    private lateinit var etJam: EditText
    private lateinit var etFile: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnBack: ImageButton

    private var photoUri: Uri? = null

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            photoUri?.let {
                etFile.setText(it.lastPathSegment ?: "Foto diambil")
            }
        } else {
            Toast.makeText(this, "Gagal mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Permission kamera ditolak", Toast.LENGTH_SHORT).show()
        }
    }

//    private val filePickerLauncher = registerForActivityResult(
//        ActivityResultContracts.GetContent()
//    ) { uri: Uri? ->
//        uri?.let {
//            val fileName = getFileName(uri)
//            etFile.setText(fileName)
//        }
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_rebusan)

        etTanggal = findViewById(R.id.etTanggal)
        etJam = findViewById(R.id.etJam)
        etFile = findViewById(R.id.etFile)
        btnSimpan = findViewById(R.id.btnSimpanData)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        setTodayDate()
        etTanggal.isFocusable = false
        etTanggal.isClickable = false

        etJam.setOnClickListener {
            showTimePicker()
        }
        etFile.setOnClickListener {
            checkCameraPermissionAndOpen()
        }

        btnSimpan.setOnClickListener {
            simpanData()
        }
    }

    private fun setTodayDate() {
        val today = Calendar.getInstance().time
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etTanggal.setText(format.format(today))
    }

    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                Toast.makeText(this, "Permission kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show()
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val photoFile = createImageFile()
        val uri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            photoFile
        )
        photoUri = uri
        cameraLauncher.launch(uri)
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = cacheDir
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val timePicker = TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val selectedTime = Calendar.getInstance()
                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedTime.set(Calendar.MINUTE, minute)
                val format = SimpleDateFormat("HH:mm", Locale.getDefault())
                etJam.setText(format.format(selectedTime.time))
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePicker.show()
    }

    private fun simpanData() {
        val tanggal = etTanggal.text.toString()
        val jam = etJam.text.toString()

        if (tanggal.isEmpty() || jam.isEmpty() || photoUri == null) {
            Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        val file = uriToFile(photoUri!!)
        if (!file.exists()) {
            Toast.makeText(this, "File tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        val tanggalPart = tanggal.toRequestBody("text/plain". toMediaTypeOrNull())
        val jamPart = jam.toRequestBody("text/plain". toMediaTypeOrNull())

        val filePart = MultipartBody.Part.createFormData(
            "file", file.name, file.asRequestBody("image/*".toMediaTypeOrNull())
        )

        ApiClient.instance.saveRebusan(tanggalPart, jamPart, filePart).enqueue(
            object : Callback<ResponseMessage> {
                override fun onResponse(call: Call<ResponseMessage>, response: Response<ResponseMessage>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.status == "success") {
                            Toast.makeText(this@TambahDataRebusanActivity, body.message, Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@TambahDataRebusanActivity, body?.message ?: "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@TambahDataRebusanActivity, "Response gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                    Toast.makeText(
                        this@TambahDataRebusanActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun uriToFile(uri: Uri): File {
        val inputStream = contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("rebusan", ".jpg", cacheDir)
        tempFile.outputStream().use { fileOut ->
            inputStream?.copyTo(fileOut)
        }
        return tempFile
    }

//    private fun openFilePicker() {
//        filePickerLauncher.launch("*/*")
//    }
//
//    private fun getFileName(uri: Uri): String {
//        var result = ""
//        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
//            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
//            if (cursor.moveToFirst()) {
//                result = cursor.getString(nameIndex)
//            }
//        }
//        return result
//    }
}