package com.example.luky_fresh_vegetables.Fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.example.luky_fresh_vegetables.Activity.DataBarangActivity
import com.example.luky_fresh_vegetables.Activity.Kategori_Activity
import com.example.luky_fresh_vegetables.Activity.Panduan_Activity
import com.example.luky_fresh_vegetables.Activity.Pesanan_Activity
import com.example.luky_fresh_vegetables.Activity.ProfileActivity
import com.example.luky_fresh_vegetables.Login.Login
import com.example.luky_fresh_vegetables.Login.SessionManager
import com.example.luky_fresh_vegetables.R
import com.example.luky_fresh_vegetables.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())


        updateProfileInfo()


        binding.ivProfil.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }


        binding.btnPanduan.setOnClickListener {
            startActivity(Intent(requireContext(), DataBarangActivity::class.java))
        }


        binding.btnKelas.setOnClickListener {
            startActivity(Intent(requireContext(), Kategori_Activity::class.java))
        }


        binding.btnEksplor.setOnClickListener {
            startActivity(Intent(requireContext(), Pesanan_Activity::class.java))
        }


        binding.btnExit.setOnClickListener {
            startActivity(Intent(requireContext(), Panduan_Activity::class.java))
        }

        return binding.root
    }


    private fun updateProfileInfo() {
        binding.tvMainUsername.text = sessionManager.getUsername()?.uppercase() ?: "USER"

        val photoUri = sessionManager.getPhotoUri()
        if (!photoUri.isNullOrEmpty()) {
            Glide.with(requireContext())
                .load(photoUri)
                .placeholder(R.drawable.ic_profil)
                .circleCrop()
                .into(binding.ivProfil)
        } else {
            binding.ivProfil.setImageResource(R.drawable.ic_profil)
        }
    }


    override fun onResume() {
        super.onResume()
        updateProfileInfo()
    }

    private fun logout() {
        sessionManager.logout()
        val intent = Intent(requireContext(), Login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
