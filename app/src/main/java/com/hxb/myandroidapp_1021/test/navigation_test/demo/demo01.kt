package com.hxb.myandroidapp_1021.test.navigation_test.demo

val items = listOf(
    _root_ide_package_.com.hxb.myandroidapp_1021.test.navigation_test.Item(1, "Item A"),
    _root_ide_package_.com.hxb.myandroidapp_1021.test.navigation_test.Item(2, "Item B"),
    _root_ide_package_.com.hxb.myandroidapp_1021.test.navigation_test.Item(3, "Item C"),
)
val order = _root_ide_package_.com.hxb.myandroidapp_1021.test.navigation_test.Order("SO-101", items)

val confirmedB = items[1].copy(confirmed = true)

val updatedItems = items.map { item ->
    if (item.id == confirmedB.id) confirmedB else item
}

val updatedOrder = order.copy(items = updatedItems)

val done = items.count { it.confirmed }
val next = items.firstOrNull { !it.confirmed }

val updatedDone = updatedItems.count { it.confirmed }
val updatedNext = updatedItems.firstOrNull { it.confirmed }

fun main() {
    println(updatedItems)
    println(updatedOrder)
    println(done)
    println(next)
    println(updatedDone)
    println(updatedNext)
}