package com.example.luky_fresh_vegetables.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.luky_fresh_vegetables.Adapter.OrderAdapter
import com.example.luky_fresh_vegetables.Data.Entity.PesananMasterWithDetail
import com.example.luky_fresh_vegetables.ViewModel.PesananViewModel
import com.example.luky_fresh_vegetables.databinding.FragmentOrderBinding
import android.app.AlertDialog

class OrderFragment : Fragment() {

    private var _binding: FragmentOrderBinding? = null
    private val binding get() = _binding!!

    private lateinit var pesananViewModel: PesananViewModel
    private lateinit var adapter: OrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderBinding.inflate(inflater, container, false)

        pesananViewModel = ViewModelProvider(requireActivity())[PesananViewModel::class.java]

        setupRecyclerView()
        observePesanan()

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            onDelete = { master ->

                AlertDialog.Builder(requireContext())
                    .setTitle("Batalkan Pesanan?")
                    .setMessage("Apakah Anda yakin ingin membatalkan pesanan ini? Pesanan akan dipindahkan ke kotak masuk.")
                    .setPositiveButton("Ya") { _, _ ->
                        val updated = master.copy(status = "Cancel")
                        pesananViewModel.updateMaster(updated)
                    }
                    .setNegativeButton("Tidak", null)
                    .show()
            },
            onDetail = { pesananWithDetail ->
                val detailText = pesananWithDetail.details.joinToString("\n") {
                    "${it.namaBarang} - ${it.jumlah} x Rp${it.hargaSatuan} = Rp${it.jumlah * it.hargaSatuan}"
                }
                AlertDialog.Builder(requireContext())
                    .setTitle("Detail Pesanan")
                    .setMessage(detailText)
                    .setPositiveButton("OK", null)
                    .show()
            },
            onSend = { master ->
                val updated = master.copy(status = "Delivery")
                pesananViewModel.updateMaster(updated)
            }
        )

        binding.rvOrderList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrderList.adapter = adapter
    }

    private fun observePesanan() {
        pesananViewModel.allPesananWithDetail.observe(viewLifecycleOwner) { list ->
            val filtered = list.filter {
                it.master.status == "Pending" || it.master.status.isNullOrEmpty()
            }
            val sorted = filtered.sortedBy { it.master.id }
            adapter.submitList(sorted)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
