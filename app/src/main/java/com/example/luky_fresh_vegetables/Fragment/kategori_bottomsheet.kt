package com.example.luky_fresh_vegetables.Fragment

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import androidx.fragment.app.activityViewModels
import com.example.luky_fresh_vegetables.ViewModel.BarangViewModel
import com.example.luky_fresh_vegetables.databinding.FragmentKategoriBottomsheetBinding

class KategoriBottomSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentKategoriBottomsheetBinding? = null
    private val binding get() = _binding!!

    private val barangViewModel: BarangViewModel by activityViewModels()
    private var kategori: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        kategori = arguments?.getString(ARG_KATEGORI)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKategoriBottomsheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        kategori?.let { kat ->
            Log.d("KategoriBottomSheet", "Arg kategori: '$kat'")

            binding.tvJudul.text = "Daftar Barang - $kat"

            barangViewModel.getBarangByKategori(kat).observe(viewLifecycleOwner) { list ->
                Log.d("KategoriBottomSheet", "Result size=${list.size} untuk kategori='$kat'")
                list.forEach {
                    Log.d("KategoriBottomSheet", "Barang: ${it.namaSayur}, kategori=${it.kategoriSayur}")
                }

                binding.containerBarang.removeAllViews()

                if (list.isNotEmpty()) {
                    list.forEach { barang ->
                        val card = com.google.android.material.card.MaterialCardView(requireContext()).apply {
                            val params = ViewGroup.MarginLayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                            params.setMargins(0, 0, 0, 12)
                            layoutParams = params
                            radius = 18f
                            cardElevation = 4f
                            setCardBackgroundColor(android.graphics.Color.parseColor("#FAFAFA"))
                        }

                        val textView = TextView(requireContext()).apply {
                            text = """
                • ${barang.namaSayur}
                Kategori: ${barang.kategoriSayur}
                Harga: Rp${barang.hargaSayur}
                Jumlah: ${barang.jumlahbarang}
            """.trimIndent()
                            textSize = 16f
                            setPadding(32, 24, 32, 24)
                            setTextColor(android.graphics.Color.parseColor("#212121"))
                            typeface = resources.getFont(com.example.luky_fresh_vegetables.R.font.poppinsbold)
                        }

                        card.addView(textView)
                        binding.containerBarang.addView(card)
                    }
                } else {
                    val emptyTextView = TextView(requireContext()).apply {
                        text = "Tidak ada data untuk kategori \"$kat\""
                        textSize = 20f
                        setPadding(16, 16, 16, 16)
                        setTextColor(android.graphics.Color.GRAY)
                        gravity = android.view.Gravity.CENTER
                    }
                    binding.containerBarang.addView(emptyTextView)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_KATEGORI = "kategori"

        fun newInstance(kategori: String): KategoriBottomSheet {
            val fragment = KategoriBottomSheet()
            val args = Bundle().apply {
                putString(ARG_KATEGORI, kategori)
            }
            fragment.arguments = args
            return fragment
        }
    }
}
