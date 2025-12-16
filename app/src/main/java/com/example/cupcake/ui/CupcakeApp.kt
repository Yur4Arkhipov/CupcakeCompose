package com.example.cupcake.ui

import android.content.Intent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cupcake.OrderViewModel

object CupcakeRoutes {
    const val START = "start"
    const val FLAVOR = "flavor"
    const val DATE = "date"
    const val SUMMARY = "summary"
}

@Composable
fun CupcakeApp(
    viewModel: OrderViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val canNavigateBack = currentRoute != CupcakeRoutes.START

    val title = when (currentRoute) {
        CupcakeRoutes.START -> "Cupcake"
        CupcakeRoutes.FLAVOR -> "Choose Flavor"
        CupcakeRoutes.DATE -> "Choose Pickup Date"
        CupcakeRoutes.SUMMARY -> "Order Summary"
        else -> "Cupcake"
    }

    Scaffold(
        topBar = {
            CupcakeTopAppBar(
                canNavigateBack = canNavigateBack,
                onBack = { navController.navigateUp() },
                title = title
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CupcakeRoutes.START,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(1000)
                ) + fadeIn(animationSpec = tween(1000))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(1000)
                ) + fadeOut(animationSpec = tween(1000))
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(1000)
                ) + fadeIn(animationSpec = tween(1000))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(1000)
                ) + fadeOut(animationSpec = tween(1000))
            }
        ) {
            composable("start") {
                val cupcakesOrderOptions = listOf(
                    "ONE CUPCAKE" to 1,
                    "SIX CUPCAKES" to 6,
                    "TWELVE CUPCAKES" to 12
                )
                StartScreen(
                    onClick = { quantity ->
                        viewModel.setQuantity(quantity)
                        navController.navigate(CupcakeRoutes.FLAVOR)
                    },
                    cupcakesOrder = cupcakesOrderOptions,
                )
            }
            composable(CupcakeRoutes.FLAVOR) {
                FlavorScreen(
                    viewModel = viewModel,
                    onCancelClick = {
                        viewModel.resetOrder()
                        navController.popBackStack(CupcakeRoutes.START, inclusive = false)
                    },
                    onNextClick = {
                        navController.navigate(CupcakeRoutes.DATE)
                    }
                )
            }
            composable(CupcakeRoutes.DATE) {
                PickupScreen(
                    viewModel = viewModel,
                    onCancelClick = {
                        viewModel.resetOrder()
                        navController.popBackStack(CupcakeRoutes.START, inclusive = false)
                    },
                    onNextClick = {
                        navController.navigate(CupcakeRoutes.SUMMARY)
                    }
                )
            }
            composable(CupcakeRoutes.SUMMARY) {
                val context = LocalContext.current
                SummaryScreen(
                    viewModel = viewModel,
                    onSendClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "")
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                    },
                    onCancelClick = {
                        viewModel.resetOrder()
                        navController.popBackStack(CupcakeRoutes.START, inclusive = false)
                    }
                )
            }
        }
    }
}
