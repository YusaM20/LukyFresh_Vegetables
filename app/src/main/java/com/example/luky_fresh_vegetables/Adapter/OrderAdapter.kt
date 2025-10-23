package com.example.luky_fresh_vegetables.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail
import com.example.luky_fresh_vegetables.databinding.ItemOrderBinding
import java.text.SimpleDateFormat
import java.util.*

class OrderAdapter(
    private val onDelete: (PesananMaster) -> Unit,
    private val onDetail: (PesananMasterWithDetail) -> Unit,
    private val onSend: (PesananMaster) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    private val orderList = mutableListOf<PesananMasterWithDetail>()

    fun submitList(newList: List<PesananMasterWithDetail>) {
        orderList.clear()
        orderList.addAll(newList)
        notifyDataSetChanged()
    }

    inner class OrderViewHolder(val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(orderWithDetail: PesananMasterWithDetail) {
            val master = orderWithDetail.master


            binding.tvAlamat.text = "Alamat: ${master.alamat}"

            val total = orderWithDetail.details.sumOf { it.jumlah * it.hargaSatuan }
            binding.tvTotal.text = "Total: Rp$total"


            val tanggalFormatted = master.tanggalPesanan?.let {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                sdf.format(Date(it))
            } ?: "-"
            binding.tvTanggal.text = "Tanggal: $tanggalFormatted"


            val statusRaw = master.status ?: "Pending"
            val statusText = statusRaw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            binding.tvStatus.text = statusText


            val ctx = binding.root.context
            val statusColor = when (statusRaw.lowercase(Locale.getDefault())) {
                "pending" -> ContextCompat.getColor(ctx, com.example.luky_fresh_vegetables.R.color.abu_muda)
                "active", "delivery", "dikirim" -> ContextCompat.getColor(ctx, com.example.luky_fresh_vegetables.R.color.sekunder)
                "done", "selesai" -> ContextCompat.getColor(ctx, com.example.luky_fresh_vegetables.R.color.ijo)
                "cancel", "canceled", "batal" -> ContextCompat.getColor(ctx, com.example.luky_fresh_vegetables.R.color.merah)
                else -> ContextCompat.getColor(ctx, com.example.luky_fresh_vegetables.R.color.abu_muda)
            }


            binding.tvStatus.background?.let { bg ->
                val wrapped = DrawableCompat.wrap(bg.mutate())
                DrawableCompat.setTint(wrapped, statusColor)
                binding.tvStatus.background = wrapped
            }

            binding.tvStatus.setTextColor(ContextCompat.getColor(ctx, com.example.luky_fresh_vegetables.R.color.white))


            binding.btnDetail.setOnClickListener { onDetail(orderWithDetail) }
            binding.btnDelete.setOnClickListener { onDelete(master) }
            binding.btnSend.setOnClickListener { onSend(master) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun getItemCount() = orderList.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orderList[position])
    }
}
