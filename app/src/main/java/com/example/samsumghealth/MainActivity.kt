package com.example.samsumghealth

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.samsumghealth.domain.Permissions
import com.example.samsumghealth.domain.ReadGroupedStepsByTimeRangeUseCase
import com.example.samsumghealth.domain.ReadStepsFromATimeRangeUseCase
import com.example.samsumghealth.ui.theme.SamSumgHealthTheme
import com.samsung.android.sdk.health.data.HealthDataService
import com.samsung.android.sdk.health.data.HealthDataStore
import com.samsung.android.sdk.health.data.request.LocalTimeGroupUnit
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// 일별 데이터를 담기 위한 데이터 클래스
data class DayStepData(val date: String, val steps: Long)

class MainActivity : ComponentActivity() {

    private val TAG = "SamsungHealthTest"
    private lateinit var healthDataStore: HealthDataStore
    private val readStepsUseCase = ReadStepsFromATimeRangeUseCase()
    private val readGroupedStepsUseCase = ReadGroupedStepsByTimeRangeUseCase()

    // UI 상태 관리 변수들
    private var uiStepCount = mutableStateOf(0L)
    private var uiDailySteps = mutableStateListOf<DayStepData>() // 일별 걸음 수 리스트
    private var statusMessage = mutableStateOf("삼성 헬스 연결 준비 중...")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            healthDataStore = HealthDataService.getStore(this)
        } catch (e: Exception) {
            statusMessage.value = "SDK 초기화 실패: ${e.localizedMessage}"
        }

        setContent {
            SamSumgHealthTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val steps by uiStepCount
                    val status by statusMessage

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // [상단] 상태 메시지
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        // [중단 1] 여태 기록된 하루하루 단위 걸음 수 리스트 영역
                        Text(
                            text = "최근 일별 걸음 수 기록",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start).padding(vertical = 8.dp)
                        )

                        // 일별 데이터를 보여주는 스크롤 가능한 리스트
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f) // 남은 공간을 리스트가 채우도록 설정
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (uiDailySteps.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("불러온 일별 데이터가 없습니다.", color = Color.LightGray)
                                    }
                                }
                            } else {
                                items(uiDailySteps) { item ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFF8F9FA) // 깔끔하고 밝은 배경색
                                        ),
                                        shape = RoundedCornerShape(12.dp), // 세련되게 둥근 모서리
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp) // 약간의 입체감 그림자
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // 날짜: 요청하신 선명한 검은색 반영
                                            Text(
                                                text = item.date,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.Black
                                            )

                                            // 걸음 수: 테마 컬러인 Purple40(0xFF6650a4) 계열 매핑 강조
                                            Text(
                                                text = "${item.steps} 걸음",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF6650a4)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // [중단 2] 오늘 총 걸음 수 영역
                        Text(text = "오늘 총 걸음 수", style = MaterialTheme.typography.titleMedium, color = Color.DarkGray)
                        Text(text = "$steps 걸음", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(24.dp))

                        // [하단] 데이터 가져오기 버튼 배치
                        Button(
                            onClick = { startHealthDataFlow() },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("데이터 가져오기", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    private fun startHealthDataFlow() {
        lifecycleScope.launch {
            try {
                statusMessage.value = "권한 확인 중..."
                val grantedPermissions = healthDataStore.getGrantedPermissions(Permissions.PERMISSIONS)

                if (grantedPermissions.containsAll(Permissions.PERMISSIONS)) {
                    fetchAllData()
                } else {
                    statusMessage.value = "권한 요청 중..."
                    val resultPermissions = healthDataStore.requestPermissions(Permissions.PERMISSIONS, this@MainActivity)
                    if (resultPermissions.containsAll(Permissions.PERMISSIONS)) {
                        fetchAllData()
                    } else {
                        statusMessage.value = "사용자가 권한을 거부했습니다."
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "에러 발생", e)
                statusMessage.value = "오류 발생: ${e.localizedMessage}"
            }
        }
    }

    // 오늘 데이터와 일별 데이터를 동시에 가져오는 마스터 함수
    private suspend fun fetchAllData() {
        statusMessage.value = "데이터 동기화 중..."
        fetchTodaySteps()  // 1. 오늘 총 걸음 수 데이터 확보
        fetchDailySteps()  // 2. 최근 일별 그룹화 데이터 확보
        statusMessage.value = "데이터 로드 성공!"
    }

    // 오늘 자정부터 현재까지의 걸음 수
    private suspend fun fetchTodaySteps() {
        val midnight = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT)
        val now = LocalDateTime.now()

        val request = readStepsUseCase.getAggregateRequestBuilder(midnight, now)
        val result = healthDataStore.aggregateData(request)

        var totalSteps = 0L
        result.dataList.forEach { aggregatedData ->
            aggregatedData.value?.let { totalSteps = it }
        }
        uiStepCount.value = totalSteps
    }

    // 최근 일주일간의 데이터를 "하루 단위(DAILY)"로 쪼개서 리스트에 적재
    private suspend fun fetchDailySteps() {
        // 일주일 전(7일 전) 자정부터 오늘 밤 23:59까지 설정
        val startDateTime = LocalDateTime.of(LocalDate.now().minusDays(7), LocalTime.MIDNIGHT)
        val endDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.MAX)

        // 단위를 DAILY(일별), multiplier를 1로 지정하여 1일 단위 그룹화 요청
        val request = readGroupedStepsUseCase.getAggregateRequestBuilder(
            startDateTime,
            endDateTime,
            LocalTimeGroupUnit.DAILY,
            1
        )

        val result = healthDataStore.aggregateData(request)

        // 기존 리스트 초기화 후 새로 담기
        uiDailySteps.clear()

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd (E)")

        result.dataList.forEach { aggregatedData ->
            var stepCount = 0L
            aggregatedData.value?.let { stepCount = it }

            // 삼성 헬스의 시스템 기본 시간대 적용하여 변환
            val startTime = aggregatedData.startTime.atZone(ZoneId.systemDefault()).toLocalDateTime()
            val dateString = startTime.format(formatter)

            // 걸음수 객체 추가
            uiDailySteps.add(DayStepData(dateString, stepCount))
        }

        // 최신 날짜가 맨 위로 오도록 리스트 역순 정렬
        uiDailySteps.reverse()
    }
}