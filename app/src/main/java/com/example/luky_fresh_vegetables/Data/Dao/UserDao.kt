package com.example.luky_fresh_vegetables.Data.Dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.luky_fresh_vegetables.Data.Entity.User

    @Dao
    interface UserDao {

        @Insert(onConflict = OnConflictStrategy.ABORT)
        suspend fun register(user: User)

        @Query("SELECT * FROM User WHERE (username = :usernameOrEmail OR email = :usernameOrEmail) AND password = :password LIMIT 1")
        suspend fun login(usernameOrEmail: String, password: String): User?

        @Query("SELECT * FROM User WHERE email = :email LIMIT 1")
        suspend fun getUserByEmail(email: String): User?

        @Query("SELECT * FROM User WHERE username = :username LIMIT 1")
        suspend fun getUserByUsername(username: String): User?

        @Query("SELECT * FROM User")
        suspend fun getAllUsers(): List<User>

        @Insert(onConflict = OnConflictStrategy.ABORT)
        suspend fun insertUser(user: User)

        @Query("SELECT EXISTS(SELECT 1 FROM User WHERE email = :email OR username = :username)")
        suspend fun checkUserExist(email: String, username: String): Boolean

        @Query("SELECT * FROM User WHERE (username = :usernameOrEmail OR email = :usernameOrEmail) AND password = :password LIMIT 1")
        suspend fun loginUser(usernameOrEmail: String, password: String): User?

        @Query("SELECT * FROM User WHERE user_id = :id")
        suspend fun getUserById(id: Int): User?

        @Query("SELECT * FROM User WHERE user_id = :id LIMIT 1")
        fun getUserByIdLive(id: Int): LiveData<User>

        @Update
        suspend fun updateUser(user: User)

        @Delete
        suspend fun deleteUser(user: User)

        @Query("DELETE FROM User")
        suspend fun deleteAllUsers()
    }
