package com.hxb.myandroidapp_1021.rfid_write.domain

class TagWriteRequest(
    val targetId: ByteArray,
    val storageArea: StorageArea,
    val accessPassword: ByteArray,
    val data: ByteArray
) {
    init {
        require(targetId.isNotEmpty()) { "请先选择目标标签" }
        require(accessPassword.size == 4) { "访问密码必须是 4 字节" }
        require(data.isNotEmpty() && data.size % 2 == 0) { "待写入数据必须是非空的偶数字节" }
    }
}