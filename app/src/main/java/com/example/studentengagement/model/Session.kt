package com.example.studentengagement.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


open class Session {
    @SerializedName("id")
    @Expose
    val id: Int? = null

    @SerializedName("user_id")
    @Expose
    val userId: Int? = null

    @SerializedName("venue_id")
    @Expose
    val venueId: Int? = null

    @SerializedName("punch_in_time")
    @Expose
    val punchInTime: String? = null

    @SerializedName("punch_out_time")
    @Expose
    val punchOutTime: String? = null

    @SerializedName("duration")
    @Expose
    val duration: String? = null

    @SerializedName("is_active")
    @Expose
    val isActive: Boolean = true
}