package com.example.luky_fresh_vegetables.ViewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import androidx.room.Update
import com.example.luky_fresh_vegetables.Data.AppDatabase
import com.example.luky_fresh_vegetables.Data.Entity.Barang
import com.example.luky_fresh_vegetables.Repository.BarangRepository
import kotlinx.coroutines.launch

class BarangViewModel(application: Application) : AndroidViewModel(application) {
    private var repository: BarangRepository
    val allBarang: LiveData<List<Barang>>

    init {
        val barangDao = AppDatabase.getDatabase(application).barangDao()
        repository = BarangRepository(barangDao)
        allBarang = repository.allBarang
    }

    fun insert(barang: Barang) {
        viewModelScope.launch {
            repository.insert(barang)
        }
    }

    fun update(barang: Barang) {
        viewModelScope.launch {
            repository.update(barang)
        }
    }

    fun delete(barang: Barang) {
        viewModelScope.launch {
            repository.delete(barang)
        }
    }

    fun getBarangByKategori(kategori: String): LiveData<List<Barang>> {
        return repository.getBarangByKategori(kategori)
    }
    fun getAllKategori(): LiveData<List<String>> {
        return repository.getAllKategori()
    }

    fun updateBarang(barang: Barang) = viewModelScope.launch {   // 🔹 Update stok
        repository.update(barang)
    }


    val allBarangFIFO: LiveData<List<Barang>>

    init {
        val barangDao = AppDatabase.getDatabase(application).barangDao()
        repository = BarangRepository(barangDao)
        allBarangFIFO = repository.allBarangFIFO
    }


}
