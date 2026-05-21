package com.example.samsumghealth.domain

import com.samsung.android.sdk.health.data.request.AggregateRequest
import com.samsung.android.sdk.health.data.request.DataType
import com.samsung.android.sdk.health.data.request.LocalTimeFilter
import com.samsung.android.sdk.health.data.request.LocalTimeGroup
import com.samsung.android.sdk.health.data.request.LocalTimeGroupUnit
import java.time.LocalDateTime

class ReadGroupedStepsByTimeRangeUseCase {

    @Throws(Exception::class)
    fun getAggregateRequestBuilder(
        startDateTime: LocalDateTime,
        endDateTime: LocalDateTime,
        localTimeGroupUnit: LocalTimeGroupUnit,
        multiplier: Int
    ): AggregateRequest<Long> {

        // 1. 제공된 시작/종료 시간으로 시간 범위 필터 생성
        val localTimeFilter = LocalTimeFilter.of(startDateTime, endDateTime)

        // 2. 제공된 단위(예: HOURLY)와 곱수(예: 1)로 그룹화 필터 생성
        val localTimeGroup = LocalTimeGroup.of(localTimeGroupUnit, multiplier)

        // [Practice 3] 빌더에 시간 필터와 그룹 필터를 함께 적용
        val aggregateRequest = DataType.StepsType.TOTAL.requestBuilder
            .setLocalTimeFilterWithGroup(localTimeFilter, localTimeGroup) // 필터 적용 완료
            .build()

        return aggregateRequest
    }
}