package com.example.luky_fresh_vegetables.Navbar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.luky_fresh_vegetables.Fragment.HistoryFragment
import com.example.luky_fresh_vegetables.Fragment.HomeFragment
import com.example.luky_fresh_vegetables.Fragment.InboxFragment
import com.example.luky_fresh_vegetables.Fragment.OrderFragment
import com.example.luky_fresh_vegetables.R
import com.qamar.curvedbottomnaviagtion.CurvedBottomNavigation

class Navbar : AppCompatActivity() {

    private lateinit var bottomNavigation: CurvedBottomNavigation
    private var activeFragment: Fragment? = null

    private val homeFragment = HomeFragment()
    private val orderFragment = OrderFragment()
    private val inboxFragment = InboxFragment()
    private val historyFragment = HistoryFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navbar)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupBottomNav()
        setupFragments()

        // Cek intent jika datang dari halaman pesanan
        val fragmentName = intent.getStringExtra("fragment")
        if (fragmentName == "order") {
            showFragment(orderFragment)
            bottomNavigation.show(2)
        } else {
            showFragment(homeFragment)
            bottomNavigation.show(1)
        }
    }

    private fun setupBottomNav() {
        bottomNavigation.add(CurvedBottomNavigation.Model(1, "Home", R.drawable.ic_home))
        bottomNavigation.add(CurvedBottomNavigation.Model(2, "Order", R.drawable.ic_pesanan))
        bottomNavigation.add(CurvedBottomNavigation.Model(3, "Inbox", R.drawable.ic_inbox))
        bottomNavigation.add(CurvedBottomNavigation.Model(4, "Riwayat", R.drawable.ic_history))

        bottomNavigation.setOnClickMenuListener {
            when (it.id) {
                1 -> showFragment(homeFragment)
                2 -> showFragment(orderFragment)
                3 -> showFragment(inboxFragment)
                4 -> showFragment(historyFragment)
            }
        }
    }

    private fun setupFragments() {
        // Preload semua fragment agar cepat berpindah tanpa reload
        supportFragmentManager.beginTransaction()
            .add(R.id.fragcontiner, homeFragment, "Home").hide(homeFragment)
            .add(R.id.fragcontiner, orderFragment, "Order").hide(orderFragment)
            .add(R.id.fragcontiner, inboxFragment, "Inbox").hide(inboxFragment)
            .add(R.id.fragcontiner, historyFragment, "History").hide(historyFragment)
            .commit()
    }

    private fun showFragment(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()

        if (activeFragment != null) transaction.hide(activeFragment!!)
        transaction.show(fragment).commit()

        activeFragment = fragment
    }
}

