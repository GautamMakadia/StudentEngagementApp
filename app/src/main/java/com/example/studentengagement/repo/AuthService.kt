package com.example.studentengagement.repo

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

class Error {
    var message: String? = null
}

open class AuthResponse {
    @SerializedName("id")
    var id: Int? = null
    @SerializedName("message")
    var message: String? = null
}

class User  {
    @SerializedName("id")
    @Expose
    var id: String? = null

    @SerializedName("email")
    @Expose
    var email: String? = null
    @SerializedName("password")
    @Expose
    var password: String? = null
    @SerializedName("last_login")
    @Expose
    var lastLogin: String? = null
    @SerializedName("phone")
    @Expose
    var phone: String? = null
    @SerializedName("firstname")
    @Expose
    var firstName: String? = null
    @SerializedName("midname")
    @Expose
    var midName: String? = null
    @SerializedName("role")
    @Expose
    var role: String? = null
    @SerializedName("lastname")
    @Expose
    var lastName: String? = null
    @SerializedName("create_time")
    @Expose
    var createTime: String? = null
}

class Detail {
    @SerializedName("message")
    @Expose
    var message: String? = null
}

class LoginResponse : AuthResponse(){

    @SerializedName("user")
    @Expose
    var user: User? = null

}

interface AuthService {

    @FormUrlEncoded
    @POST(value = "auth/login")
    suspend fun login(
        @Field(value = "id") id: Int,
        @Field("password") password: String
    ): Response<LoginResponse>

}