package com.example.studentengagement.repo

import com.example.studentengagement.model.Session
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query


class SessionResponse: Session() {
    @SerializedName("sessions")
    @Expose
    var sessions: List<Session> = emptyList()
}

interface SessionService {
    @FormUrlEncoded
    @POST(value = "session")
    suspend fun register(
        @Field(value = "uid") uid: Int,
        @Field("venue_id") vid: Int,
        @Field("desc") desc: String = ""
    ): Response<SessionResponse>


    @FormUrlEncoded
    @PUT(value = "session")
    suspend fun closeSession(
        @Field("id") id: Int
    ): Response<SessionResponse>


    @GET(value = "session/user/{uid}")
    suspend fun getAllSessionByUser(
        @Path("uid") uid: Int
    ): Response<SessionResponse>

    @GET(value = "session/user/{uid}")
    suspend fun getSessionByUserAndDate(
        @Path("uid") uid: Int,
        @Query("date") date: Long
    ): Response<SessionResponse>
}