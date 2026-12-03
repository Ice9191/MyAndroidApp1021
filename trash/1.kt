private fun DeviceCard(state: WriteUiState){
    Card(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ){
            Text("UHF设备", style = MaterialTheme.typography.titleSmall)
            Text(
                text = if (state.deviceReady) "已就绪" else "未就绪",
                color = if (state.deviceReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Button(onClick = onScan, enabled = state.canScan){
                if(state.isScanning){
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (state.isScanning) "扫描中..." else "扫描标签")
            }
        }
    }
}

@Composable
private fun DeviceCard(state: WriteUiState){
    Card(modifier = Modifier.fillMaxWidth()){
        Column{
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        }{
            Row(
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun loadTodos(){
    viewModelScope.launch{
        _todos.value = todoDao.getAll()
    }
}

fun addTodo(text: String){
    viewModelScope.launch{
        todoDao.insert(TodoEntity(text = text))
        loadTodos() // 重新查询刷新列表
    }
}