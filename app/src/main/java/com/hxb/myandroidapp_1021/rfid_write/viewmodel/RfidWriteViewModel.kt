package com.hxb.myandroidapp_1021.rfid_write.viewmodel

import androidx.lifecycle.ViewModel
import com.hxb.myandroidapp_1021.rfid_write.models.StorageArea
import com.hxb.myandroidapp_1021.rfid_write.models.WriteUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * RFID 写入页界面状态：本轮只保存表单输入，写入、回读与扫描未接入。
 */
class RfidWriteViewModel : ViewModel() {
    private val _state = MutableStateFlow(WriteUiState())
    val state: StateFlow<WriteUiState> = _state.asStateFlow()

    fun onDataChange(value: String) {
        _state.value = _state.value.copy(dataInput = value)
    }

    fun onTargetSelect(epc: String) {
        val current = _state.value
        // 只接受当前盘存列表内的标签，操作进行中不切换
        if (current.isBusy || current.scannedTags.none { it.epc == epc }) return
        if (current.selectedTargetEpc == epc) return
        // 切换目标标签时清空回读结果，避免错认
        _state.value = current.copy(selectedTargetEpc = epc, readResult = null)
    }

    fun onStorageAreaChange(area: StorageArea) {
        val current = _state.value
        if (current.storageArea == area) return
        // 切换存储区时清空回读结果，避免错认
        _state.value = current.copy(storageArea = area, readResult = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(accessPassword = value)
    }

    fun onPowerChange(value: Int) {
        _state.value = _state.value.copy(powerDbm = value)
    }

    fun onMessageShown() {
        _state.value = _state.value.copy(message = null)
    }
}
