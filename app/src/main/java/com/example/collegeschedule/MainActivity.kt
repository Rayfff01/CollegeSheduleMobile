package com.example.collegeschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.example.collegeschedule.data.repository.FavoritesRepository
import com.example.collegeschedule.ui.theme.CollegeScheduleTheme
import com.example.collegeschedule.ui.theme.schedule.FavoritesScreen
import com.example.collegeschedule.ui.theme.schedule.ScheduleScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollegeScheduleTheme {
                CollegeScheduleApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun CollegeScheduleApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    // 🔹 ВАЖНО: состояние группы здесь
    var selectedGroupName by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val favoritesRepo = remember { FavoritesRepository(context) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = { Icon(it.icon, contentDescription = it.label) },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold { innerPadding ->
            when (currentDestination) {
                AppDestinations.HOME ->
                    ScheduleScreen(
                        favoritesRepo = favoritesRepo,
                        selectedGroupName = selectedGroupName,
                        onGroupSelected = { groupName ->
                            selectedGroupName = groupName
                        }
                    )

                AppDestinations.FAVORITES ->
                    FavoritesScreen(
                        favoritesRepo = favoritesRepo,
                        onGroupClick = { groupName ->
                            selectedGroupName = groupName
                            currentDestination = AppDestinations.HOME
                        }
                    )

                AppDestinations.PROFILE ->
                    Text(
                        "Профиль",
                        modifier = Modifier.padding(innerPadding)
                    )
            }
        }
    }
}


enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    FAVORITES("Favorites", Icons.Default.Favorite),
    PROFILE("Profile", Icons.Default.AccountBox),
}
