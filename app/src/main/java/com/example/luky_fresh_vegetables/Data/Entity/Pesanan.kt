package com.example.luky_fresh_vegetables.Data.Entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Pesanan")
data class Pesanan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "nama_barang")
    val namaBarang: String,

    @ColumnInfo(name = "kategori_barang")
    val kategoriBarang: String,

    @ColumnInfo(name = "harga")
    val harga: Int,

    @ColumnInfo(name = "jumlah")
    val jumlah: Int,

    @ColumnInfo(name = "alamat")
    val alamat: String
)
