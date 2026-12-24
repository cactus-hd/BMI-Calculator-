package com.amir.bmical.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.amir.bmical.ui.screens.AgeScreen
import com.amir.bmical.ui.screens.FinalScreen
import com.amir.bmical.ui.screens.GenderScreen
import com.amir.bmical.ui.screens.HeightScreen
import com.amir.bmical.ui.screens.SplashScreen
import com.amir.bmical.ui.screens.WeightScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splashScreen",
    ) {
        composable("splashScreen") {
            SplashScreen(navController)
        }

        composable("genderScreen") {
            GenderScreen(navController)
        }

        composable("AgeScreen") {
            AgeScreen(navController)
        }

        composable(
            route = "weightScreen/{age}",
            arguments = listOf(navArgument("age") { type = NavType.IntType }),
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            WeightScreen(navController = navController, age = age)
        }

        composable(
            route = "heightScreen/{age}/{weight}",
            arguments = listOf(
                navArgument("age") { type = NavType.IntType },
                navArgument("weight") { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            val weight = backStackEntry.arguments?.getInt("weight") ?: 0
            HeightScreen(navController = navController, age = age, weight = weight)
        }

        composable(
            route = "finalScreen/{age}/{weight}/{height}",
            arguments = listOf(
                navArgument("age") { type = NavType.IntType },
                navArgument("weight") { type = NavType.IntType },
                navArgument("height") { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            val weight = backStackEntry.arguments?.getInt("weight") ?: 0
            val height = backStackEntry.arguments?.getInt("height") ?: 0
            FinalScreen(age = age, weight = weight, height = height, navController = navController)
        }
    }
}