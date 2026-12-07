package com.hxb.myandroidapp_1021.test.navigation_test.demo

import android.widget.Button
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConfirmCounterViewModel : ViewModel() {
    private val _confirmed = MutableStateFlow(0)
    val confirmed: StateFlow<Int> = _confirmed.asStateFlow()

    fun confirmNext() {
        _confirmed.value += 1
    }
}

@Composable
fun ConfirmCounterScreen(vm: ConfirmCounterViewModel) {
    val confirmed by vm.confirmed.collectAsState()
    Column {
        Text("已确认：$confirmed")
        androidx.compose.material3.Button(onClick = { vm.confirmNext() }) {
            Text("确认")
        }
    }
}