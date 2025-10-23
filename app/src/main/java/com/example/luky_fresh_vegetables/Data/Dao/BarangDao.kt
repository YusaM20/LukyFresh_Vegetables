package com.example.luky_fresh_vegetables.Data.Dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.luky_fresh_vegetables.Data.Entity.Barang
import kotlinx.coroutines.flow.Flow

@Dao
interface BarangDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBarang(barang: Barang)

    @Update
    suspend fun updateBarang(barang: Barang)

    @Delete
    suspend fun deleteBarang(barang: Barang)

    @Query("SELECT * FROM barang ORDER BY id DESC")
    fun getAllBarang(): LiveData<List<Barang>>

    @Query("SELECT * FROM Barang ORDER BY tanggal_masuk ASC, waktu_masuk ASC")
    fun getAllBarangFIFO(): LiveData<List<Barang>>

    @Query("SELECT * FROM barang ORDER BY tanggal_masuk ASC")
    fun getBarangFIFO(): LiveData<List<Barang>>

    @Query("SELECT * FROM Barang ORDER BY tanggal_masuk ASC LIMIT 1")
    fun getBarangPertamaMasuk(): LiveData<Barang?>

    @Query("SELECT * FROM barang WHERE kategori_sayur LIKE :kategori || '%'")
    fun getBarangByKategori(kategori: String): LiveData<List<Barang>>

    @Query("SELECT DISTINCT kategori_sayur FROM barang")
    fun getAllKategori(): LiveData<List<String>>

    @Query("SELECT * FROM barang WHERE kategori_sayur = :kategori ORDER BY tanggal_masuk ASC")
    fun getBarangByKategoriFIFO(kategori: String): LiveData<List<Barang>>


}
