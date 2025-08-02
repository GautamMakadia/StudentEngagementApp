package com.example.studentengagement.utils

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

fun <T> LifecycleOwner.collectStateFlow(
    state: StateFlow<T>,
    block: (T) -> Unit,
    lifecycle: Lifecycle.State = Lifecycle.State.STARTED
) {
    lifecycleScope.launch {
        this@collectStateFlow.repeatOnLifecycle(lifecycle) {
            state.collect {
                block(state.value)
            }
        }
    }
}