package com.example.petradar.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.petradar.auth.data.AuthRepository
import com.example.petradar.auth.ui.LoginScreen
import com.example.petradar.pets.ui.PetEditScreen
import com.example.petradar.pets.ui.PetListScreen

private const val LOGIN = "login"
private const val PETS = "pets"
private const val EDIT = "edit/{id}"

@Composable
fun AppNav() {
    val nav = rememberNavController()

    // daca ai deja token salvat, sari peste login
    val start = if (AuthRepository.isLoggedIn()) PETS else LOGIN

    NavHost(navController = nav, startDestination = start) {

        composable(LOGIN) {
            LoginScreen(onLoggedIn = {
                // scoatem login din istoric, ca "Inapoi" sa nu te duca la el
                nav.navigate(PETS) { popUpTo(LOGIN) { inclusive = true } }
            })
        }

        composable(PETS) {
            PetListScreen(
                onPetClick = { id -> nav.navigate("edit/$id") },
                onAdd = { nav.navigate("edit/0") },          // 0 = animal nou
                onLogout = { nav.navigate(LOGIN) { popUpTo(PETS) { inclusive = true } } }
            )
        }

        composable(
            route = EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            PetEditScreen(
                petId = entry.arguments?.getLong("id") ?: 0L,
                onBack = { nav.popBackStack() }
            )
        }
    }
}