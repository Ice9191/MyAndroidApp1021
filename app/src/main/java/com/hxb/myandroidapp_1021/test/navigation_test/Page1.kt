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
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hxb.myandroidapp_1021.test.navigation_test.FakeRepo.orders
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

object FakeRepo {
    private val _orders = MutableStateFlow(
        listOf(Order("SO-001", listOf(Item(1, "明细A"), Item(2, "明细B"), Item(3, "明细C"))))
    )
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun confirmItem(orderNo: String, itemId: Int) {
        _orders.value = _orders.value.map { order ->
            if (order.no == orderNo) {
                order.copy(items = order.items.map { item ->
                    if (item.id == itemId) item.copy(confirmed = true) else item
                })
            } else order
        }
    }
}

class ListViewModel : ViewModel() {
    val orders: StateFlow<List<Order>> = FakeRepo.orders
}

class ConfirmViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    val orderNo: String = savedStateHandle["orderNo"]!!

    val items: StateFlow<List<Item>> = orders.map { list ->
        list.first { it.no == orderNo }.items
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun confirmNext() {
        val first = items.value.firstOrNull { !it.confirmed } ?: return
        FakeRepo.confirmItem(orderNo, first.id)
    }
}

// 页面
@Composable
fun ListScreenA(nav: NavController, vm: ListViewModel = viewModel()) {
    val orders by vm.orders.collectAsState()
    Column(Modifier.padding(16.dp)) {
        orders.forEach { order ->
            Button(onClick = { nav.navigate("confirm/${order.no}") }) {
                Text("${order.no}  ${order.done}/${order.items.size}")
            }
        }
    }
}

@Composable
fun ConfirmScreenA(nav: NavController, vm: ConfirmViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    Column(Modifier.padding(16.dp)) {
        Text("${vm.orderNo}  ${items.count { it.confirmed }}/${items.size}")
        items.forEach { Text("${it.id} ${it.name} ${if (it.confirmed) "已确定" else "待确认"}") }
        Button(onClick = { vm.confirmNext() }) { Text("确认下一条") }
        Button(onClick = { nav.popBackStack() }) { Text("返回") }
    }
}

// 导航
@Composable
fun AppA() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "list") {
        composable("list") { ListScreenA(nav) }
        composable("confirm/{orderNo}") { ConfirmScreenA(nav) }
    }
}