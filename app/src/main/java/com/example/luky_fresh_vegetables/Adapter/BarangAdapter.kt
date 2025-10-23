package com.example.luky_fresh_vegetables.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.luky_fresh_vegetables.Data.Entity.Barang
import com.example.luky_fresh_vegetables.databinding.ItemBarangBinding
import java.text.SimpleDateFormat
import java.util.*

class BarangAdapter(
    private val onEdit: (Barang) -> Unit,
    private val onDelete: (Barang) -> Unit
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {

    private var barangList = listOf<Barang>()

    fun setData(list: List<Barang>) {
        barangList = list
        notifyDataSetChanged()
    }

    inner class BarangViewHolder(val binding: ItemBarangBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val binding = ItemBarangBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BarangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = barangList[position]

        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val tanggalMasukFormatted = formatter.format(Date(barang.tanggalmasuk))

        holder.binding.apply {
            tvNamaSayur.text = barang.namaSayur
            tvKategoriSayur.text = barang.kategoriSayur
            tvHargaSayur.text = "Rp ${barang.hargaSayur}"
            tvTanggal.text = "Masuk: $tanggalMasukFormatted"
            tvJumlahBarang.text = "Jumlah: ${barang.jumlahbarang}"


            btnEdit.setOnClickListener { onEdit(barang) }
            btnHapus.setOnClickListener { onDelete(barang) }
        }
    }

    override fun getItemCount(): Int = barangList.size
}
