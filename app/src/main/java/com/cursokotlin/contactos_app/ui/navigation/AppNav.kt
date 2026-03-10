package com.cursokotlin.contactos_app.ui.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.cursokotlin.contactos_app.ui.screens.ContactDetailScreen
import com.cursokotlin.contactos_app.ui.screens.ContactFormScreen
import com.cursokotlin.contactos_app.ui.screens.ContactsListScreen
import com.cursokotlin.contactos_app.ui.viewmodel.ContactsViewModel

@Composable
fun AppNav(vm: ContactsViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LIST) {

        composable(Routes.LIST) {
            ContactsListScreen(
                vm = vm,
                onAdd = { navController.navigate("${Routes.FORM}?id=-1") },
                onOpen = { id -> navController.navigate("${Routes.DETAIL}/$id") }
            )
        }

        composable(
            route = "${Routes.DETAIL}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            ContactDetailScreen(
                vm = vm,
                id = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate("${Routes.FORM}?id=$id") }
            )
        }

        composable(
            route = "${Routes.FORM}?id={id}",
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            ContactFormScreen(
                vm = vm,
                id = if (id == -1) null else id,
                onBack = { navController.popBackStack() }
            )
        }
    }
}