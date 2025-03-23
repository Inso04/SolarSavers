package no.uio.ifi.in2000.team14.solarsaver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.ui.home.HomeScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.home.HomeViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.SolarSaverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolarSaverTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val homeViewModel = HomeViewModel()

    val locationViewModel = LocationScreenViewModel()

    NavHost(navController = navController, startDestination = "LocationScreen")
    {
        composable("HomeScreen") { HomeScreen(navController, homeViewModel) }
        composable("LocationScreen") { LocationScreen(navController, locationViewModel) }
    }
}