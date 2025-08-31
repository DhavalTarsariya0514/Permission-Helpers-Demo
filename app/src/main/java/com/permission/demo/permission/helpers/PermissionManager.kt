package com.permission.demo.permission.helpers

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.permission.demo.permission.model.PermissionResult

class PermissionManager(private val context: Context) {

    private val _permissionResult = MutableLiveData<PermissionResult>()
    val permissionResult: LiveData<PermissionResult> = _permissionResult

    // for single permission
    fun checkPermission(permission: String): Boolean {
        return ActivityCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    // for multiple permission
    fun checkPermissions(permissions: Array<String>): Boolean {
        return permissions.all {
            ActivityCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun requestPermissions(
        launcher: ActivityResultLauncher<Array<String>>,
        permissions: Array<String>
    ) {
        launcher.launch(permissions)
    }

    fun handlePermissionResult(
        permissions: Map<String, Boolean>,
        activity: Activity,
    ) {
        val denied = permissions.filterValues { !it }.keys
        if (denied.isEmpty()) {
            _permissionResult.value = PermissionResult.Granted
        } else {
            val permanentlyDenied = denied.filter {
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
            }
            if (permanentlyDenied.isNotEmpty()) {
                _permissionResult.value = PermissionResult.PermanentlyDenied(permanentlyDenied)
            } else {
                _permissionResult.value = PermissionResult.Denied(denied.toList())
            }
        }
    }

    fun openAppSettings(activity: Activity) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", activity.packageName, null)
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity.startActivity(intent)
    }
}