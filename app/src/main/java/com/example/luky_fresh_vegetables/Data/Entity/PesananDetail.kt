package com.example.luky_fresh_vegetables.Data.Entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "PesananDetail",
    foreignKeys = [
        ForeignKey(
            entity = PesananMaster::class,
            parentColumns = ["id"],
            childColumns = ["idPesanan"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idPesanan"])]
)
data class PesananDetail(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idPesanan: Int,
    val namaBarang: String,
    val jumlah: Int,
    val hargaSatuan: Int
)
