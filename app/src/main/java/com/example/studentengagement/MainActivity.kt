package com.example.studentengagement

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.studentengagement.databinding.ActivityMainBinding
import com.example.studentengagement.permission.CameraPermission
import com.example.studentengagement.utils.NavigationState
import com.example.studentengagement.utils.collectStateFlow

class MainActivity : AppCompatActivity() {

    lateinit var cameraPermission: CameraPermission
    private lateinit var binding: ActivityMainBinding

    private val mainActivityViewModel: MainActivityViewModel by viewModels()
    private val navHostFragment: NavHostFragment by lazy {
        supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
    }

    private val navHostController: NavController by lazy {
        navHostFragment.navController
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        collectStateFlow(mainActivityViewModel.tag, this::handleNavigation)
        cameraPermission = CameraPermission(this, this, CAMERA_PERMISSION)
        cameraPermission.apply {
            setOnSuccess(onPermissionGranted)
            setOnFailure(onPermissionDenied)
        }

        binding.bottomNavigation.setupWithNavController(navHostController)

        Log.d(this::class.simpleName, "Permission: ${cameraPermission.isPermissionGranted()}")
        Log.d(this::class.simpleName, "UserID : ${StudentEngagement.uid}, ")


        if (cameraPermission.isPermissionGranted() && StudentEngagement.uid != 0) {
            handleNavigation(NavigationState.MAIN)
        }

        if (cameraPermission.isPermissionGranted() && StudentEngagement.uid == 0) {
            handleNavigation(NavigationState.LOGIN)
        }

        if (!cameraPermission.isPermissionGranted()){
            handleNavigation(NavigationState.PERMISSION)
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setContentView(binding.root)

        onBackPressedDispatcher.addCallback {
            if (!navHostController.popBackStack()) finish()
        }
    }


    private val onPermissionGranted: () -> Unit = {
        if (StudentEngagement.uid != 0) {
            mainActivityViewModel.setTag(NavigationState.MAIN)
        } else {
            mainActivityViewModel.setTag(NavigationState.LOGIN)
        }
        Log.d(this@MainActivity.javaClass.simpleName, "onSuccess: permission granted.")
        Toast.makeText(this@MainActivity, "Permission Granted", Toast.LENGTH_SHORT).show()
    }

    private val onPermissionDenied: () -> Unit = {
        mainActivityViewModel.setTag(NavigationState.PERMISSION)
        Log.d(this@MainActivity.javaClass.simpleName, "onFailure: permission denied.")
        Toast.makeText(this@MainActivity, "Permission Denied", Toast.LENGTH_SHORT).show()
    }

    private fun handleNavigation(navigation: String) {

        when (navigation) {
            NavigationState.PERMISSION -> {
                binding.bottomNavigation.visibility = View.GONE
                navHostController.setGraph(R.navigation.error_navigation)
            }
            NavigationState.MAIN -> {
                binding.bottomNavigation.visibility = View.VISIBLE
                navHostController.setGraph(R.navigation.app_navigation)
            }
            NavigationState.LOGIN -> {
                binding.bottomNavigation.visibility = View.GONE
                navHostController.setGraph(R.navigation.login_navigation)
            }
        }
    }


    companion object {
        const val CAMERA_PERMISSION = android.Manifest.permission.CAMERA
    }

}