package com.example.samsumghealth.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.samsumghealth.domain.HeartRateLog
import com.example.samsumghealth.domain.ReadHeartRateLogsByDateUseCase
import kotlinx.coroutines.launch // 👈 비동기 복구용 추가

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeartRateLogScreen(useCase: ReadHeartRateLogsByDateUseCase) {
    val scope = rememberCoroutineScope() // 👈 걸음 수 구조와 동일하게 선언 유지

    var selectedDate by remember { mutableStateOf("2026-05-21") }
    var heartRateLogs by remember { mutableStateOf<List<HeartRateLog>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // 🔄 걸음 수랑 똑같지만, 껐다 켤 때 무한 로딩되는 현상만 scope.launch로 방어
    LaunchedEffect(selectedDate) {
        isLoading = true
        scope.launch {
            try {
                heartRateLogs = useCase.invoke(selectedDate)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false // 💡 데이터가 로그에 찍히면 무조건 로딩 바를 끄도록 보장
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("실시간 연속 심박수 기록") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 날짜 입력창 (걸음 수와 완전히 동일)
            OutlinedTextField(
                value = selectedDate,
                onValueChange = { selectedDate = it },
                label = { Text("조회할 날짜 (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
            } else if (heartRateLogs.isEmpty()) {
                Text(
                    text = "해당 날짜의 심박수 데이터가 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 32.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(heartRateLogs) { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "측정 시간: ${log.time}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "❤️ 평균 심박수: ${log.bpm} BPM", style = MaterialTheme.typography.bodyMedium)
                                Text(text = "• 최소: ${log.minBpm} BPM | 최대: ${log.maxBpm} BPM", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}