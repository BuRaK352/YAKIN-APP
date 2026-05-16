package com.yakin.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.navigation.NavDestinations
import com.yakin.app.core.navigation.YakinNavGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var pendingDeepLink: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingDeepLink = intent?.getStringExtra("deep_link")
        enableEdgeToEdge()
        setContent {
            YakinTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    YakinNavGraph(navController = navController)
                    LaunchedEffect(pendingDeepLink) {
                        pendingDeepLink?.let { link ->
                            pendingDeepLink = null
                            when (link) {
                                "sos" -> navController.navigate(NavDestinations.SosScreen.route)
                                "medications" -> navController.navigate(NavDestinations.MedicationList.route)
                                "appointments" -> navController.navigate(NavDestinations.AppointmentList.route)
                                "settings" -> navController.navigate(NavDestinations.CareRecipientSettings.route)
                                "check_in" -> navController.navigate(NavDestinations.CheckIn.route)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingDeepLink = intent.getStringExtra("deep_link")
    }
}
