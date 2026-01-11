package com.example.pengolahantbs

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pengolahantbs.api.ApiClient
import com.example.pengolahantbs.model.ResponseMessage
import com.example.pengolahantbs.model.Screw_press
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditDataScrew_pressActivity : AppCompatActivity() {

    private lateinit var etTanggal: EditText
    private lateinit var etUnitNo: EditText
    private lateinit var etTemperatur_Air: EditText
    private lateinit var etKapasitas: EditText
    private lateinit var etBeban: EditText
    private lateinit var etKeterangan: EditText
    private lateinit var etCatatan: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnBack: ImageButton
    private lateinit var spStartStop: Spinner
    private lateinit var spShift: Spinner
    private lateinit var spJam: Spinner

    private lateinit var screw_press: Screw_press

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_data_screw_press)

        etTanggal = findViewById(R.id.etTanggal)
        etUnitNo = findViewById(R.id.etUnitNo)
        etTemperatur_Air = findViewById(R.id.etTemperaturAir)
        etKapasitas = findViewById(R.id.etKapasitas)
        etBeban = findViewById(R.id.etBeban)
        etKeterangan = findViewById(R.id.etKeterangan)
        etCatatan = findViewById(R.id.etCatatanKejadianPenting)
        btnSimpan = findViewById(R.id.btnSimpanData)
        btnBack = findViewById(R.id.btnBack)
        spStartStop = findViewById(R.id.spStartStop)
        spShift = findViewById(R.id.spShift)
        spJam = findViewById(R.id.spJam)

        btnBack.setOnClickListener { finish() }

        setupSpinner()

        screw_press = intent.getParcelableExtra("screw_press")!!
        isiForm(screw_press)

        btnSimpan.text = "SIMPAN PERUBAHAN"
        btnSimpan.setOnClickListener {
            updateData()
        }
    }
    private fun setupSpinner() {

        val startStopOptions = arrayOf("Start", "Lanjut", "Stop")
        val adapterStartStop = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            startStopOptions
        )
        adapterStartStop.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStartStop.adapter = adapterStartStop

        val shiftOptions = arrayOf("Shift I", "Shift II")
        val adapterShift = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            shiftOptions
        )
        adapterShift.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spShift.adapter = adapterShift

        val jamShiftI = arrayOf(
            "06:00","06:30","07:00","07:30","08:00","08:30",
            "09:00","09:30","10:00","10:30","11:00","11:30",
            "12:00","12:30","13:00","13:30","14:00","14:30",
            "15:00","15:30","16:00","16:30","17:00","17:30"
        )

        val jamShiftII = arrayOf(
            "18:00","18:30","19:00","19:30","20:00","20:30",
            "21:00","21:30","22:00","22:30","23:00","23:30",
            "00:00","00:30","01:00","01:30","02:00","02:30",
            "03:00","03:30","04:00","04:30","05:00","05:30"
        )

        spShift.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val jamOptions = if (position == 0) jamShiftI else jamShiftII
                setJamAdapter(jamOptions)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setJamAdapter(jamOptions: Array<String>) {
        val adapterJam = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            jamOptions
        )
        adapterJam.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spJam.adapter = adapterJam
    }

    private fun isiForm(data: Screw_press) {

        etUnitNo.setText(data.unit_no)
        etTanggal.setText(data.tanggal)
        etTemperatur_Air.setText(data.temperatur_Air)
        etKapasitas.setText(data.kapasitas)
        etBeban.setText(data.beban)
        etKeterangan.setText(data.keterangan)
        etCatatan.setText(data.catatan_kejadian_penting)

        setSpinner(spStartStop, data.start_stop)
        setSpinner(spShift, data.shift)
        setSpinner(spJam, data.jam)
    }

    private fun setSpinner(spinner: Spinner, value: String) {
        for (i in 0 until spinner.count) {
            if (spinner.getItemAtPosition(i).toString() == value) {
                spinner.setSelection(i)
                break
            }
        }
    }

    private fun updateData() {

        btnSimpan.isEnabled = false
        btnSimpan.text = "Menyimpan..."

        ApiClient.instance.updatescrewpress(
            screw_press.id_Screw_Press,
            etUnitNo.text.toString(),
            etTanggal.text.toString(),
            spStartStop.selectedItem.toString(),
            spShift.selectedItem.toString(),
            spJam.selectedItem.toString(),
            etTemperatur_Air.text.toString(),
            etKapasitas.text.toString(),
            etBeban.text.toString(),
            etKeterangan.text.toString(),
            etCatatan.text.toString()
        ).enqueue(object : Callback<ResponseMessage> {

            override fun onResponse(
                call: Call<ResponseMessage>,
                response: Response<ResponseMessage>
            ) {
                btnSimpan.isEnabled = true
                btnSimpan.text = "SIMPAN PERUBAHAN"

                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(
                        this@EditDataScrew_pressActivity,
                        "Data berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@EditDataScrew_pressActivity,
                        "Gagal update data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ResponseMessage>, t: Throwable) {
                btnSimpan.isEnabled = true
                btnSimpan.text = "SIMPAN PERUBAHAN"
                Toast.makeText(this@EditDataScrew_pressActivity, t.message, Toast.LENGTH_SHORT).show()
            }
        })
    }
}