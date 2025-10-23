package com.example.luky_fresh_vegetables.Data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "PesananMaster")
data class PesananMaster(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alamat: String,
    val totalHarga: Int = 0,
    val tanggalPesanan: Long = System.currentTimeMillis(),
    val kurir: String? = null,
    var status: String = "pending",
    val historyType: String? = null,
    var finalStatus: String = ""

)
