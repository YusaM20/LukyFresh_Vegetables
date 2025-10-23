package com.example.luky_fresh_vegetables.Data.Entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barang")
data class Barang(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "nama_sayur")
    val namaSayur: String,

    @ColumnInfo(name = "kategori_sayur")
    val kategoriSayur: String,

    @ColumnInfo(name = "harga_sayur")
    val hargaSayur: Int,

    @ColumnInfo(name = "tanggal_masuk")
    val tanggalmasuk: Long,

    @ColumnInfo(name = "waktu_masuk")
    val waktumasuk: Long,

    @ColumnInfo(name = "jumlah_barang")
    val jumlahbarang: Int = 0

)

