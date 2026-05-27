package com.example.samsumghealth

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.example.samsumghealth.domain.Permissions
import com.example.samsumghealth.domain.ReadHeartRateLogsByDateUseCase
import com.example.samsumghealth.domain.ReadStepLogsByDateUseCase
import com.example.samsumghealth.ui.theme.HealthMainScreen
import com.example.samsumghealth.ui.theme.HeartRateLogScreen
import com.example.samsumghealth.ui.theme.SamSumgHealthTheme
import com.example.samsumghealth.ui.theme.StepLogScreen
import com.samsung.android.sdk.health.data.HealthDataService
import com.samsung.android.sdk.health.data.HealthDataStore
import kotlinx.coroutines.launch

// 현재 어떤 화면을 보여줄지 결정하는 상태값
enum class HealthScreen {
    DASHBOARD, STEPS_LOG, HEART_RATE, SLEEP
}

class MainActivity : ComponentActivity() {

    private val TAG = "SamsungHealthTest"
    private lateinit var healthDataStore: HealthDataStore

    // UseCase 객체 선언
    private lateinit var readStepLogsUseCase: ReadStepLogsByDateUseCase
    private lateinit var readHeartRateLogsUseCase: ReadHeartRateLogsByDateUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // SDK 및 UseCase 초기화
        try {
            healthDataStore = HealthDataService.getStore(this)
            readStepLogsUseCase = ReadStepLogsByDateUseCase(healthDataStore)
            readHeartRateLogsUseCase = ReadHeartRateLogsByDateUseCase(healthDataStore)
        } catch (e: Exception) {
            Log.e(TAG, "SDK 초기화 실패", e)
        }

        setContent {
            SamSumgHealthTheme {
                // Current Screen State 관리 (기본값: 대시보드)
                var currentScreen by remember { mutableStateOf(HealthScreen.DASHBOARD) }

                // 화면 전환 로직 (Navigation)
                when (currentScreen) {
                    HealthScreen.DASHBOARD -> {
                        HealthMainScreen(
                            onNavigateToSteps = {
                                checkPermissionAndNavigate { currentScreen = HealthScreen.STEPS_LOG }
                            },
                            onNavigateToHeartRate = {
                                // 기존 걸음수 체크 로직이랑 똑같이 심박수 화면으로 슝
                                checkPermissionAndNavigate { currentScreen = HealthScreen.HEART_RATE }
                            },
                            onNavigateToSleep = { /* 준비 중 */ }
                        )
                    }
                    HealthScreen.STEPS_LOG -> {
                        StepLogScreen(useCase = readStepLogsUseCase)
                    }
                    HealthScreen.HEART_RATE -> {
                        // [수정 완료] 걸음 수와 똑같은 방식으로 유스케이스 주입 완료!
                        HeartRateLogScreen(useCase = readHeartRateLogsUseCase)
                    }
                    else -> {
                        // 추가 화면 필요 시 구현
                    }
                }
            }
        }
    }

    // 권한을 체크하고 성공하면 지정된 동작을 실행하는 함수
    private fun checkPermissionAndNavigate(onSuccess: () -> Unit) {
        lifecycleScope.launch {
            try {
                val grantedPermissions = healthDataStore.getGrantedPermissions(Permissions.PERMISSIONS)

                if (grantedPermissions.containsAll(Permissions.PERMISSIONS)) {
                    onSuccess()
                } else {
                    val resultPermissions = healthDataStore.requestPermissions(Permissions.PERMISSIONS, this@MainActivity)
                    if (resultPermissions.containsAll(Permissions.PERMISSIONS)) {
                        onSuccess()
                    } else {
                        Log.d(TAG, "권한 거부됨")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "권한 요청 중 에러", e)
            }
        }
    }
}