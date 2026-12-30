package com.lucas.screenoffapp

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private companion object {
        const val STATE_PERMISSION_REQUEST_PENDING = "permission_request_pending"
    }

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private var permissionRequestPending = false
    private var adminActive by mutableStateOf(false)
    private var statusText by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        devicePolicyManager = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, ScreenLockReceiver::class.java)
        permissionRequestPending =
            savedInstanceState?.getBoolean(STATE_PERMISSION_REQUEST_PENDING, false) == true
        adminActive = devicePolicyManager.isAdminActive(adminComponent)
        statusText = getString(R.string.admin_inactive_status)

        if (adminActive) {
            if (permissionRequestPending) {
                permissionRequestPending = false
                finishAndRemoveTask()
            } else {
                lockScreen()
            }
        } else {
            setContent {
                ScreenOffScreen(
                    statusText = statusText,
                    actionText = stringResource(R.string.enable_admin),
                    onAction = ::requestAdminPermission,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (!permissionRequestPending) {
            return
        }

        permissionRequestPending = false
        if (devicePolicyManager.isAdminActive(adminComponent)) {
            adminActive = true
            finishAndRemoveTask()
        } else {
            adminActive = false
            statusText = getString(R.string.admin_inactive_status)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(STATE_PERMISSION_REQUEST_PENDING, permissionRequestPending)
        super.onSaveInstanceState(outState)
    }

    private fun requestAdminPermission() {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                getString(R.string.admin_permission_explanation),
            )
        }

        if (intent.resolveActivity(packageManager) != null) {
            permissionRequestPending = true
            startActivity(intent)
        } else {
            statusText = getString(R.string.admin_settings_unavailable)
        }
    }

    private fun lockScreen() {
        if (!devicePolicyManager.isAdminActive(adminComponent)) {
            return
        }

        devicePolicyManager.lockNow()
        finishAndRemoveTask()
    }
}

@Composable
private fun ScreenOffScreen(
    statusText: String,
    actionText: String,
    onAction: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BasicText(
                text = statusText,
                modifier = Modifier.padding(bottom = 24.dp),
                style = TextStyle(
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
            )
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF4444))
                    .clickable(
                        role = Role.Button,
                        onClick = onAction,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = actionText,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
    }
}
