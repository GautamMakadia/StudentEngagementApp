package com.example.studentengagement.local_db

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query


@Entity
data class User(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "firstname") var firstName: String,
    @ColumnInfo(name = "midname") var midName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
    @ColumnInfo(name = "create_time") var create_time: String,
    @ColumnInfo(name = "email") var email: String,
    @ColumnInfo(name = "last_login") var last_login: String,
    @ColumnInfo(name = "phone") var phone: String,
    @ColumnInfo(name = "role") var role: String,
)

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addUser(user: User)

    @Query("SELECT * FROM user where uid = :uid")
    fun findUserById(uid: Int): User
}