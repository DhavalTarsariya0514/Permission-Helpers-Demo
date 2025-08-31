package com.permission.demo

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.permission.demo.databinding.ActivityMainBinding
import com.permission.demo.permission.helpers.PermissionManager
import com.permission.demo.permission.model.PermissionResult

class MainActivity : AppCompatActivity() {
    private lateinit var binding : ActivityMainBinding
    private lateinit var permissionManager: PermissionManager


    // permission list
    private val requiredPermissions: Array<String>
        get() {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO
                )
            } else {
                arrayOf(
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                )
            }
        }

    // permission launcher
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            permissionManager.handlePermissionResult(result, this)
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        permissionManager = PermissionManager(this)


        binding.btnAccessPermission.setOnClickListener {
            if (!permissionManager.checkPermissions(requiredPermissions)) {
                permissionManager.requestPermissions(permissionLauncher, requiredPermissions)
            } else {
                Toast.makeText(this, "Permissions already granted!", Toast.LENGTH_SHORT).show()
            }
        }


        permissionManager.permissionResult.observe(this) { result ->
            when (result) {
                is PermissionResult.Granted -> {
                    Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show()
                }
                is PermissionResult.Denied -> {
                    Toast.makeText(this, "Permissions denied: ${result.deniedPermissions}", Toast.LENGTH_LONG).show()
                }
                is PermissionResult.PermanentlyDenied -> {
                    Toast.makeText(this, "Permissions permanently denied: ${result.deniedPermissions}", Toast.LENGTH_LONG).show()
                    showSettingsDialog()
                }
            }
        }

    }

    private fun showSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Permission Required")
            .setMessage("Please allow permission from app settings.")
            .setPositiveButton("Open Settings") { _, _ ->
                permissionManager.openAppSettings(this)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}