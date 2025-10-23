package com.example.luky_fresh_vegetables.Fragment

import android.app.AlertDialog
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
import com.example.luky_fresh_vegetables.databinding.FragmentStatusBinding
import java.text.SimpleDateFormat
import java.util.*

class StatusFragment : Fragment() {

    private var _binding: FragmentStatusBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PesananViewModel
    private lateinit var adapter: OrderAdapter
    private var statusType: String? = null

    companion object {
        fun newInstance(status: String): StatusFragment {
            val fragment = StatusFragment()
            val args = Bundle()
            args.putString("status", status)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusType = arguments?.getString("status")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatusBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(requireActivity())[PesananViewModel::class.java]

        setupRecyclerView()
        observeData()

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            onDelete = { master ->
                when (statusType) {

                    "active" -> {
                        viewModel.updateMaster(
                            master.copy(
                                status = "Cancel",
                                finalStatus = "",
                                tanggalPesanan = master.tanggalPesanan
                            )
                        )
                    }


                    "done" -> {
                        AlertDialog.Builder(requireContext())
                            .setTitle("Pindahkan ke Riwayat?")
                            .setMessage("Pesanan ini akan dipindahkan ke Riwayat. Apakah Anda yakin?")
                            .setPositiveButton("Ya") { _, _ ->
                                viewModel.updateMaster(
                                    master.copy(
                                        status = "History",
                                        finalStatus = "Done",
                                        tanggalPesanan = master.tanggalPesanan
                                    )
                                )
                            }
                            .setNegativeButton("Batal", null)
                            .show()
                    }


                    "cancel" -> {
                        AlertDialog.Builder(requireContext())
                            .setTitle("Pindahkan ke Riwayat?")
                            .setMessage("Pesanan yang dibatalkan akan dipindahkan ke Riwayat. Lanjutkan?")
                            .setPositiveButton("Ya") { _, _ ->
                                viewModel.updateMaster(
                                    master.copy(
                                        status = "History",
                                        finalStatus = "Cancel",
                                        tanggalPesanan = master.tanggalPesanan
                                    )
                                )
                            }
                            .setNegativeButton("Batal", null)
                            .show()
                    }
                }
            },

            onDetail = { pesananWithDetail ->
                showDetailDialog(pesananWithDetail)
            },

            onSend = { master ->
                val nextStatus = when (master.status) {
                    "Pending", "", null -> "Delivery"
                    "Delivery" -> "Done"
                    else -> master.status
                }
                viewModel.updateMaster(
                    master.copy(
                        status = nextStatus,
                        tanggalPesanan = master.tanggalPesanan
                    )
                )
            }
        )

        binding.rvStatus.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStatus.adapter = adapter
    }

    private fun observeData() {
        viewModel.allPesananWithDetail.observe(viewLifecycleOwner) { list ->
            val filtered = when (statusType) {
                "active" -> list.filter {
                    it.master.status.equals("Pending", true) ||
                            it.master.status.equals("Delivery", true)
                }
                "done" -> list.filter { it.master.status.equals("Done", true) }
                "cancel" -> list.filter { it.master.status.equals("Cancel", true) }
                else -> emptyList()
            }

            adapter.submitList(filtered)
            binding.tvEmpty.visibility =
                if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showDetailDialog(order: PesananMasterWithDetail) {
        val detailText = order.details.joinToString("\n") {
            "- ${it.namaBarang}: ${it.jumlah} x Rp${it.hargaSatuan} = Rp${it.jumlah * it.hargaSatuan}"
        }

        val formattedDate = formatTanggal(order.master.tanggalPesanan)

        val message = """
            Alamat: ${order.master.alamat}
            Tanggal Pesanan: $formattedDate
            
            Detail Barang:
            $detailText
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("Detail Pesanan")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun formatTanggal(timestamp: Long): String {
        val date = Date(timestamp)
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        return formatter.format(date)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
