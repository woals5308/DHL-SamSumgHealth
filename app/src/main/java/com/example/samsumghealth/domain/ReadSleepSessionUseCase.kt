package com.example.samsumghealth.domain

import com.samsung.android.sdk.health.data.HealthDataStore
import com.samsung.android.sdk.health.data.data.entries.SleepSession
import com.samsung.android.sdk.health.data.request.DataType
import com.samsung.android.sdk.health.data.request.DataTypes
import com.samsung.android.sdk.health.data.request.LocalTimeFilter
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// 화면에 표시할 가공된 수면 데이터 모델
data class SleepLog(
    val durationText: String,
    val deepMinutes: Long,
    val lightMinutes: Long,
    val remMinutes: Long,
    val awakeMinutes: Long
)

class ReadSleepSessionUseCase(private val healthDataStore: HealthDataStore) {

    suspend fun invoke(dateStr: String): SleepLog? {
        try {
            // 심박수 예시와 동일하게 기준 날짜 파싱 및 수면 탐색 범위 세팅
            val targetDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
            // 전날 낮 12시부터 당일 밤 23시 59분까지 넉넉하게 지정하여 수면 세션 확보
            val startFilter = targetDate.minusDays(1).atTime(12, 0, 0)
            val endFilter = targetDate.atTime(23, 59, 59)

            val localTimeFilter = LocalTimeFilter.of(startFilter, endFilter)

            // 1. 심박수 템플릿과 동일한 정석 빌더 팩토리 패턴 적용
            val readRequest = DataTypes.SLEEP.readDataRequestBuilder
                .setLocalTimeFilter(localTimeFilter)
                .build()

            // 2. 주입받은 스토어 인스턴스로부터 데이터 로드
            val response = healthDataStore.readData(readRequest)

            // 💡 [핵심 교정] dataList에서 가장 최신의 수면 데이터 포인트를 먼저 가져옵니다.
            val latestPoint = response.dataList.maxByOrNull { it.startTime }

            if (latestPoint != null) {
                // 💡 [핵심 교정] 데이터 포인트 내부에서 SESSIONS 릴레이션 프로퍼티를 꺼내야 진짜 SleepSession 리스트가 나옵니다.
                val sessionsList = latestPoint.getValue(DataType.SleepType.Companion.SESSIONS) as? List<*>

                // 그중 가장 마지막(최신) 세션을 선택합니다.
                val lastSleepSession = sessionsList?.filterIsInstance<SleepSession>()?.maxByOrNull { it.startTime }

                if (lastSleepSession != null) {
                    // 총 수면 시간 분 단위 계산 후 텍스트 포맷팅
                    val durationMinutes = lastSleepSession.duration.toMinutes()
                    val durationText = "${durationMinutes / 60}시간 ${durationMinutes % 60}분"

                    var deep = 0L
                    var light = 0L
                    var rem = 0L
                    var awake = 0L

                    val stagesList = lastSleepSession.stages

                    // 4. 원래 작성하신 객체 동등성(==) 비교 구조 100% 유지
                    if (!stagesList.isNullOrEmpty()) {
                        stagesList.forEach { stageItem ->
                            val stageDuration = Duration.between(stageItem.startTime, stageItem.endTime).toMinutes()
                            val currentStage = stageItem.stage

                            if (currentStage == DataType.SleepType.StageType.DEEP) {
                                deep += stageDuration
                            } else if (currentStage == DataType.SleepType.StageType.LIGHT) {
                                light += stageDuration
                            } else if (currentStage == DataType.SleepType.StageType.REM) {
                                rem += stageDuration
                            } else if (currentStage == DataType.SleepType.StageType.AWAKE) {
                                awake += stageDuration
                            }
                        }
                    }

                    return SleepLog(
                        durationText = durationText,
                        deepMinutes = deep,
                        lightMinutes = light,
                        remMinutes = rem,
                        awakeMinutes = awake
                    )
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }
}