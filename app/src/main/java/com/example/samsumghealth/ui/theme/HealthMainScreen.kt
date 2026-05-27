package com.example.samsumghealth.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthMainScreen(
    onNavigateToSteps: () -> Unit,
    onNavigateToHeartRate: () -> Unit,
    onNavigateToSleep: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "📊 헬스케어 대시보드") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onNavigateToSteps,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Text("🏃 걸음 수 기록 보기", style = MaterialTheme.typography.bodyLarge)
            }

            // [수정] (준비중)을 떼고 정식 기능으로 활성화!
            Button(
                onClick = onNavigateToHeartRate,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("❤️ 심박수 기록 보기", style = MaterialTheme.typography.bodyLarge)
            }

            Button(
                onClick = onNavigateToSleep,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("💤 수면 데이터 보기 (준비중)", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}