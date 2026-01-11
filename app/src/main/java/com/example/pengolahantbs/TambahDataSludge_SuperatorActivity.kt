package com.example.pengolahantbs

import android.app.DatePickerDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahDataSludge_SuperatorActivity : AppCompatActivity(){

    private lateinit var etTanggal: EditText
    private lateinit var etUnitNo: EditText
    private lateinit var etTemperatureAir: EditText
    private lateinit var etTemperatureLumpur: EditText
    private lateinit var etTemperatureMKS: EditText
    private lateinit var etKapasitas: EditText
    private lateinit var etBeban: EditText
    private lateinit var etKeterangan: EditText
    private lateinit var etCatatanKejadianPenting: EditText
    private lateinit var btnSimpanData: Button
    private lateinit var spinnerStartStop: Spinner
    private lateinit var spinnerShift: Spinner
    private lateinit var spinnerJam: Spinner
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_data_sludge_superator)

        etTanggal = findViewById(R.id.etTanggal)

        etTanggal.setOnClickListener {
        }

        setTodayDate()
        etTanggal.isFocusable = false
        etTanggal.isClickable = false

        etUnitNo = findViewById(R.id.etUnitNo)
        etTemperatureAir = findViewById(R.id.etTemperaturAir)
        etTemperatureLumpur = findViewById(R.id.etTemperaturLumpur)
        etTemperatureMKS = findViewById(R.id.etTemperaturMKS)
        etKapasitas = findViewById(R.id.etKapasitas)
        etBeban = findViewById(R.id.etBeban)
        etKeterangan = findViewById(R.id.etKeterangan)
        etCatatanKejadianPenting = findViewById(R.id.etCatatanKejadianPenting)
        btnSimpanData = findViewById(R.id.btnSimpanData)

        // Mengambil spinner dari layout untuk Start/Stop
        spinnerStartStop = findViewById(R.id.spStartStop)
        val startStopOptions = arrayOf("Start", "Lanjut", "Stop")
        val adapterStartStop = ArrayAdapter(this, android.R.layout.simple_spinner_item, startStopOptions)
        adapterStartStop.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStartStop.adapter = adapterStartStop

        // Mengambil spinner dari layout untuk Shift
        spinnerShift = findViewById(R.id.spShift)
        val shiftOptions = arrayOf("Shift I", "Shift II")
        val adapterShift = ArrayAdapter(this, android.R.layout.simple_spinner_item, shiftOptions)
        adapterShift.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerShift.adapter = adapterShift

        // Mengambil spinner dari layout untuk Jam
        spinnerJam = findViewById(R.id.spJam)

        // Tambahkan logika spinner Jam untuk Shift I
        val jamShiftI = arrayOf(
            "06:00", "06:30", "07:00", "07:30", "08:00", "08:30",
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "12:00", "12:30", "13:00", "13:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30", "17:00", "17:30"
        )

        // Tambahkan logika spinner Jam untuk Shift II
        val jamShiftII = arrayOf(
            "18:00", "18:30", "19:00", "19:30", "20:00", "20:30",
            "21:00", "21:30", "22:00", "22:30", "23:00", "23:30",
            "00:00", "00:30", "01:00", "01:30", "02:00", "02:30",
            "03:00", "03:30", "04:00", "04:30", "05:00", "05:30"
        )
        spinnerShift.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedShift = shiftOptions[position]

                val jamOptions = if (selectedShift == "Shift I") jamShiftI else jamShiftII
                val adapterJam = ArrayAdapter(this@TambahDataSludge_SuperatorActivity, android.R.layout.simple_spinner_item, jamOptions)

                adapterJam.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerJam.adapter = adapterJam
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }

        val adapterJam = ArrayAdapter(this, android.R.layout.simple_spinner_item, jamShiftI)
        adapterJam.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerJam.adapter = adapterJam

        btnSimpanData.setOnClickListener {
            simpanData()
        }

        btnBack = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
    }
    private fun setTodayDate() {
        val today = Calendar.getInstance().time
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etTanggal.setText(format.format(today))
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                etTanggal.setText(format.format(selectedDate.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun simpanData() {
        val unitNo = etUnitNo.text.toString()
        val tanggal = etTanggal.text.toString()
        val startStop = spinnerStartStop.selectedItem.toString()
        val shift = spinnerShift.selectedItem.toString()
        val jam = spinnerJam.selectedItem.toString()
        val temperatureAir   = etTemperatureAir.text.toString()
        val temperatureLumpur = etTemperatureLumpur.text.toString()
        val temperatureMKS= etTemperatureMKS.text.toString()
        val kapasitas = etKapasitas.text.toString()
        val beban = etBeban.text.toString()
        val keterangan = etKeterangan.text.toString()
        val catatanKejadianPenting = etCatatanKejadianPenting.text.toString()

        if (unitNo.isEmpty() || tanggal.isEmpty() || startStop.isEmpty() || shift.isEmpty() || jam.isEmpty()
            ||  beban.isEmpty())
             {
            Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        btnSimpanData.isEnabled = false
        btnSimpanData.text = "Menyimpan..."

        ApiClient.instance.saveSludge_Superator(unitNo, tanggal, startStop, shift, jam, temperatureAir, temperatureLumpur, temperatureMKS, kapasitas, beban, keterangan, catatanKejadianPenting).enqueue(
            object : Callback<ResponseMessage> {
                override fun onResponse(
                    call: Call<ResponseMessage>,
                    response: Response<ResponseMessage>
                ) {
                    btnSimpanData.isEnabled = true
                    btnSimpanData.text = "Simpan Data"

                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.status == "success") {
                            Toast.makeText(
                                this@TambahDataSludge_SuperatorActivity,
                                body.message,
                                Toast.LENGTH_SHORT
                            ).show()
                            clearForm()
                            finish()
                        } else {
                            Toast.makeText(
                                this@TambahDataSludge_SuperatorActivity,
                                body?.message ?: "Gagal menyimpan data",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@TambahDataSludge_SuperatorActivity,
                            "Response gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                override fun onFailure(p0: Call<ResponseMessage>, p1: Throwable) {
                    btnSimpanData.isEnabled = true
                    btnSimpanData.text = "Simpan Data"
                    Toast.makeText(
                        this@TambahDataSludge_SuperatorActivity,
                        "Error: ${p1.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
    private fun clearForm() {
        etUnitNo.text.clear()
        etTanggal.text.clear()
        spinnerStartStop.setSelection(0)
        spinnerShift.setSelection(0)
        spinnerJam.setSelection(0)
        etTemperatureAir.text.clear()
        etTemperatureLumpur.text.clear()
        etTemperatureMKS.text.clear()
        etKapasitas.text.clear()
        etBeban.text.clear()
        etKeterangan.text.clear()
        etCatatanKejadianPenting.text.clear()
    }
}