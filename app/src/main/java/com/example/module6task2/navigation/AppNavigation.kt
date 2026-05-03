    package com.example.module6task2.navigation

    import androidx.compose.runtime.Composable
    import androidx.navigation.NavType
    import androidx.navigation.compose.*
    import androidx.navigation.navArgument
    import com.example.module6task2.presentation.ui.NobelDetailScreen
    import com.example.module6task2.presentation.ui.NobelListScreen
    import com.example.module6task2.presentation.viewmodel.NobelViewModel

    @Composable
    fun AppNavigation(viewModel: NobelViewModel) {
        val navController = rememberNavController()

        NavHost(navController = navController, startDestination = "list") {
            // Главный экран: Список
            composable("list") {
                NobelListScreen(viewModel) { year, cat, id ->
                    navController.navigate("detail/$year/$cat/$id")
                }
            }

            // Экран деталей с аргументами
            composable(
                route = "detail/{year}/{cat}/{id}",
                arguments = listOf(
                    navArgument("year") { type = NavType.StringType },
                    navArgument("cat") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType }
                )
            ) { entry ->
                val year = entry.arguments?.getString("year") ?: ""
                val cat = entry.arguments?.getString("cat") ?: ""
                val id = entry.arguments?.getString("id") ?: ""

                NobelDetailScreen(year, cat, id, viewModel) {
                    navController.popBackStack()
                }
            }
        }
    }