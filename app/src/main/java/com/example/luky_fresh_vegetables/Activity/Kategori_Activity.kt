package com.example.luky_fresh_vegetables.Activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.luky_fresh_vegetables.Fragment.KategoriBottomSheet
import com.example.luky_fresh_vegetables.Navbar.Navbar
import com.example.luky_fresh_vegetables.databinding.ActivityKategoriBinding

class Kategori_Activity : AppCompatActivity() {

    private lateinit var binding: ActivityKategoriBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKategoriBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            val intent = Intent(this, Navbar::class.java)
            startActivity(intent)
            finish()
        }

        binding.itemKategoriDaun.setOnClickListener { showBottomSheet("SDaun") }
        binding.itemKategoriBatang.setOnClickListener { showBottomSheet("SBuah/Bunga") }
        binding.itemKategoriUmbi.setOnClickListener { showBottomSheet("Umbi") }
        binding.itemKategoriBungaBuah.setOnClickListener { showBottomSheet("SBatang") }

    }

    private fun showBottomSheet(kategori: String) {
        val bottomSheet = KategoriBottomSheet.newInstance(kategori)
        bottomSheet.show(supportFragmentManager, "BarangByKategoriBottomSheet")
    }
}
