package com.hxb.myandroidapp_1021.rfid_write.data

import com.hxb.myandroidapp_1021.rfid_write.domain.RfidWriteRepository
import com.hxb.myandroidapp_1021.rfid_write.domain.StorageArea
import com.hxb.myandroidapp_1021.rfid_write.domain.TagWriteRequest
import com.seuic.uhf.UHFService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class RfidWriteRepositoryImpl(
    private val device: UHFService,
    private val deviceDispatcher: CoroutineDispatcher
) : RfidWriteRepository {
    override suspend fun writeUserAndVerify(request: TagWriteRequest): ByteArray =
        withContext(deviceDispatcher) {
            require(request.storageArea == StorageArea.USER) { "请选择 User 区" }
            check(device.isOpen) { "UHF 模块未打开" }
            val bank = 3
            val offset = 0
            val length = request.data.size
            val written = device.writeTagData(
                request.targetId,
                request.accessPassword,
                bank,
                offset,
                length,
                request.data
            )
            check(written) { "User 区写入失败" }
            val readBack = ByteArray(length)
            val read = device.readTagData(
                request.targetId,
                request.accessPassword,
                bank,
                offset,
                length,
                readBack
            )
            check(read) { "写入已返回成功，但回读失败" }
            check(readBack.contentEquals(request.data)) { "回读数据与写入内容不一致" }
            readBack
        }
}