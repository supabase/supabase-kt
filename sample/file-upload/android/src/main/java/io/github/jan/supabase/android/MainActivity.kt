package io.github.jan.supabase.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import io.github.jan.supabase.common.App
import io.github.jan.supabase.common.UploadViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val viewModel: UploadViewModel by viewModel()

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val permissions = rememberPermissionState(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            when(permissions.status) {
                is PermissionStatus.Denied -> SideEffect {
                    permissions.launchPermissionRequest()
                }
                PermissionStatus.Granted -> MaterialTheme {
                    App(viewModel)
                }
            }
        }
    }

}