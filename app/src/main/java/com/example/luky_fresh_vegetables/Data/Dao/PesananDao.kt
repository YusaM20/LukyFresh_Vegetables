package com.example.luky_fresh_vegetables.Data.Dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.example.luky_fresh_vegetables.Data.Entity.Pesanan
import com.example.luky_fresh_vegetables.Data.Entity.PesananDetail
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail

@Dao
interface PesananDao {
    @Insert
    suspend fun insert(pesanan: Pesanan)

    @Query("SELECT * FROM pesanan")
    fun getAllPesanan(): LiveData<List<Pesanan>>

    @Insert
    suspend fun insertMaster(master: PesananMaster): Long

    @Insert
    suspend fun insertDetail(detail: PesananDetail)

    @Query("SELECT * FROM PesananMaster")
    fun getAllPesananMaster(): LiveData<List<PesananMaster>>

    @Query("SELECT * FROM PesananMaster ORDER BY tanggalPesanan ASC")
    fun getAllPesananFIFO(): LiveData<List<PesananMaster>>

    @Query("SELECT * FROM PesananMaster ORDER BY id DESC")
    fun getAllMaster(): LiveData<List<PesananMaster>>

    @Query("SELECT * FROM PesananMaster ORDER BY tanggalPesanan ASC")
    fun getAllMasterFIFO(): LiveData<List<PesananMaster>>

    @Query("SELECT * FROM PesananDetail WHERE idPesanan = :id")
    fun getDetailsByPesananId(id: Int): LiveData<List<PesananDetail>>

    @Query("SELECT * FROM " + "PesananDetail WHERE idPesanan = :idMaster")
    fun getDetailByMaster(idMaster: Int): LiveData<List<PesananDetail>>

    @Query("DELETE FROM PesananDetail WHERE idPesanan = :idMaster")
    suspend fun deleteDetailByMaster(idMaster: Int)

    @Query("SELECT * FROM PesananMaster WHERE status = :status ORDER BY tanggalPesanan ASC")
    fun getPesananByStatus(status: String): LiveData<List<PesananMasterWithDetail>>

    @Delete
    suspend fun deleteMaster(master: PesananMaster)

    @Update
    suspend fun updateMaster(master: PesananMaster)


    @Query("UPDATE PesananMaster SET status = :status, finalStatus = :finalStatus WHERE id = :id")
    suspend fun updateStatusAndFinalStatus(id: Int, status: String, finalStatus: String)


    @Query("UPDATE PesananMaster SET status = :status WHERE id = :id")
    suspend fun updateMaster(id: Int, status: String)


    @Transaction
    @Query("SELECT * FROM PesananMaster ORDER BY id ASC") // FIFO
    fun getAllPesananWithDetail(): LiveData<List<PesananMasterWithDetail>>

    @Transaction
    @Query("SELECT * FROM PesananMaster WHERE id = :id")
    suspend fun getPesananWithDetail(id: Int): PesananMasterWithDetail


}



