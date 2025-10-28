package com.rayhan439.pmob4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etNamaLengkap: EditText
    private lateinit var etNik: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRt: EditText
    private lateinit var etRw: EditText
    private lateinit var rgJenisKelamin: RadioGroup
    private lateinit var spStatusPernikahan: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button
    private lateinit var tvWargaList: TextView

    private lateinit var wargaDao: WargaDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wargaDao = WargaRoomDatabase.getDatabase(this).wargaDao()

        etNamaLengkap = findViewById(R.id.etNamaLengkap)
        etNik = findViewById(R.id.etNik)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRt = findViewById(R.id.etRt)
        etRw = findViewById(R.id.etRw)
        rgJenisKelamin = findViewById(R.id.rgJenisKelamin)
        spStatusPernikahan = findViewById(R.id.spStatusPernikahan)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnReset = findViewById(R.id.btnReset)
        tvWargaList = findViewById(R.id.tvWargaList)

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.status_pernikahan,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatusPernikahan.adapter = adapter

        btnSimpan.setOnClickListener { simpanData() }
        btnReset.setOnClickListener { resetData() }
        btnReset.setOnLongClickListener {
            deleteAllData()
            true
        }

        loadData()
    }

    private fun simpanData() {
        val namaLengkap = etNamaLengkap.text.toString().trim()
        val nik = etNik.text.toString().trim()
        val kabupaten = etKabupaten.text.toString().trim()
        val kecamatan = etKecamatan.text.toString().trim()
        val desa = etDesa.text.toString().trim()
        val rt = etRt.text.toString().trim()
        val rw = etRw.text.toString().trim()

        if (namaLengkap.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
            Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedJenisKelaminId = rgJenisKelamin.checkedRadioButtonId
        if (selectedJenisKelaminId == -1) {
            Toast.makeText(this, "Harap pilih jenis kelamin", Toast.LENGTH_SHORT).show()
            return
        }
        val jenisKelamin = findViewById<RadioButton>(selectedJenisKelaminId).text.toString()
        val statusPernikahan = spStatusPernikahan.selectedItem.toString()

        val warga = Warga(
            namaLengkap = namaLengkap,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = jenisKelamin,
            statusPernikahan = statusPernikahan
        )

        lifecycleScope.launch {
            wargaDao.insert(warga)
            Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
            resetData()
            loadData()
        }
    }

    private fun resetData() {
        etNamaLengkap.text.clear()
        etNik.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRt.text.clear()
        etRw.text.clear()
        rgJenisKelamin.clearCheck()
        spStatusPernikahan.setSelection(0)
    }

    private fun deleteAllData() {
        lifecycleScope.launch {
            wargaDao.deleteAll()
            Toast.makeText(this@MainActivity, "Semua data telah dihapus", Toast.LENGTH_SHORT).show()
            loadData()
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val wargaList = wargaDao.getAll()
            val stringBuilder = StringBuilder()
            for ((i, warga) in wargaList.withIndex()) {
                stringBuilder.append("${i + 1}. ${warga.namaLengkap} (${warga.jenisKelamin}) - ${warga.statusPernikahan}\n")
                stringBuilder.append("   NIK: ${warga.nik}\n")
                stringBuilder.append("   Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}\n\n")
            }
            tvWargaList.text = stringBuilder.toString()
        }
    }
}