package com.hxb.myandroidapp_1021.rfid_write.domain

interface RfidWriteRepository {
    suspend fun writeUserAndVerify(request: TagWriteRequest): ByteArray
}