package com.example.studentengagement.permission


import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

abstract class PermissionHandler(
    protected val activity: AppCompatActivity,
    protected val context: Context,
    protected val permission: String,
) {
    
    private var onSuccess: () -> Unit =  {}
    private var onFailure: () -> Unit =  {}

    fun isPermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    protected val requestForPermissionLauncher = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        isGranted: Boolean -> run {
            if (isGranted) {
                onSuccess()
            } else {
                onFailure()
            }
        }
    }

    fun askOrCheckPermission() {
        when {
            isPermissionGranted() -> run {
                Log.v(activity.javaClass.simpleName, "$permission permission granted")
                onSuccess()
            }

            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission) -> run {
                askRational()
            }

            else -> run {
                requestForPermissionLauncher.launch(permission)
            }
        }
    }

    protected fun onPermissionDenied() {
        this.onFailure()
    }

    fun setOnSuccess(onSuccess: () -> Unit) {
        this.onSuccess = onSuccess
    }

    fun setOnFailure(onFailure: () -> Unit) {
        this.onFailure = onFailure
    }

    protected abstract fun askRational()
}