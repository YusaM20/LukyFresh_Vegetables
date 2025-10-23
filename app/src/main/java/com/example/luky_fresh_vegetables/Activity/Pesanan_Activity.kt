package com.example.luky_fresh_vegetables.Activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.luky_fresh_vegetables.Data.Entity.PesananDetail
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster
import com.example.luky_fresh_vegetables.Data.Entity.Barang
import com.example.luky_fresh_vegetables.Navbar.Navbar
import com.example.luky_fresh_vegetables.ViewModel.BarangViewModel
import com.example.luky_fresh_vegetables.ViewModel.PesananViewModel
import com.example.luky_fresh_vegetables.databinding.ActivityPesananBinding
import com.example.luky_fresh_vegetables.databinding.ItemDetailBarangBinding
import kotlinx.coroutines.launch

class Pesanan_Activity : AppCompatActivity() {
    private lateinit var binding: ActivityPesananBinding
    private lateinit var barangViewModel: BarangViewModel
    private lateinit var pesananViewModel: PesananViewModel

    private val detailPesananList = mutableListOf<ItemDetailBarangBinding>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPesananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        barangViewModel = ViewModelProvider(this)[BarangViewModel::class.java]
        pesananViewModel = ViewModelProvider(this)[PesananViewModel::class.java]

        binding.btnBack.setOnClickListener {
            startActivity(Intent(this, Navbar::class.java))
            finish()
        }

        tambahDetailBarang()

        binding.btnTambahBarang.setOnClickListener { tambahDetailBarang() }

        binding.btnPesan.setOnClickListener { simpanPesanan() }
    }

    private fun tambahDetailBarang() {
        val inflater = LayoutInflater.from(this)
        val detailBinding =
            ItemDetailBarangBinding.inflate(inflater, binding.containerDetail, false)
        binding.containerDetail.addView(detailBinding.root)
        detailPesananList.add(detailBinding)

        barangViewModel.getAllKategori().observe(this) { kategoriList ->
            if (!kategoriList.isNullOrEmpty()) {
                val kategoriAdapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    kategoriList
                )
                kategoriAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                detailBinding.spinnerKategoriDetail.adapter = kategoriAdapter

                detailBinding.spinnerKategoriDetail.onItemSelectedListener =
                    object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parent: AdapterView<*>,
                            view: View?,
                            position: Int,
                            id: Long
                        ) {
                            val selectedKategori = kategoriList[position]
                            barangViewModel.getBarangByKategori(selectedKategori)
                                .observe(this@Pesanan_Activity) { barangList ->
                                    if (!barangList.isNullOrEmpty()) {
                                        val sortedBarang = barangList.sortedBy { it.tanggalmasuk }
                                        val barangAdapter = ArrayAdapter(
                                            this@Pesanan_Activity,
                                            android.R.layout.simple_spinner_item,
                                            sortedBarang.map { it.namaSayur }
                                        )
                                        barangAdapter.setDropDownViewResource(
                                            android.R.layout.simple_spinner_dropdown_item
                                        )
                                        detailBinding.spinnerBarangDetail.adapter = barangAdapter

                                        detailBinding.spinnerBarangDetail.onItemSelectedListener =
                                            object : AdapterView.OnItemSelectedListener {
                                                override fun onItemSelected(
                                                    p: AdapterView<*>,
                                                    v: View?,
                                                    pos: Int,
                                                    id: Long
                                                ) {
                                                    val barang = sortedBarang[pos]
                                                    detailBinding.spinnerBarangDetail.tag = barang
                                                    detailBinding.tvHargaDetail.text =
                                                        "Harga: Rp${barang.hargaSayur}"
                                                    detailBinding.tvStokDetail.text =
                                                        "Stok/Kg: ${barang.jumlahbarang}"
                                                }

                                                override fun onNothingSelected(p: AdapterView<*>) {}
                                            }
                                    }
                                }
                        }

                        override fun onNothingSelected(parent: AdapterView<*>) {}
                    }
            }
        }
    }

    private fun simpanPesanan() {
        val alamat = binding.etAlamat.text.toString()

        if (alamat.isBlank()) {
            Toast.makeText(this, "Alamat tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val detailList = mutableListOf<PesananDetail>()
        var totalHarga = 0

        for (detail in detailPesananList) {
            val barang = detail.spinnerBarangDetail.tag as? Barang
            val jumlah = detail.etJumlahDetail.text.toString().toIntOrNull() ?: 0

            if (barang != null && jumlah > 0) {
                if (jumlah > barang.jumlahbarang) {
                    Toast.makeText(
                        this,
                        "Jumlah ${barang.namaSayur} melebihi stok tersedia (${barang.jumlahbarang})",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val subtotal = barang.hargaSayur * jumlah
                totalHarga += subtotal

                detailList.add(
                    PesananDetail(
                        idPesanan = 0,
                        namaBarang = barang.namaSayur,
                        jumlah = jumlah,
                        hargaSatuan = barang.hargaSayur
                    )
                )


                val updatedBarang = barang.copy(jumlahbarang = barang.jumlahbarang - jumlah)
                lifecycleScope.launch { barangViewModel.updateBarang(updatedBarang) }
            }
        }

        if (detailList.isEmpty()) {
            Toast.makeText(this, "Tambahkan minimal 1 barang!", Toast.LENGTH_SHORT).show()
            return
        }


        lifecycleScope.launch {
            val master = PesananMaster(
                alamat = alamat,
                totalHarga = totalHarga,
                kurir = null,
                status = "Pending",
                tanggalPesanan = System.currentTimeMillis()
            )

            val idMaster = pesananViewModel.insertMaster(master)

            detailList.forEach { detail ->
                pesananViewModel.insertDetail(detail.copy(idPesanan = idMaster.toInt()))
            }

            Toast.makeText(this@Pesanan_Activity, "Pesanan berhasil disimpan!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this@Pesanan_Activity, Navbar::class.java)
            intent.putExtra("fragment", "order")
            startActivity(intent)
            finish()
        }
    }
}
