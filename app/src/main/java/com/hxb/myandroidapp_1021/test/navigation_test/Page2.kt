package com.hxb.myandroidapp_1021.test.navigation_test

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedViewModel : ViewModel() {
    private val _orders = MutableStateFlow(
        listOf(Order("SO-001", listOf(Item(1, "明细A"), Item(2, "明细B"), Item(3, "明细C"))))
    )
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private var _currentNo: String? = null
    val currentNo: String?
        get() = _currentNo

    fun selectOrder(no: String) {
        _currentNo = no
    }

    fun confirmNext() {
        val no = _currentNo ?: return
        _orders.value = _orders.value.map { order ->
            if (order.no != no) order
            else {
                val first = order.items.firstOrNull { !it.confirmed }
                if (first == null) order
                else order.copy(items = order.items.map { item ->
                    if (item.id == first.id) item.copy(confirmed = true) else item
                })
            }
        }
    }
}

// 页面
@Composable
fun ListScreenB(nav: NavController, vm: SharedViewModel) {
    val orders by vm.orders.collectAsState()
    Column(Modifier.padding(16.dp)) {
        orders.forEach { order ->
            Button(onClick = {
                vm.selectOrder(order.no)
                nav.navigate("confirm")
            }) {
                Text("${order.no}  ${order.done}/${order.items.size}")
            }
        }
    }
}

@Composable
fun ConfirmScreenB(nav: NavController, vm: SharedViewModel) {
    val orders by vm.orders.collectAsState()
    val order = orders.firstOrNull { it.no == vm.currentNo }
    Column(Modifier.padding(16.dp)) {
        Text("${vm.currentNo}  ${order?.done ?: 0}/${order?.items?.size ?: 0}")
        order?.items?.forEach {
            Text("${it.id} ${it.name} ${if (it.confirmed) "已确认" else "待确认"}")
        }
        Button(onClick = { vm.confirmNext() }) { Text("确认下一条") }
        Button(onClick = { nav.popBackStack() }) { Text("返回") }
    }
}

// 导航
@Composable
fun AppB() {
    val nav = rememberNavController()
    val shared: SharedViewModel = viewModel()
    NavHost(nav, startDestination = "list") {
        composable("list") { ListScreenB(nav, shared) }
        composable("confirm") { ConfirmScreenB(nav, shared) }
    }
}