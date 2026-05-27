package com.example.samsumghealth.domain

import com.samsung.android.sdk.health.data.HealthDataStore
import com.samsung.android.sdk.health.data.request.DataType
import com.samsung.android.sdk.health.data.request.DataTypes
import com.samsung.android.sdk.health.data.request.LocalTimeFilter
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// 화면에 표시할 심박수 데이터 모델
data class HeartRateLog(val time: String, val bpm: Int, val minBpm: Int, val maxBpm: Int)

class ReadHeartRateLogsByDateUseCase(private val healthDataStore: HealthDataStore) {

    suspend fun invoke(dateStr: String): List<HeartRateLog> {
        val logList = mutableListOf<HeartRateLog>()

        try {
            val targetDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
            val startOfDay = targetDate.atStartOfDay()
            val endOfDay = targetDate.atTime(23, 59, 59)

            val localTimeFilter = LocalTimeFilter.of(startOfDay, endOfDay)

            // 1. [교정] 공식 문서 가이드 샘플에 명시된 정석 빌더 호출 구조 적용
            // DataTypes.HEART_RATE.readDataRequestBuilder 를 사용하여 인터페이스 생성자 에러를 원천 차단
            val readRequest = DataTypes.HEART_RATE.readDataRequestBuilder
                .setLocalTimeFilter(localTimeFilter)
                .build()

            // 2. 가이드라인에 명시된 readData() 함수를 이용하여 동기/비동기 데이터 획득
            val response = healthDataStore.readData(readRequest)

            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

            // 3. 반환된 데이터 포인트 목록을 순회하며 데이터 가공
            for (dataPoint in response.dataList) {
                // 상위 DataPoint 규격에서 공통으로 제공하는 startTime(Instant) 추출 및 시간대 변환
                val instantTime = dataPoint.startTime
                val localDateTime = instantTime.atZone(ZoneId.systemDefault()).toLocalDateTime()
                val formattedTime = localDateTime.format(timeFormatter)

                // 스펙 시트 표에 명시되었던 데이터 규격 필드 상수를 주입해 getValue()로 파싱 (Float -> Int 변환)
                val bpm = dataPoint.getValue(DataType.HeartRateType.HEART_RATE) ?: 0.0f
                val minBpm = dataPoint.getValue(DataType.HeartRateType.MIN_HEART_RATE) ?: 0.0f
                val maxBpm = dataPoint.getValue(DataType.HeartRateType.MAX_HEART_RATE) ?: 0.0f

                logList.add(
                    HeartRateLog(
                        time = formattedTime,
                        bpm = bpm.toInt(),
                        minBpm = minBpm.toInt(),
                        maxBpm = maxBpm.toInt()
                    )
                )
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return logList.sortedBy { it.time }
    }
}