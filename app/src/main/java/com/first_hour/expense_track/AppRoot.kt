package com.first_hour.expense_track

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.first_hour.expense_track.ui.screens.DashboardScreen
import com.first_hour.expense_track.ui.screens.FriendDetailScreen
import com.first_hour.expense_track.ui.screens.FriendsScreen
import com.first_hour.expense_track.ui.screens.GraphScreen
import com.first_hour.expense_track.ui.screens.SettingsScreen
import com.first_hour.expense_track.viewmodel.AppViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Settings

sealed class Screen(val route: String, val label: String) {
    object Dashboard : Screen("dashboard", "Dashboard")
    object Friends : Screen("friends", "Friends")
    object Settings : Screen("settings", "Settings")
    object FriendDetail : Screen("friend_detail/{friendId}", "Friend Detail") {
        fun create(friendId: String) = "friend_detail/$friendId"
    }
    object Graph : Screen("graph/{type}", "Graph") {
        fun create(type: String) = "graph/$type"
    }
}

@Composable
fun AppRoot(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = { AppBottomBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    state = state,
                    onAddTransaction = viewModel::addTransaction,
                    onOpenGraph = { navController.navigate(Screen.Graph.create(it)) }
                )
            }
            composable(Screen.Friends.route) {
                FriendsScreen(
                    state = state,
                    onAddFriend = viewModel::addFriend,
                    onSelectFriend = { navController.navigate(Screen.FriendDetail.create(it)) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable(Screen.FriendDetail.route) { backStack ->
                val friendId = backStack.arguments?.getString("friendId").orEmpty()
                FriendDetailScreen(
                    state = state,
                    friendId = friendId,
                    onAddReceived = { amount, purpose ->
                        viewModel.addTransaction(
                            com.first_hour.expense_track.data.ExpenseTransaction(
                                amount = amount,
                                type = com.first_hour.expense_track.data.TransactionType.RECEIVE,
                                purpose = purpose,
                                friendId = friendId,
                                friendName = state.friends.firstOrNull { it.id == friendId }?.name,
                                createdAt = System.currentTimeMillis(),
                            )
                        )
                    }
                )
            }
            composable(Screen.Graph.route) { backStack ->
                val type = backStack.arguments?.getString("type").orEmpty()
                GraphScreen(
                    state = state,
                    graphType = type
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(navController: NavHostController) {
    val items = listOf(Screen.Dashboard, Screen.Friends, Screen.Settings)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { screen ->
            NavigationBarItem(
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                icon = {
                    when (screen) {
                        Screen.Dashboard -> Icon(Icons.Default.BarChart, contentDescription = null)
                        Screen.Friends -> Icon(Icons.Default.Group, contentDescription = null)
                        Screen.Settings -> Icon(Icons.Default.Settings, contentDescription = null)
                        else -> Icon(Icons.Default.BarChart, contentDescription = null)
                    }
                },
                label = { Text(screen.label) }
            )
        }
    }
}
