package com.example.luky_fresh_vegetables.Login

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.luky_fresh_vegetables.Data.AppDatabase
import com.example.luky_fresh_vegetables.Data.Dao.UserDao
import com.example.luky_fresh_vegetables.Navbar.Navbar
import com.example.luky_fresh_vegetables.Repository.UserRepository
import com.example.luky_fresh_vegetables.Viewmodel.AuthViewModel
import com.example.luky_fresh_vegetables.Viewmodel.AuthViewModelFactory
import com.example.luky_fresh_vegetables.databinding.ActivityLoginBinding
import com.example.luky_fresh_vegetables.databinding.CostumToastBinding
import kotlinx.coroutines.launch

class Login : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var userDao: UserDao
    private lateinit var viewModel: AuthViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // kalau user sudah login, langsung ke Navbar
        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, Navbar::class.java))
            finish()
            return
        }

        userDao = AppDatabase.getDatabase(this).userDao()
        val repository = UserRepository(userDao)
        viewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(repository)
        )[AuthViewModel::class.java]

        // tombol login
        binding.btnLogin.setOnClickListener {
            val usernameOrEmail = binding.edtLoginUsername.text.toString().trim()
            val password = binding.edtLoginPassword.text.toString().trim()

            if (usernameOrEmail.isEmpty() || password.isEmpty()) {
                showCustomToast("Isi semua field!")
            } else {
                binding.progressBar.visibility = View.VISIBLE
                lifecycleScope.launch {
                    val user = userDao.loginUser(usernameOrEmail, password)
                    runOnUiThread {
                        binding.progressBar.visibility = View.GONE
                        if (user != null) {
                            // simpan full data user (termasuk photoUri) ke session
                            sessionManager.saveLogin(user)

                            showCustomToast("Login berhasil, Selamat datang ${user.name}")
                            startActivity(Intent(this@Login, Navbar::class.java))
                            finish()
                        } else {
                            showCustomToast("Username/Email atau Password salah")
                        }
                    }
                }
            }
        }

        // tombol ke daftar
        binding.btnLoginRegister.setOnClickListener {
            startActivity(Intent(this, Daftar::class.java))
        }

        // tombol lupa password
        binding.btnLupaPw.setOnClickListener {
            startActivity(Intent(this, ResetPassword::class.java))
        }
    }

    private fun showCustomToast(message: String) {
        val toastBinding = CostumToastBinding.inflate(LayoutInflater.from(this))
        toastBinding.tvToastMessage.text = message

        with(Toast(this)) {
            duration = Toast.LENGTH_SHORT
            view = toastBinding.root
            show()
        }
    }
}
