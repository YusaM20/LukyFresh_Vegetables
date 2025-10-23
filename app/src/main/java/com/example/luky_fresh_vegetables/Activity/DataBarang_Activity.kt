package com.example.luky_fresh_vegetables.Activity

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.luky_fresh_vegetables.Adapter.BarangAdapter
import com.example.luky_fresh_vegetables.Data.Entity.Barang
import com.example.luky_fresh_vegetables.Navbar.Navbar
import com.example.luky_fresh_vegetables.ViewModel.BarangViewModel
import com.example.luky_fresh_vegetables.databinding.ActivityDataBarangBinding
import com.example.luky_fresh_vegetables.databinding.DialogTambahBarangBinding

class DataBarangActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDataBarangBinding
    private val barangViewModel: BarangViewModel by viewModels()
    private lateinit var adapter: BarangAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDataBarangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = BarangAdapter(
            onEdit = { barang -> showDialog(barang) },
            onDelete = { barang -> barangViewModel.delete(barang) }
        )
        binding.rvBarang.layoutManager = LinearLayoutManager(this)
        binding.rvBarang.adapter = adapter

        barangViewModel.allBarang.observe(this) { list: List<Barang> ->
            adapter.setData(list)
        }

        binding.btnBack.setOnClickListener {
            val intent = Intent(this, Navbar::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnTambah.setOnClickListener {
            showDialog(null)
        }
    }

    private fun showDialog(barang: Barang?) {
        val dialog = Dialog(this)
        val dialogBinding = DialogTambahBarangBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialog.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            attributes = attributes.apply {
                gravity = Gravity.BOTTOM
            }
        }

        var jumlah = barang?.jumlahbarang ?: 1
        dialogBinding.tvJumlahBarang.text = jumlah.toString()

        barang?.let {
            dialogBinding.etNamaSayur.setText(it.namaSayur)
            dialogBinding.etHargaSayur.setText(it.hargaSayur.toString())
            when (it.kategoriSayur) {
                "SDaun" -> dialogBinding.rbSayur1.isChecked = true
                "SBuah/Bunga" -> dialogBinding.rbSayur2.isChecked = true
                "Umbi" -> dialogBinding.rbSayur3.isChecked = true
                "SBatang" -> dialogBinding.rbSayur4.isChecked = true
            }
        }

        dialogBinding.btnTambah.setOnClickListener {
            jumlah++
            dialogBinding.tvJumlahBarang.text = jumlah.toString()
        }
        dialogBinding.btnKurang.setOnClickListener {
            if (jumlah > 1) {
                jumlah--
                dialogBinding.tvJumlahBarang.text = jumlah.toString()
            }
        }

        dialogBinding.btnSimpanBarang.setOnClickListener {
            val nama = dialogBinding.etNamaSayur.text.toString()
            val harga = dialogBinding.etHargaSayur.text.toString().toIntOrNull() ?: 0


            val kategori = when (dialogBinding.rgKategoriSayur.checkedRadioButtonId) {
                dialogBinding.rbSayur1.id -> "SDaun"
                dialogBinding.rbSayur2.id -> "SBuah/Bunga"
                dialogBinding.rbSayur3.id -> "Umbi"
                dialogBinding.rbSayur4.id -> "SBatang"
                else -> ""
            }

            val currentTime = System.currentTimeMillis()

            if (barang == null) {
                barangViewModel.insert(
                    Barang(
                        namaSayur = nama,
                        kategoriSayur = kategori,
                        hargaSayur = harga,
                        tanggalmasuk = currentTime,
                        waktumasuk = currentTime,
                        jumlahbarang = jumlah
                    )
                )
                Toast.makeText(this, "Barang berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                barangViewModel.update(
                    barang.copy(
                        namaSayur = nama,
                        kategoriSayur = kategori,
                        hargaSayur = harga,
                        jumlahbarang = jumlah
                    )
                )
                Toast.makeText(this, "Barang berhasil diperbarui", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        dialogBinding.btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
