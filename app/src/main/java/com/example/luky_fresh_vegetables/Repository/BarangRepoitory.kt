package com.example.luky_fresh_vegetables.Repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.luky_fresh_vegetables.Data.Dao.BarangDao
import com.example.luky_fresh_vegetables.Data.Entity.Barang

class BarangRepository(private val barangDao: BarangDao) {

    val allBarang: LiveData<List<Barang>> = barangDao.getAllBarangFIFO()
    val allBarangFIFO: LiveData<List<Barang>> = barangDao.getBarangFIFO()


    suspend fun insert(barang: Barang) {
        Log.d("DB_INSERT", "Menyimpan barang: ${barang.namaSayur}, kategori: ${barang.kategoriSayur}")
        barangDao.insertBarang(barang)
    }

    suspend fun update(barang: Barang) {
        Log.d("DB_UPDATE", "Update barang: ${barang.namaSayur}, kategori: ${barang.kategoriSayur}")
        barangDao.updateBarang(barang)
    }

    suspend fun delete(barang: Barang) {
        Log.d("DB_DELETE", "Hapus barang: ${barang.namaSayur}, kategori: ${barang.kategoriSayur}")
        barangDao.deleteBarang(barang)
    }

    fun getBarangByKategori(kategori: String): LiveData<List<Barang>> {
        Log.d("DB_QUERY", "Ambil barang dengan kategori: $kategori")
        return barangDao.getBarangByKategori(kategori)
    }

    fun getAllKategori(): LiveData<List<String>> {
        return barangDao.getAllKategori()
    }

}
