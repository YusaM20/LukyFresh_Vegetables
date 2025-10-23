package com.example.luky_fresh_vegetables.Login

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.luky_fresh_vegetables.Data.AppDatabase
import com.example.luky_fresh_vegetables.Data.Dao.UserDao
import com.example.luky_fresh_vegetables.R
import com.example.luky_fresh_vegetables.databinding.ActivityResetPasswordBinding
import com.example.luky_fresh_vegetables.databinding.CostumToastBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResetPassword : AppCompatActivity() {

    private lateinit var binding: ActivityResetPasswordBinding
    private lateinit var userDao: UserDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = AppDatabase.getDatabase(this)
        userDao = db.userDao()

        binding.btnBackPass.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnResetPassword.setOnClickListener {
            val username = binding.edtResetEmail.text.toString().trim()
            val newPassword = binding.edtResetPassword.text.toString().trim()
            val confirmPassword = binding.edtResetConfirmPassword.text.toString().trim()

            if (username.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                showCustomToast("Semua field harus diisi")
            } else {
            resetPassword(username, newPassword, confirmPassword)
            }
        }
    }

    private fun resetPassword(username: String, newPassword: String, confirmPassword: String) {
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) {
                userDao.getUserByUsername(username)
            }
            if (user != null) {
                user.password = newPassword
                withContext(Dispatchers.IO) {
                    userDao.updateUser(user)
                }
                showCustomToast("Password berhasil diubah")
                finish()
            } else {
                showCustomToast("Username tidak ditemukan")
            }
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