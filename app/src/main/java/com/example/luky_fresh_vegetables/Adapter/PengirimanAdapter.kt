package com.example.luky_fresh_vegetables.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail
import com.example.luky_fresh_vegetables.databinding.ItemPengirimanBinding

class PengirimanAdapter(
    private val onDone: (PesananMaster) -> Unit,
    private val onCancel: (PesananMaster) -> Unit
) : RecyclerView.Adapter<PengirimanAdapter.ViewHolder>() {

    private val list = mutableListOf<PesananMasterWithDetail>()

    fun submitList(newList: List<PesananMasterWithDetail>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemPengirimanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pesanan: PesananMasterWithDetail) {
            binding.tvAlamat.text = pesanan.master.alamat
            binding.tvTotal.text = "Total: Rp${pesanan.details.sumOf { it.jumlah * it.hargaSatuan }}"

            binding.btnDone.setOnClickListener { onDone(pesanan.master) }
            binding.btnCancel.setOnClickListener { onCancel(pesanan.master) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPengirimanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size
}
