package com.example.luky_fresh_vegetables.Data.Entity



import androidx.room.Embedded
import androidx.room.Relation

data class PesananMasterWithDetail(
    @Embedded val master: PesananMaster,
    @Relation(
        parentColumn = "id",
        entityColumn = "idPesanan"
    )
    val details: List<PesananDetail>
)

