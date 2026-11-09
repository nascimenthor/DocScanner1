package com.example.docscanner

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "splash") {
                composable("splash") {
                    SplashScreen(
                        onTimeout = {
                            navController.navigate("home") {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    )
                }

                composable("home") {
                    HomeScreen(
                        onOpenCamera = { format, name ->
                            navController.navigate("camera/${format.name}?name=$name")
                        }
                    )
                }

                composable(
                    route = "camera/{format}?name={name}",
                    arguments = listOf(
                        navArgument("format") { type = NavType.StringType },
                        navArgument("name") {
                            type = NavType.StringType
                            defaultValue = "Documento"
                        }
                    )
                ) { backStackEntry ->
                    val formatStr = backStackEntry.arguments?.getString("format") ?: "JPG"
                    val customName = backStackEntry.arguments?.getString("name") ?: "Documento"
                    val format = DocFormat.valueOf(formatStr)

                    CameraCaptureScreen(
                        format = format,
                        fileNamePrefix = customName,
                        onSaved = { file ->
                            Toast.makeText(this@MainActivity, "Salvo: ${file.name}", Toast.LENGTH_LONG).show()
                            navController.popBackStack()
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}