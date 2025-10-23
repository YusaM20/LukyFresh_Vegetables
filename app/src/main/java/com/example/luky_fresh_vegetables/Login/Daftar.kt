package com.example.luky_fresh_vegetables.Login

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.luky_fresh_vegetables.Data.AppDatabase
import com.example.luky_fresh_vegetables.Data.Dao.UserDao
import com.example.luky_fresh_vegetables.Data.Entity.User
import com.example.luky_fresh_vegetables.databinding.ActivityDaftarBinding
import com.example.luky_fresh_vegetables.databinding.CostumToastBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Daftar : AppCompatActivity() {

    private lateinit var binding: ActivityDaftarBinding
    private lateinit var userDao: UserDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = AppDatabase.getDatabase(this)
        userDao = db.userDao()

        binding.btnBack.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnRegisLogin.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
            finish()
        }
        binding.btnRegisRegister.setOnClickListener {
            val name = binding.edtRegisNama.text.toString().trim()
            val username = binding.edtRegisUsername.text.toString().trim()
            val email = binding.edtRegisEmail.text.toString().trim()
            val password = binding.edtRegisPassword.text.toString().trim()

            if (!validateInput(username, email, password)) return@setOnClickListener

            lifecycleScope.launch {
                val existingEmail = userDao.getUserByEmail(email)
                val existingUsername = userDao.getUserByUsername(username)

                if (existingEmail != null) {
                    withContext(Dispatchers.Main) {
                        binding.edtRegisEmail.error = "Email sudah terdaftar"
                        showCustomToast("Email sudah terdaftar")
                    }
                } else if (existingUsername != null) {
                    withContext(Dispatchers.Main) {
                        binding.edtRegisUsername.error = "Username sudah terdaftar"
                        showCustomToast("Username sudah terdaftar")
                    }
                } else {
                    val user = User(
                        name = name,
                        username = username,
                        email = email,
                        password = password

                    )
                    userDao.register(user)

                    withContext(Dispatchers.Main) {
                        showCustomToast("Registrasi berhasil!")
                        val intent = Intent(this@Daftar, Login::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            }
        }
    }

    private fun validateInput(username: String, email: String, password: String): Boolean {
        if (username.isEmpty() || username.length < 3) {
            binding.edtRegisUsername.error = "Username minimal 3 karakter"
            showCustomToast("Username minimal 3 karakter")
            return false
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.edtRegisEmail.error = "Format email tidak valid"
            showCustomToast("Format email tidak valid")
            return false
        }
        if (password.isEmpty() || password.length < 6) {
            binding.edtRegisPassword.error = "Password minimal 6 karakter"
            showCustomToast("Password minimal 6 karakter")
            return false
        }
        return true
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
