package no.uio.ifi.in2000.team14.solarsaver

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.room.Room
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team14.solarsaver.data.database.datasource.AppDatabase
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.start.StartScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.SolarSaverTheme
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolarSaverTheme {
                MainApp(this)
            }
        }
    }
}

@Serializable
object StartScreen

@Serializable
object LocationScreen

@Serializable
data class ProductionScreen(val lat: Double, val lon: Double, val area: Int, val direction: Direction, val incomingEnergy: Double)

@Serializable
data class DataScreen(val lat: Double, val lon: Double)

@Composable
fun MainApp(context: Context) {

    val db = Room.databaseBuilder(
        context,
        AppDatabase::class.java, "FavouriteDatabase"
    ).build()

    val navController = rememberNavController()
    val dataViewModel = DataViewModel(db)
    val locationViewModel = LocationScreenViewModel()
    val productionScreenViewModel = ProductionScreenViewModel()

    NavHost(navController = navController, startDestination = StartScreen)
    {
        composable<StartScreen> { StartScreen(navController = navController) }
        composable<LocationScreen> { LocationScreen(navController, locationViewModel) }
        composable<DataScreen> { backStackEntry ->
            val dataScreen: DataScreen = backStackEntry.toRoute()
            Log.i(
                "MainApp navigation",
                "Navigated to DataScreen with latitude " +
                        "${dataScreen.lat} and longitude ${dataScreen.lon}"
            )
            dataViewModel.setPosition(longitude = dataScreen.lon, latitude = dataScreen.lat)
            DataScreen(navController, dataViewModel)
        }
        composable<ProductionScreen> { backStackEntry ->
            val productionScreen: ProductionScreen = backStackEntry.toRoute()
            Log.i(
                "MainApp navigation",
                "Navigated to ProductionScreen with latitude " +
                        "${productionScreen.lat} and longitude ${productionScreen.lon}"
            )
            productionScreenViewModel.setPosition(longitude = productionScreen.lon, latitude = productionScreen.lat)
            productionScreenViewModel.calculateNumPanels(area = productionScreen.area)
            productionScreenViewModel.setAffectDegree(direction = productionScreen.direction)
            productionScreenViewModel.calculatePerPanel(incomingEnergy = productionScreen.incomingEnergy)
            ProductionScreen(navController, productionScreenViewModel)
        }
    }
}