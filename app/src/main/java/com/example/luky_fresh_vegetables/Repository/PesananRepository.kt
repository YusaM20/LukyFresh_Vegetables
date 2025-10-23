package com.example.luky_fresh_vegetables.Repository

import androidx.lifecycle.LiveData
import com.example.luky_fresh_vegetables.Data.Dao.PesananDao
import com.example.luky_fresh_vegetables.Data.Entity.Pesanan
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail


class PesananRepository(private val pesananDao: PesananDao) {
    val allPesanan: LiveData<List<Pesanan>> = pesananDao.getAllPesanan()
    suspend fun insert(pesanan: Pesanan) {
        pesananDao.insert(pesanan)
    }

    fun getAllPesananWithDetail(): LiveData<List<PesananMasterWithDetail>> {
        return pesananDao.getAllPesananWithDetail()
    }

    suspend fun deleteMaster(master: PesananMaster) {
        pesananDao.deleteMaster(master)
    }
    suspend fun updateMaster(master: PesananMaster) {
        pesananDao.updateMaster(master)
    }

    suspend fun updateStatusAndFinalStatus(id: Int, status: String, finalStatus: String) {
        pesananDao.updateStatusAndFinalStatus(id, status, finalStatus)
    }


}
