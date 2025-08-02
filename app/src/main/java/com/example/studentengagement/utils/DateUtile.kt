package com.example.studentengagement.utils

import android.text.format.DateFormat
import java.util.Date

fun Long.createDate(): String {
    return DateFormat.format("d EEEE, M yyyy", Date(this)).toString()
}