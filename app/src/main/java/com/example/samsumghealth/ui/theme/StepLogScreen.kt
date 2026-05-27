package com.example.samsumghealth.ui.theme // 패키지 경로 일치화

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.samsumghealth.domain.ReadStepLogsByDateUseCase
import com.example.samsumghealth.domain.StepLog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class) //  실험적 API 마커 추가로 상단 바 에러 원천 차단!
@Composable
fun StepLogScreen(useCase: ReadStepLogsByDateUseCase) {
    val scope = rememberCoroutineScope()

    // 오늘 날짜(2026-05-21) 기준으로 디폴트 세팅 완료!
    var selectedDate by remember { mutableStateOf("2026-05-21") }
    var stepLogs by remember { mutableStateOf<List<StepLog>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // 날짜가 변경될 때마다 삼성 헬스 SDK에서 데이터를 긁어옴
    LaunchedEffect(selectedDate) {
        isLoading = true
        stepLogs = useCase.invoke(selectedDate)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(" 걸음 수 로그") })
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
            } else if (stepLogs.isEmpty()) {
                Text(
                    text = "해당 날짜에 기록된 걸음 수 데이터가 없습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 32.dp)
                )
            } else {
                // 시간대별 요약 로그 리스트 출력
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(stepLogs) { log ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // 1시간 단위로 이쁘게 가공해서 범위 보여주기
                                val currentHour = log.time.split(":")[0].toInt()
                                val nextHour = (currentHour + 1).toString().padStart(2, '0')
                                Text(text = "${log.time} ~ ${nextHour}:00", style = MaterialTheme.typography.bodyLarge)
                                Text(text = "${log.count} 걸음", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}