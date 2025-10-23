package com.example.luky_fresh_vegetables.Adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail
import com.example.luky_fresh_vegetables.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private val list = mutableListOf<PesananMasterWithDetail>()

    // Event listener untuk hapus, akan dipanggil dari Fragment
    var onDeleteClickListener: ((PesananMasterWithDetail) -> Unit)? = null

    fun submitList(newList: List<PesananMasterWithDetail>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PesananMasterWithDetail) {
            val master = item.master

            // Format tanggal
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            val tanggal = try {
                formatter.format(Date(master.tanggalPesanan))
            } catch (e: Exception) {
                master.tanggalPesanan.toString()
            }

            binding.tvNamaPesanan.text = master.alamat
            binding.tvTanggalPesanan.text = tanggal

            // Status akhir
            val statusAkhir = when (master.finalStatus?.lowercase()) {
                "done" -> "Selesai"
                "cancel" -> "Dibatalkan"
                else -> "Tidak diketahui"
            }

            binding.tvStatusAkhir.text = "Status Akhir: $statusAkhir"
            binding.tvStatusAkhir.setTextColor(
                when (statusAkhir) {
                    "Selesai" -> Color.parseColor("#4CAF50")
                    "Dibatalkan" -> Color.parseColor("#F44336")
                    else -> Color.parseColor("#9E9E9E")
                }
            )

            // Hitung total harga
            val totalHarga = item.details.sumOf { it.hargaSatuan * it.jumlah }
            binding.tvTotalHarga.text = "Total: Rp$totalHarga"

            // Tombol hapus — hanya memicu callback (dialog ada di Fragment)
            binding.btnHapus.setOnClickListener {
                onDeleteClickListener?.invoke(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size
}
