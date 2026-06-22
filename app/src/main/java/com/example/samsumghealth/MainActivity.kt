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
import com.example.samsumghealth.domain.ReadSleepSessionUseCase
import com.example.samsumghealth.domain.ReadStepLogsByDateUseCase
import com.example.samsumghealth.ui.theme.HealthMainScreen
import com.example.samsumghealth.ui.theme.SamSumgHealthTheme
import com.example.samsumghealth.ui.theme.SleepLogScreen
import com.example.samsumghealth.ui.theme.StepLogScreen
import com.example.samsumghealth.ui.theme.HeartRateLogScreen
import com.samsung.android.sdk.health.data.HealthDataService
import com.samsung.android.sdk.health.data.HealthDataStore
import kotlinx.coroutines.launch

enum class HealthScreen {
    DASHBOARD, STEPS_LOG, HEART_RATE, SLEEP
}

class MainActivity : ComponentActivity() {

    private val TAG = "SamsungHealthTest"
    private lateinit var healthDataStore: HealthDataStore

    // 3개 유스케이스 선언
    private lateinit var readStepLogsUseCase: ReadStepLogsByDateUseCase
    private lateinit var readHeartRateLogsUseCase: ReadHeartRateLogsByDateUseCase
    private lateinit var readSleepSessionUseCase: ReadSleepSessionUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            healthDataStore = HealthDataService.getStore(this)
            readStepLogsUseCase = ReadStepLogsByDateUseCase(healthDataStore)
            readHeartRateLogsUseCase = ReadHeartRateLogsByDateUseCase(healthDataStore)
            readSleepSessionUseCase = ReadSleepSessionUseCase(healthDataStore)
        } catch (e: Exception) {
            Log.e(TAG, "SDK 초기화 실패", e)
        }

        setContent {
            SamSumgHealthTheme {
                var currentScreen by remember { mutableStateOf(HealthScreen.DASHBOARD) }

                when (currentScreen) {
                    HealthScreen.DASHBOARD -> {
                        // 메인 화면은 기존에 작성해 두신 그대로 유지
                        HealthMainScreen(
                            onNavigateToSteps = {
                                checkPermissionAndNavigate { currentScreen = HealthScreen.STEPS_LOG }
                            },
                            onNavigateToHeartRate = {
                                checkPermissionAndNavigate { currentScreen = HealthScreen.HEART_RATE }
                            },
                            onNavigateToSleep = {
                                checkPermissionAndNavigate { currentScreen = HealthScreen.SLEEP }
                            }
                        )
                    }
                    HealthScreen.STEPS_LOG -> {
                        // 걸음 수: 오직 UseCase만 주입 (onBack 없음)
                        StepLogScreen(useCase = readStepLogsUseCase)
                    }
                    HealthScreen.HEART_RATE -> {
                        // 심박수: 오직 UseCase만 주입 (onBack 없음)
                        HeartRateLogScreen(useCase = readHeartRateLogsUseCase)
                    }
                    HealthScreen.SLEEP -> {
                        // 수면: 오직 UseCase만 주입 (onBack 없음)
                        SleepLogScreen(useCase = readSleepSessionUseCase)
                    }
                }
            }
        }
    }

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