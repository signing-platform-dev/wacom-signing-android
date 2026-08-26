package com.steven.dynamicformdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.DraftRepository
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.sync.SyncScheduler
import com.steven.dynamicformdemo.evidence.ClientProvenanceHeaders
import com.steven.dynamicformdemo.presentation.navigation.AppNavigation
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthSessionManager.initialize(applicationContext)
        ClientProvenanceHeaders.initialize(applicationContext)
        RealFormRepository.initialize(applicationContext)
        DraftRepository.initialize(applicationContext)
        SyncScheduler.schedulePeriodicOfflineSync(applicationContext)

        setContent {
            DynamicFormDemoTheme {
                AppNavigation()
            }
        }
    }
}
