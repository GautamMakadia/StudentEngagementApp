package com.example.studentengagement

import android.util.Log
import androidx.camera.core.impl.LiveDataObservable
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.studentengagement.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainActivityViewModel : ViewModel() {

    private val _tag: MutableStateFlow<String> = MutableStateFlow("error")

    private val _sessions: MutableStateFlow<MutableList<Session>> = MutableStateFlow(mutableListOf())

    private val _activeSession: MutableStateFlow<Int> = MutableStateFlow(0)


    val activeSession: StateFlow<Int>
        get() = _activeSession

    val sessions: StateFlow<MutableList<Session>>
        get() = _sessions

    val tag: StateFlow<String>
        get() = _tag

    fun setTag(tag: String) {
        _tag.value = tag
    }

    fun setActiveSession(id: Int) {
        _activeSession.value = id
    }

    fun setSession(sessions: MutableList<Session>) {
        _sessions.value = sessions
    }


}