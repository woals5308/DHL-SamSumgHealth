package com.example.samsumghealth.domain

import com.samsung.android.sdk.health.data.permission.AccessType
import com.samsung.android.sdk.health.data.permission.Permission
import com.samsung.android.sdk.health.data.request.DataTypes

object Permissions {

    val PERMISSIONS = setOf<Permission>(
        // 1. 걸음 수(STEPS) 읽기 권한
        Permission.of(
            DataTypes.STEPS,
            AccessType.READ
        ),

        // 2. 걸음 수 목표(STEPS_GOAL) 읽기 권한
        Permission.of(
            DataTypes.STEPS_GOAL,
            AccessType.READ
        ),

        // 3. 심박수(HEART_RATE) 읽기 권한
        Permission.of(
            DataTypes.HEART_RATE,
            AccessType.READ
        ),

        // 4. 수면(SLEEP) 읽기 권한 추가!
        Permission.of(
            DataTypes.SLEEP,
            AccessType.READ
        )
    )
}