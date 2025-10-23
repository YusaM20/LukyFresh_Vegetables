package com.example.luky_fresh_vegetables.Activity

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.luky_fresh_vegetables.Data.AppDatabase
import com.example.luky_fresh_vegetables.Login.Login
import com.example.luky_fresh_vegetables.Login.SessionManager
import com.example.luky_fresh_vegetables.databinding.ActivityProfileBinding
import com.example.luky_fresh_vegetables.databinding.CostumToastBinding
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var db: AppDatabase

    private var imageUri: Uri? = null
    private lateinit var imagePickerLauncher: ActivityResultLauncher<Intent>
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        db = AppDatabase.getDatabase(this)

        setupProfileData()
        setupLaunchers()
        setupListeners()
    }

    private fun setupProfileData() {
        val userId = sessionManager.getUserId()
        if (userId != -1) {
            db.userDao().getUserByIdLive(userId).observe(this) { user ->
                user?.let {
                    binding.etFullname.setText(it.name)
                    binding.etUsername.setText(it.username)
                    binding.etEmail.setText(it.email)
                    binding.etPhone.setText(it.phone)
                    binding.etProfileUsername.setText(it.username)
                    binding.etProfileEmail.setText(it.email)

                    if (!it.photoUri.isNullOrEmpty()) {
                        loadImageFromUri(Uri.parse(it.photoUri))
                    }
                }
            }
        }
    }

    private fun setupLaunchers() {
        imagePickerLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val data: Intent? = result.data
                    imageUri = data?.data
                    imageUri?.let { uri ->
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                        savePhotoToDatabase(uri)
                    }
                }
            }

        requestPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) openImageChooser()
                else showCustomToast("Izin dibutuhkan untuk mengakses galeri")
            }
    }

    private fun setupListeners() {
        // Tombol SIMPAN
        binding.btnSave.setOnClickListener {
            updateProfile()
        }

        // Tombol LOGOUT
        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(this, Login::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Klik foto → pilih dari galeri
        binding.imgPhotoProfile.setOnClickListener { checkAndOpenGallery() }
    }

    private fun updateProfile() {
        val newName = binding.etFullname.text.toString().trim()
        val newPhone = binding.etPhone.text.toString().trim()
        val newUsername = binding.etUsername.text.toString().trim()
        val newEmail = binding.etEmail.text.toString().trim()

        if (newName.isEmpty() || newUsername.isEmpty() || newEmail.isEmpty()) {
            showCustomToast("Isi semua kolom dengan benar")
            return
        }

        val userId = sessionManager.getUserId()
        if (userId == -1) {
            showCustomToast("User tidak ditemukan")
            return
        }

        lifecycleScope.launch {
            val user = db.userDao().getUserById(userId)
            if (user != null) {
                val updatedUser = user.copy(
                    name = newName,
                    username = newUsername,
                    email = newEmail,
                    phone = newPhone,
                    photoUri = imageUri?.toString() ?: user.photoUri
                )
                db.userDao().updateUser(updatedUser)
                sessionManager.saveLogin(updatedUser)
                showCustomToast("Profil berhasil diperbarui")
            }
        }
    }

    private fun savePhotoToDatabase(uri: Uri) {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        lifecycleScope.launch {
            val user = db.userDao().getUserById(userId)
            if (user != null) {
                val updatedUser = user.copy(photoUri = uri.toString())
                db.userDao().updateUser(updatedUser)
                sessionManager.saveLogin(updatedUser)
            }
        }
    }

    private fun checkAndOpenGallery() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            } else {
                openImageChooser()
            }
        } else {
            openImageChooser()
        }
    }

    private fun openImageChooser() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "image/*"
        intent.flags =
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        imagePickerLauncher.launch(intent)
    }

    private fun loadImageFromUri(uri: Uri) {
        try {
            val source = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.createSource(contentResolver, uri)
            } else {
                binding.imgPhotoProfile.setImageURI(uri)
                return
            }
            val bitmap = ImageDecoder.decodeBitmap(source)
            binding.imgPhotoProfile.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            showCustomToast("Gagal memuat gambar")
        }
    }

    private fun showCustomToast(message: String) {
        val toastBinding = CostumToastBinding.inflate(layoutInflater)
        toastBinding.tvToastMessage.text = message
        Toast(this).apply {
            duration = Toast.LENGTH_SHORT
            view = toastBinding.root
            show()
        }
    }
}
