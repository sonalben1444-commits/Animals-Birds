package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AnimalViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AnimalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge to Edge support mandatory in modern guidelines
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = "dashboard",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Dashboard Screen
                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onCategoryClick = { categoryName ->
                                navController.navigate("animal_list/$categoryName")
                            },
                            onQuizClick = {
                                navController.navigate("quiz")
                            },
                            onFavoritesClick = {
                                navController.navigate("animal_list/Favorites")
                            },
                            onParentsClick = {
                                navController.navigate("parents")
                            },
                            onAiExplorerClick = {
                                navController.navigate("ai_explorer")
                            },
                            onAdventureClick = {
                                navController.navigate("adventure")
                            }
                        )
                    }

                    // Animal List Screen (handles categories & favorites)
                    composable(
                        route = "animal_list/{categoryName}",
                        arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val categoryName = backStackEntry.arguments?.getString("categoryName")
                        AnimalListScreen(
                            viewModel = viewModel,
                            categoryName = categoryName,
                            onAnimalClick = { animalId ->
                                navController.navigate("animal_detail/$animalId")
                            },
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Animal Detail Page
                    composable(
                        route = "animal_detail/{animalId}",
                        arguments = listOf(navArgument("animalId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val animalId = backStackEntry.arguments?.getString("animalId") ?: ""
                        AnimalDetailScreen(
                            viewModel = viewModel,
                            animalId = animalId,
                            onArClick = { id ->
                                navController.navigate("ar_view/$id")
                            },
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // AR View Screen
                    composable(
                        route = "ar_view/{animalId}",
                        arguments = listOf(navArgument("animalId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val animalId = backStackEntry.arguments?.getString("animalId") ?: ""
                        ArViewScreen(
                            viewModel = viewModel,
                            animalId = animalId,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Quiz / Game Zone Screen
                    composable("quiz") {
                        QuizScreen(
                            viewModel = viewModel,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Parents / Teachers progress analytics screen
                    composable("parents") {
                        ParentsScreen(
                            viewModel = viewModel,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // AI Explorer Screen
                    composable("ai_explorer") {
                        AiExplorerScreen(
                            viewModel = viewModel,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Adventure Mode Screen
                    composable("adventure") {
                        AdventureModeScreen(
                            viewModel = viewModel,
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onAnimalClick = { animalId ->
                                navController.navigate("animal_detail/$animalId")
                            }
                        )
                    }
                }
            }
        }
    }
}
