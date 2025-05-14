package no.uio.ifi.in2000.team14.solarsaver

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.room.Room
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team14.solarsaver.data.database.datasource.AppDatabase
import no.uio.ifi.in2000.team14.solarsaver.ui.ResultsViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.favourite.FavouriteScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.favourite.FavouriteScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.finance.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.finance.FinanceViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.start.StartScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.SolarSaverTheme
import no.uio.ifi.in2000.team14.solarsaver.ui.weather.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.weather.WeatherViewModel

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
data class LocationScreen(val fav: Boolean)

@Serializable
object WeatherScreen

@Serializable
object FinanceScreen

@Serializable
object ProductionScreen

@Serializable
object FavouriteScreen

@Serializable
data class DataScreen(val lat: Double, val lon: Double, val address: String, val favorited: Boolean)

@Composable
fun MainApp(context: Context) {

    val db = Room.databaseBuilder(
        context,
        AppDatabase::class.java, "FavouriteDatabase"
    ).build()

    val navController = rememberNavController()


    val locationViewModel: LocationScreenViewModel = viewModel()
    val productionScreenViewModel: ProductionScreenViewModel = viewModel()
    val weatherViewModel: WeatherViewModel = viewModel()
    val financeViewModel: FinanceViewModel = viewModel()

    val resultViewModel: ResultsViewModel = viewModel(
        factory = ResultsViewModelFactory(
            weatherViewModel,
            financeViewModel,
            productionScreenViewModel
        )
    )
    val dataViewModel: DataViewModel =
        viewModel(factory = DataViewModelFactory(db, resultViewModel))
    val favoriteScreenViewModel: FavouriteScreenViewModel =
        viewModel(factory = FavouriteScreenViewModelFactory(db, dataViewModel))


    NavHost(navController = navController, startDestination = StartScreen)
    {
        composable<StartScreen> { StartScreen(navController = navController) }

        composable<LocationScreen> { backStackEntry ->
            val locationScreen: LocationScreen = backStackEntry.toRoute()
            locationViewModel.setFav(locationScreen.fav)
            LocationScreen(navController, locationViewModel)
        }
        composable<FinanceScreen> {
            FinanceScreen(
                navController,
                financeViewModel,
                resultViewModel
            )
        }
        composable<ProductionScreen> {
            ProductionScreen(
                navController,
                productionScreenViewModel,
                resultViewModel
            )
        }
        composable<WeatherScreen> {
            WeatherScreen(
                navController,
                weatherViewModel,
                resultViewModel
            )
        }
        composable<FavouriteScreen> { FavouriteScreen(navController, favoriteScreenViewModel) }

        composable<DataScreen> { backStackEntry ->
            val dataScreen: DataScreen = backStackEntry.toRoute()
            Log.i(
                "MainApp navigation",
                "Navigated to DataScreen with latitude " +
                        "${dataScreen.lat} and longitude ${dataScreen.lon}"
            )
            dataViewModel.setPosition(longitude = dataScreen.lon, latitude = dataScreen.lat)
            dataViewModel.setAddressAndFav(dataScreen.address, dataScreen.favorited)
            DataScreen(navController, dataViewModel)
        }
    }
}

@Suppress("UNCHECKED_CAST")
class ResultsViewModelFactory(
    private val weatherViewModel: WeatherViewModel,
    private val financeViewModel: FinanceViewModel,
    private val productionScreenViewModel: ProductionScreenViewModel
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(ResultsViewModel::class.java)) {
            ResultsViewModel(weatherViewModel, financeViewModel, productionScreenViewModel) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Suppress("UNCHECKED_CAST")
class DataViewModelFactory(
    private val db: AppDatabase,
    private val resultViewModel: ResultsViewModel
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DataViewModel::class.java)) {
            return DataViewModel(db, resultViewModel) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Suppress("UNCHECKED_CAST")
class FavouriteScreenViewModelFactory(
    private val db: AppDatabase,
    private val dataViewModel: DataViewModel
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavouriteScreenViewModel::class.java)) {
            return FavouriteScreenViewModel(db, dataViewModel) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}