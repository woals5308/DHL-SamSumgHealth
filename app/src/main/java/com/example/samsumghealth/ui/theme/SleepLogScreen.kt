package com.example.samsumghealth.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.samsumghealth.domain.ReadSleepSessionUseCase
import com.example.samsumghealth.domain.SleepLog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepLogScreen(useCase: ReadSleepSessionUseCase) {
    val scope = rememberCoroutineScope()

    var selectedDate by remember { mutableStateOf("2026-05-21") }
    var sleepLog by remember { mutableStateOf<SleepLog?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // 🔄 [최종 교정] 앱을 완전히 껐다 켤 때 발생하는 SDK 대기 상태에서도
    // UI 스레드가 블로킹되어 무한 로딩에 빠지지 않도록 scope.launch 내부에 Dispatchers.IO 추가
    LaunchedEffect(selectedDate) {
        isLoading = true
        scope.launch {
            try {
                // 💡 작업을 백그라운드 IO 스레드로 안전하게 격리합니다.
                val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    useCase.invoke(selectedDate)
                }
                sleepLog = result
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false // 무조건 로딩 표시를 끄고 UI를 깨워줍니다.
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("수면 분석 기록") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 날짜 입력창
            OutlinedTextField(
                value = selectedDate,
                onValueChange = { selectedDate = it },
                label = { Text("조회할 날짜 (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
            } else if (sleepLog == null) {
                Text(
                    text = "해당 날짜에 기록된 수면 데이터가 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 32.dp)
                )
            } else {
                val log = sleepLog!!
                Column(modifier = Modifier.fillMaxWidth()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "🌙 총 수면 시간: ${log.durationText}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "• 깊은 수면: ${log.deepMinutes}분", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "• 얕은 수면: ${log.lightMinutes}분", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "• 렘 수면: ${log.remMinutes}분", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "• 깨어남: ${log.awakeMinutes}분", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}