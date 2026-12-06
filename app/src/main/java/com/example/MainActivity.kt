package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.DeveloperRepository
import com.example.data.authStateFlow
import com.example.ui.AuthScreen
import com.example.ui.DashboardScreen
import com.example.ui.SubscriptionMenuScreen
import com.example.ui.theme.DevStudioTheme
import com.example.viewmodel.DashboardViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_SUBSCRIPTIONS = "subscriptions"
const val ROUTE_PANEL = "panel"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            DevStudioTheme(darkTheme = true) {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_SUBSCRIPTIONS
    ) {
        composable(ROUTE_SUBSCRIPTIONS) {
            SubscriptionMenuScreen(
                onOpenControlPanel = {
                    navController.navigate(ROUTE_PANEL) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ROUTE_PANEL) {
            val currentUser by auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = auth.currentUser)
            val user = currentUser

            if (user == null) {
                AuthScreen(
                    onBack = { navController.popBackStack() },
                    onAuthSuccess = {}
                )
            } else {
                val uid = user.uid
                key(uid) {
                    val dashboardViewModel: DashboardViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY]) {
                                    "APPLICATION_KEY missing from CreationExtras"
                                }
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                DashboardViewModel(
                                    repository = DeveloperRepository(db, auth),
                                    currentUserId = uid
                                )
                            }
                        }
                    )

                    DashboardScreen(
                        viewModel = dashboardViewModel,
                        userEmail = user.email,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
