package com.example.plantix

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.plantix.ui.CameraScreen
import com.example.plantix.ui.HomeScreen
import com.example.plantix.ui.CareGuideScreen
import com.example.plantix.ui.DiagnosticsScreen
import com.example.plantix.ui.GovernmentHelpScreen
import com.example.plantix.ui.AboutPrivacyScreen
import com.example.plantix.ui.SplashScreen
import com.example.plantix.ui.PlantixViewModel
import com.example.plantix.ui.ResultScreen
import com.example.plantix.ui.theme.PlantiXTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PlantixViewModel by viewModels()
    private var pendingCameraNavigation: (() -> Unit)? = null

    private val cameraPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                pendingCameraNavigation?.invoke()
                pendingCameraNavigation = null
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
                pendingCameraNavigation = null
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PlantiXTheme {
                val navController = rememberNavController()
                val uiState by viewModel.uiState.collectAsState()

                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(
                            onDone = {
                                navController.popBackStack()
                                navController.navigate("home")
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            onTakePhoto = {
                                ensureCameraPermission {
                                    navController.navigate("camera")
                                }
                            },
                            onImageSelected = { bitmap ->
                                viewModel.onImageCaptured(bitmap)
                                navController.navigate("result")
                            },
                            onOpenAbout = { navController.navigate("about_privacy") }
                        )
                    }
                    composable("camera") {
                        CameraScreen(
                            onImageCaptured = { bitmap ->
                                viewModel.onImageCaptured(bitmap)
                                navController.popBackStack() // Remove camera from stack
                                navController.navigate("result")
                            },
                            onError = { exception ->
                                Toast.makeText(
                                    this@MainActivity,
                                    "Capture failed: ${exception.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onClose = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("result") {
                        ResultScreen(
                            uiState = uiState,
                            onBack = {
                                viewModel.reset()
                                navController.popBackStack("home", inclusive = false)
                            },
                            onOpenCareGuide = { navController.navigate("care_guide") },
                            onOpenDiagnostics = { navController.navigate("diagnostics") },
                            onOpenGovernmentHelp = { navController.navigate("government_help") }
                        )
                    }
                    composable("care_guide") {
                        CareGuideScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("diagnostics") {
                        DiagnosticsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("government_help") {
                        GovernmentHelpScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("about_privacy") {
                        AboutPrivacyScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    private fun ensureCameraPermission(onGranted: () -> Unit) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            onGranted()
            return
        }

        pendingCameraNavigation = onGranted
        cameraPermissionRequest.launch(Manifest.permission.CAMERA)
    }
}
