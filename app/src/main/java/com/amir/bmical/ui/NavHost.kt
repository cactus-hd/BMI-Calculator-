package com.amir.bmical.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.amir.bmical.ui.screens.GenderScreen
import com.amir.bmical.ui.screens.SplashScreen
import com.amir.bmical.ui.screens.ageScreen
import com.amir.bmical.ui.screens.finalScreen
import com.amir.bmical.ui.screens.heightScreen
import com.amir.bmical.ui.screens.weightScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splashScreen"
    ) {
        composable("splashScreen") {
            SplashScreen(navController)
        }

        composable("genderScreen") {
            GenderScreen(navController)
        }

        composable("AgeScreen") {
            ageScreen(navController)
        }

        composable(
            route = "weightScreen/{age}",
            arguments = listOf(navArgument("age") { type = NavType.IntType })
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            weightScreen(navController = navController, age = age)
        }

        composable(
            route = "heightScreen/{age}/{weight}",
            arguments = listOf(
                navArgument("age") { type = NavType.IntType },
                navArgument("weight") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            val weight = backStackEntry.arguments?.getInt("weight") ?: 0
            heightScreen(navController = navController, age = age, weight = weight)
        }

        composable(
            route = "finalScreen/{age}/{weight}/{height}",
            arguments = listOf(
                navArgument("age") { type = NavType.IntType },
                navArgument("weight") { type = NavType.IntType },
                navArgument("height") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            val weight = backStackEntry.arguments?.getInt("weight") ?: 0
            val height = backStackEntry.arguments?.getInt("height") ?: 0
            finalScreen(age = age, weight = weight, height = height,navController)
        }
    }
}