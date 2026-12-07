package com.hxb.myandroidapp_1021.kotlin_relearn.scope_function

/**
 * 什么是作用域函数？
 *  作用域函数本质上都是接收一个 lambda 的普通函数，区别只有两点：lambda 里怎么引用对象，以及整个调用返回什么。
 *  引用对象有两种方式：作为 lambda 的接收者（用 this 访问），或作为 lambda 的参数（用 it 访问）。
 *  返回值也有两种：返回 lambda 最后一行的结果，或返回对象本身。
 *  这两点组合起来，就得到了五个最常用的作用域函数：let、run、with、apply、also。
 */
