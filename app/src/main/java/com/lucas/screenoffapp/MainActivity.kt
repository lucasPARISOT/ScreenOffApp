package com.lucas.screenoffapp

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    private companion object {
        const val STATE_PERMISSION_REQUEST_PENDING = "permission_request_pending"
    }

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private lateinit var statusText: TextView
    private lateinit var actionButton: Button
    private var permissionRequestPending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        devicePolicyManager = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, ScreenLockReceiver::class.java)
        statusText = findViewById(R.id.status_text)
        actionButton = findViewById(R.id.action_button)
        permissionRequestPending =
            savedInstanceState?.getBoolean(STATE_PERMISSION_REQUEST_PENDING, false) == true

        if (devicePolicyManager.isAdminActive(adminComponent)) {
            if (permissionRequestPending) {
                permissionRequestPending = false
                finishAndRemoveTask()
            } else {
                lockScreen()
            }
        } else {
            showPermissionRequest()
            actionButton.setOnClickListener {
                requestAdminPermission()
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
            finishAndRemoveTask()
        } else {
            showPermissionRequest()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(STATE_PERMISSION_REQUEST_PENDING, permissionRequestPending)
        super.onSaveInstanceState(outState)
    }

    private fun showPermissionRequest() {
        statusText.text = getString(R.string.admin_inactive_status)
        actionButton.text = getString(R.string.enable_admin)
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
            statusText.text = getString(R.string.admin_settings_unavailable)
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
