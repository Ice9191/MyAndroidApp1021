package com.hxb.myandroidapp_1021.rfid_write.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.rfid_write.models.StorageArea
import com.hxb.myandroidapp_1021.rfid_write.models.TagInfo
import com.hxb.myandroidapp_1021.rfid_write.models.WriteRequest
import com.hxb.myandroidapp_1021.rfid_write.models.WriteUiState
import com.hxb.myandroidapp_1021.ui.theme.MyAndroidApp1021Theme
import kotlin.math.roundToInt

/**
 * RFID 标签写入测试页（只做界面，写入、回读与扫描未接）
 * 状态与事件由入口传入，表单数据来自 RfidWriteViewModel。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RfidWriteScreen(
    state: WriteUiState = WriteUiState(),
    onScan: () -> Unit = {},
    onWrite: () -> Unit = {},
    onRead: () -> Unit = {},
    onDataChange: (String) -> Unit = {},
    onStorageAreaChange: (StorageArea) -> Unit = {},
    onTargetSelect: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onPowerChange: (Int) -> Unit = {},
    onMessageShown: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // 一次性提示：显示后通知外部清空 message
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message.text)
        onMessageShown()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("RFID 标签写入") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DeviceCard(state)
            TargetCard(state, onScan)
            ParameterCard(
                state = state,
                onDataChange = onDataChange,
                onStorageAreaChange = onStorageAreaChange,
                onTargetSelect = onTargetSelect,
                onPasswordChange = onPasswordChange,
                onPowerChange = onPowerChange
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onWrite,
                    enabled = state.canWrite,
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isWriting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (state.isWriting) "写入中…" else "写入标签")
                }
                OutlinedButton(
                    onClick = onRead,
                    enabled = state.canRead,
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isReading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (state.isReading) "回读中…" else "回读")
                }
            }
            // 回读结果只读展示，未回读时保持占位
            OutlinedTextField(
                value = state.readResult.orEmpty(),
                onValueChange = {},
                label = { Text("回读结果（只读）") },
                placeholder = { Text("暂无回读结果") },
                readOnly = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DeviceCard(state: WriteUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("UHF 设备", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (state.deviceReady) "已就绪" else "未就绪",
                    color = if (state.deviceReady) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(
                text = "当前功率 ${state.powerDbm} dBm",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TargetCard(state: WriteUiState, onScan: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("目标标签", style = MaterialTheme.typography.titleSmall)
            Button(onClick = onScan, enabled = state.canScan) {
                if (state.isScanning) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (state.isScanning) "扫描中…" else "扫描标签")
            }
            val tag = state.targetTag
            if (tag == null) {
                Text(
                    text = "尚未选择目标标签，扫描后在「读写参数」中选择",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("EPC：${tag.epc}", fontSize = 13.sp)
                Text(
                    text = "RSSI ${tag.rssi} dBm · 读取 ${tag.readCount} 次 · ${tag.epcByteLength} 字节",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ParameterCard(
    state: WriteUiState,
    onDataChange: (String) -> Unit,
    onStorageAreaChange: (StorageArea) -> Unit,
    onTargetSelect: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPowerChange: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("读写参数", style = MaterialTheme.typography.titleSmall)
            TargetTagSelector(
                tags = state.scannedTags,
                selectedEpc = state.selectedTargetEpc,
                enabled = !state.isBusy,
                onSelect = onTargetSelect
            )
            Text("存储区", fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                StorageAreaOption(
                    text = "User 区",
                    selected = state.storageArea == StorageArea.USER,
                    onClick = { onStorageAreaChange(StorageArea.USER) }
                )
                StorageAreaOption(
                    text = "EPC 区",
                    selected = state.storageArea == StorageArea.EPC,
                    onClick = { onStorageAreaChange(StorageArea.EPC) }
                )
            }
            OutlinedTextField(
                value = state.dataInput,
                onValueChange = onDataChange,
                label = { Text("数据内容") },
                placeholder = {
                    Text(
                        if (state.storageArea == StorageArea.USER) "User 区待写入的数据"
                        else "EPC 区待写入的数据"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.accessPassword,
                onValueChange = onPasswordChange,
                label = { Text("访问密码（8 位十六进制）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("发射功率", fontSize = 13.sp)
                Text("${state.powerDbm} dBm", fontSize = 13.sp)
            }
            Slider(
                value = state.powerDbm.toFloat(),
                onValueChange = { onPowerChange(it.roundToInt()) },
                valueRange = WriteRequest.MIN_POWER.toFloat()..WriteRequest.MAX_POWER.toFloat(),
                steps = WriteRequest.MAX_POWER - WriteRequest.MIN_POWER - 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetTagSelector(
    tags: List<TagInfo>,
    selectedEpc: String?,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    // 无候选或操作进行中时不打开空菜单
    val canOpen = enabled && tags.isNotEmpty()
    ExposedDropdownMenuBox(
        expanded = expanded && canOpen,
        onExpandedChange = { if (canOpen) expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedEpc.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("目标标签") },
            // 空值未聚焦时 placeholder 不可见，无候选改用常显 supportingText
            placeholder = if (tags.isEmpty()) null else {
                { Text("请选择目标标签") }
            },
            supportingText = if (tags.isEmpty()) {
                { Text("暂无可选标签") }
            } else {
                null
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && canOpen)
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = canOpen)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded && canOpen,
            onDismissRequest = { expanded = false }
        ) {
            tags.forEach { tag ->
                DropdownMenuItem(
                    text = { Text(tag.epc) },
                    onClick = {
                        expanded = false
                        onSelect(tag.epc)
                    }
                )
            }
        }
    }
}

@Composable
private fun StorageAreaOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick
        )
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 13.sp)
    }
}

/**
 * 页面预览：两条本地示例标签可交互切换，切换后目标详情同步并清空示例回读结果
 */
@Preview(widthDp = 390, heightDp = 800, showBackground = true)
@Composable
private fun RfidWriteScreenPreview() {
    val targetTags = remember {
        listOf(
            TagInfo(epc = "E28011700000020A1B2C3D4E", rssi = -42, readCount = 3),
            TagInfo(epc = "E28011700000020A1B2C3D5F", rssi = -51, readCount = 1)
        )
    }
    var previewState by remember {
        mutableStateOf(
            WriteUiState(
                deviceReady = true,
                scannedTags = targetTags,
                selectedTargetEpc = targetTags.first().epc,
                dataInput = "1234",
                readResult = "1234"
            )
        )
    }
    // 关闭动态取色，保证预览配色稳定
    MyAndroidApp1021Theme(dynamicColor = false) {
        RfidWriteScreen(
            state = previewState,
            onTargetSelect = { epc ->
                if (epc != previewState.selectedTargetEpc) {
                    previewState = previewState.copy(selectedTargetEpc = epc, readResult = null)
                }
            }
        )
    }
}
