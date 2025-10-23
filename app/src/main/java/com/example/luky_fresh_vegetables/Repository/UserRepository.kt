package com.example.luky_fresh_vegetables.Repository

import com.example.luky_fresh_vegetables.Data.Dao.UserDao
import com.example.luky_fresh_vegetables.Data.Entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val userDao: UserDao) {

    suspend fun registerUser(user: User): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val existingUser = userDao.checkUserExist(user.username, user.email)
                if (existingUser != null) {
                    false
                } else {
                    userDao.insertUser(user)
                    true
                }
            } catch (e: Exception) {
                false
            }
        }
    }

    suspend fun loginUser(username: String, password: String): User? {
        return withContext(Dispatchers.IO) {
            userDao.loginUser(username, password)
        }
    }

    suspend fun getAllUsers(): List<User> {
        return withContext(Dispatchers.IO) {
            userDao.getAllUsers()
        }
    }
}