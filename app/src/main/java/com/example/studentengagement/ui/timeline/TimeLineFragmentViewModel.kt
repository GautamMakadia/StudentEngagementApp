package com.example.studentengagement.ui.timeline

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentengagement.StudentEngagement
import com.example.studentengagement.lib.RetrofitInstance
import com.example.studentengagement.model.Session
import com.example.studentengagement.repo.SessionService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.create

class TimeLineFragmentViewModel : ViewModel() {
    private val _sessions = MutableStateFlow<List<Session>>(emptyList())

    val session: StateFlow<List<Session>>
        get() = _sessions

    private fun setSession(session: List<Session>) {
        _sessions.value = session
    }

    private val sessionService: SessionService = RetrofitInstance.retrofitService.create()

    fun fetchSessions(date: Long) {
        viewModelScope.launch {
            Log.d("TimeLineViewModel", "Fetching session ${StudentEngagement.uid}")

            try {
                val res = sessionService.getSessionByUserAndDate(StudentEngagement.uid!!, date)

                Log.d("TimeLineViewModel", "Fetching session responce.")
                val body = res.body()
                when {
                    res.code() == 200 -> {
                        if  (body != null) {
                            setSession(body.sessions)
                        }
                    }

                    else -> {
                        Log.d("TimeLine", "HTTP Error")
                    }
                }
            } catch (e: Exception) {
                Log.e("TimelineFragmentViewModel", e.message!!)
            }


        }
    }
}