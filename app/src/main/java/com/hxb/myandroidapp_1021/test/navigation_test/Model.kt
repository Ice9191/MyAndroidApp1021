package com.hxb.myandroidapp_1021.test.navigation_test

data class Item(val id: Int, val name: String, val confirmed: Boolean = false)

data class Order(val no: String, val items: List<Item>) {
    val done: Int
        get() = items.count { it.confirmed }
}