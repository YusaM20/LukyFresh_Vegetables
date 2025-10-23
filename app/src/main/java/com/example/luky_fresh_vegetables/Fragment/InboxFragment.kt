package com.example.luky_fresh_vegetables.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.luky_fresh_vegetables.databinding.FragmentInboxBinding
import com.google.android.material.tabs.TabLayoutMediator

class InboxFragment : Fragment() {

    private var _binding: FragmentInboxBinding? = null
    private val binding get() = _binding!!


    private val tabTitles = arrayOf("Active", "Done", "Cancel")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInboxBinding.inflate(inflater, container, false)


        val pagerAdapter = InboxPagerAdapter(this)
        binding.viewPagerInbox.adapter = pagerAdapter


        TabLayoutMediator(binding.tabLayoutInbox, binding.viewPagerInbox) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private inner class InboxPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = tabTitles.size

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> StatusFragment.newInstance("active")
                1 -> StatusFragment.newInstance("done")
                2 -> StatusFragment.newInstance("cancel")
                else -> StatusFragment.newInstance("active")
            }
        }
    }
}



