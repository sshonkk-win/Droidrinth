package com.modrinth.companion.ui.navigation

import androidx.compose.foundation.layout.calculateBottomPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.modrinth.companion.data.repository.ModrinthRepository
import com.modrinth.companion.ui.ViewModelFactory
import com.modrinth.companion.ui.auth.AuthViewModel
import com.modrinth.companion.ui.auth.LoginScreen
import com.modrinth.companion.ui.collections.CollectionDetailScreen
import com.modrinth.companion.ui.collections.CollectionDetailViewModel
import com.modrinth.companion.ui.collections.CollectionsScreen
import com.modrinth.companion.ui.collections.CollectionsViewModel
import com.modrinth.companion.ui.detail.ProjectDetailScreen
import com.modrinth.companion.ui.detail.ProjectDetailViewModel
import com.modrinth.companion.ui.profile.ProfileScreen
import com.modrinth.companion.ui.search.SearchScreen
import com.modrinth.companion.ui.search.SearchViewModel

private data class TopLevelDestination(val destination: Destination, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val topLevelDestinations = listOf(
    TopLevelDestination(Destination.Search, "Discover", Icons.Default.Search),
    TopLevelDestination(Destination.Collections, "Collections", Icons.Default.FolderSpecial),
    TopLevelDestination(Destination.Profile, "Profile", Icons.Default.Person)
)

@Composable
fun ModrinthNavHost(repository: ModrinthRepository) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination

    val showBottomBar = topLevelDestinations.any { it.destination.route == currentRoute?.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelDestinations.forEach { item ->
                        val selected = currentRoute?.hierarchy?.any { it.route == item.destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Search.route,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(Destination.Search.route) {
                val vm: SearchViewModel = viewModel(factory = ViewModelFactory(repository))
                SearchScreen(
                    viewModel = vm,
                    onProjectClick = { id -> navController.navigate(Destination.ProjectDetail.createRoute(id)) }
                )
            }

            composable(Destination.Collections.route) {
                val vm: CollectionsViewModel = viewModel(factory = ViewModelFactory(repository))
                CollectionsScreen(
                    viewModel = vm,
                    onCollectionClick = { id -> navController.navigate(Destination.CollectionDetail.createRoute(id)) },
                    onLoginClick = { navController.navigate(Destination.Login.route) }
                )
            }

            composable(Destination.Profile.route) {
                val vm: AuthViewModel = viewModel(factory = ViewModelFactory(repository))
                ProfileScreen(
                    viewModel = vm,
                    onLoginClick = { navController.navigate(Destination.Login.route) }
                )
            }

            composable(Destination.Login.route) {
                val vm: AuthViewModel = viewModel(factory = ViewModelFactory(repository))
                LoginScreen(
                    viewModel = vm,
                    onLoggedIn = { navController.popBackStack() }
                )
            }

            composable(Destination.ProjectDetail.route) { backStackEntry ->
                val projectId = backStackEntry.arguments?.getString("projectId") ?: return@composable
                val vm: ProjectDetailViewModel = viewModel(
                    factory = ViewModelFactory(repository, projectId = projectId)
                )
                ProjectDetailScreen(viewModel = vm, onBack = { navController.popBackStack() })
            }

            composable(Destination.CollectionDetail.route) { backStackEntry ->
                val collectionId = backStackEntry.arguments?.getString("collectionId") ?: return@composable
                val vm: CollectionDetailViewModel = viewModel(
                    factory = ViewModelFactory(repository, collectionId = collectionId)
                )
                CollectionDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onProjectClick = { id -> navController.navigate(Destination.ProjectDetail.createRoute(id)) }
                )
            }
        }
    }
}
