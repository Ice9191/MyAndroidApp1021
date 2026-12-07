package com.hxb.myandroidapp_1021.kotlin_relearn.lambda_higherorder_function

val sum: (Int, Int) -> Int = { a, b -> a + b }

val greet: (String) -> String = { name -> "Hello, $name" }

val log: () -> Unit = { println("log") }

// 整个函数类型的值可以为null，要加一层括号
var callback: ((Int) -> Int)? = null

fun main() {
    println(sum(1, 2))
    println(greet("Kotlin"))
    log()

    callback = { it * 2 }
    // callback可能为null，用安全调用?.invoke
    println(callback?.invoke(2))
}