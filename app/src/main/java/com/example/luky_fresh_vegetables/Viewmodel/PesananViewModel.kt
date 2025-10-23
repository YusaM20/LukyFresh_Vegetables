package com.example.luky_fresh_vegetables.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.luky_fresh_vegetables.Data.AppDatabase
import com.example.luky_fresh_vegetables.Data.Entity.Pesanan
import com.example.luky_fresh_vegetables.Data.Entity.PesananDetail
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail
import com.example.luky_fresh_vegetables.Repository.PesananRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PesananViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).pesananDao()
    private val repository: PesananRepository = PesananRepository(dao)


    val allPesanan: LiveData<List<Pesanan>> = repository.allPesanan
    val allPesananWithDetail: LiveData<List<PesananMasterWithDetail>> = dao.getAllPesananWithDetail()

    fun getDetailByMaster(idMaster: Int): LiveData<List<PesananDetail>> =
        dao.getDetailByMaster(idMaster)

    fun getAllPesananFIFO(): LiveData<List<PesananMaster>> =
        dao.getAllPesananFIFO()

    fun insert(pesanan: Pesanan) = viewModelScope.launch {
        repository.insert(pesanan)
    }

    suspend fun insertMaster(master: PesananMaster): Long {
        return dao.insertMaster(master)
    }

    fun insertDetail(detail: PesananDetail) = viewModelScope.launch {
        dao.insertDetail(detail)
    }

    fun getAllMasterFIFO(): LiveData<List<PesananMaster>> =
        dao.getAllMasterFIFO()

    fun getDetailsByPesananId(id: Int): LiveData<List<PesananDetail>> =
        dao.getDetailsByPesananId(id)

    fun insertPesanan(master: PesananMaster, details: List<PesananDetail>) =
        viewModelScope.launch {
            val idMaster = dao.insertMaster(master).toInt()
            details.forEach { detail ->
                dao.insertDetail(detail.copy(idPesanan = idMaster))
            }
        }

    suspend fun getPesananWithDetail(id: Int): PesananMasterWithDetail =
        dao.getPesananWithDetail(id)

    fun getAllPesananMaster(): LiveData<List<PesananMaster>> =
        dao.getAllMaster()

    fun getPesananByStatus(status: String): LiveData<List<PesananMasterWithDetail>> =
        dao.getPesananByStatus(status)

    fun updateMaster(master: PesananMaster) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMaster(master)
        }
    }


    fun updateStatusAndFinalStatus(id: Int, status: String, finalStatus: String) {
        viewModelScope.launch {
            repository.updateStatusAndFinalStatus(id, status, finalStatus)
        }
    }

    fun deleteMaster(master: PesananMaster) = viewModelScope.launch {
        dao.deleteDetailByMaster(master.id)
        dao.deleteMaster(master)
    }

}
