package com.example.samsumghealth.domain

import com.samsung.android.sdk.health.data.request.AggregateRequest
import com.samsung.android.sdk.health.data.request.DataType
import com.samsung.android.sdk.health.data.request.LocalTimeFilter
import java.time.LocalDateTime

class ReadStepsFromATimeRangeUseCase {

    // 맹락상 발생할 수 있는 SDK 에러 처리를 위해 Exception 선언
    @Throws(Exception::class)
    fun getAggregateRequestBuilder(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): AggregateRequest<Long> {

        // 1. 인자로 받은 시간 범위로 로컬 타임 필터 생성
        val timeFilter = LocalTimeFilter.of(startTime, endTime)

        // 2. 빌더에 필터를 적용하고 최종 빌드하여 반환
        val aggregateRequest = DataType.StepsType.TOTAL.requestBuilder
            .setLocalTimeFilter(timeFilter)
            .build()

        return aggregateRequest
    }
}