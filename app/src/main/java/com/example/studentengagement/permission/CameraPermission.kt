package com.example.studentengagement.permission

import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.studentengagement.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlin.system.exitProcess

class CameraPermission(
    activity: AppCompatActivity,
    context: Context,
    permission: String
) : PermissionHandler(activity, context, permission) {

    override fun askRational() {
        MaterialAlertDialogBuilder(context).apply {
            setTitle(context.resources.getString(R.string.camera_permission_title))
            setMessage(context.resources.getString(R.string.camera_permission_msg))
            setPositiveButton(context.resources.getString(R.string.allow)) { dialog, which ->
                dialog.dismiss()
                requestForPermissionLauncher.launch(permission)
            }

            setNegativeButton(context.resources.getString(R.string.deny)) { dialog, which ->
                super.onPermissionDenied()
            }

            show()
        }
    }

}