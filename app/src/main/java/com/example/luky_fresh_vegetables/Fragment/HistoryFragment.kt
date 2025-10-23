package com.example.luky_fresh_vegetables.Fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.luky_fresh_vegetables.Adapter.HistoryAdapter
import com.example.luky_fresh_vegetables.ViewModel.PesananViewModel
import com.example.luky_fresh_vegetables.databinding.FragmentHistoryBinding
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PesananViewModel
    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(requireActivity())[PesananViewModel::class.java]

        setupRecyclerView()
        observeData()
        setupDeleteListener()

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter()
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter
    }

    private fun observeData() {
        viewModel.allPesananWithDetail.observe(viewLifecycleOwner) { list ->
            val filtered = list.filter { it.master.status == "History" }
            adapter.submitList(filtered)

            binding.tvEmptyHistory.visibility =
                if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupDeleteListener() {
        adapter.onDeleteClickListener = { item ->
            AlertDialog.Builder(requireContext())
                .setTitle("Hapus Riwayat")
                .setMessage("Apakah Anda yakin ingin menghapus riwayat pesanan ini?")
                .setPositiveButton("Ya") { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        viewModel.deleteMaster(item.master)
                        Toast.makeText(
                            requireContext(),
                            "Riwayat berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
