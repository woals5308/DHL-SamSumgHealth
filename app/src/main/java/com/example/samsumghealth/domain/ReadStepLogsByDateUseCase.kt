package com.example.samsumghealth.domain

import com.samsung.android.sdk.health.data.HealthDataStore
import com.samsung.android.sdk.health.data.request.DataType
import com.samsung.android.sdk.health.data.request.LocalTimeGroupUnit
import com.samsung.android.sdk.health.data.request.Ordering
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ExecutionException

// 화면에 뿌려줄 깔끔한 로그 데이터 모델
data class StepLog(val time: String, val count: Int)

class ReadStepLogsByDateUseCase(private val healthDataStore: HealthDataStore) {

    suspend fun invoke(dateStr: String): List<StepLog> {
        val logList = mutableListOf<StepLog>()

        try {
            // 1. java.time의 LocalDate 사용 ("2026-05-21" 형태 파싱)
            val targetDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)

            // 클릭한 날짜의 00:00:00 부터 23:59:59 까지의 시간 설정
            val startOfDay = targetDate.atStartOfDay()
            val endOfDay = targetDate.atTime(23, 59, 59)

            // 2. LocalTimeFilter 및 LocalTimeGroup 설정 (1시간 단위 묶기)
            val localTimeFilter = com.samsung.android.sdk.health.data.request.LocalTimeFilter.of(startOfDay, endOfDay)
            val localTimeGroup = com.samsung.android.sdk.health.data.request.LocalTimeGroup.of(LocalTimeGroupUnit.HOURLY, 1)

            // 3. TOTAL 쿼리 빌더 생성
            val aggregateRequest = DataType.StepsType.TOTAL.requestBuilder
                .setLocalTimeFilterWithGroup(localTimeFilter, localTimeGroup)
                .setOrdering(Ordering.DESC)
                .build()

            // 4. 삼성 AsyncSingleFuture의 결과를 안전하게 동기식으로 가져옴
            val futureResult = healthDataStore.aggregateDataAsync(aggregateRequest)
            val response = futureResult.get()

            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

            // 5. [수정 완료] 자동완성 목록에 명시된 최신 함수로 시간 추출
            for (result in response.dataList) {
                // 팝업 네 번째에 있던 getStartLocalDateTime() 함수 사용!
                val groupStartTime = result.getStartLocalDateTime() ?: continue
                val formattedTime = groupStartTime.format(timeFormatter)

                // 해당 시간대의 총 걸음 수 추출
                val count = result.value ?: 0L

                logList.add(StepLog(time = formattedTime, count = count.toInt()))
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 시간 순서대로 예쁘게 정렬해서 반환
        return logList.sortedBy { it.time }
    }
}