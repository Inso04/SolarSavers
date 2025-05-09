package no.uio.ifi.in2000.team14.solarsaver.ui

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.favorite.Favorite
import no.uio.ifi.in2000.team14.solarsaver.ui.finance.FinanceViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import no.uio.ifi.in2000.team14.solarsaver.ui.weather.WeatherViewModel
import java.util.Calendar

/*
   Superior viewmodel which sets all the ui-states for the result screens.
   This will be called from either datascreen or favoritescreen, before navigating to the desired
   screen. From datascreen, all the arguments will be available from its own ui-state.
   From favorites, we need to first call the calculateSolarPower-function from dataViewModel, and
   then use its ui-state variables to call the setAllUIStates-function.
*/

class ResultsViewModel(
    weatherVM: WeatherViewModel,
    financeVM: FinanceViewModel,
    productionVM: ProductionScreenViewModel,
) : ViewModel() {

    private val weatherViewModel: WeatherViewModel = weatherVM
    private val financeViewModel: FinanceViewModel = financeVM
    private val productionViewModel: ProductionScreenViewModel = productionVM

    @RequiresApi(Build.VERSION_CODES.O)
    fun setAllUIStatesAndCallFunctions(
        lat: Double,
        lon: Double,
        cloud: Double,
        snow: Double,
        temp: Double,
        radiation: Double,
        powerProd: Double,
        roofArea: Double,
        roofDirection: Name,

        ){
            // Set all ui states and initialize calculations
            weatherViewModel.setUIState(cloud, snow, temp, radiation)
            financeViewModel.setUIState(lat, lon, powerProd)
            productionViewModel.setUIState(lat, lon, powerProd, roofArea, roofDirection, radiation)

            financeViewModel.runCalculations()

            Log.d("All states are set to:",
                   "lat: $lat" +
                        "lon: $lon " +
                        "cloud: $cloud " +
                        "snow: $snow " +
                        "temp: $temp " +
                        "radiation: $radiation" +
                        "powerProd: $powerProd " +
                        "roofArea: $roofArea" +
                        "roofDirection: $roofDirection"
            )
    }

    fun resetUIStates() {
        weatherViewModel.resetUIState()
        financeViewModel.resetUIState()
        productionViewModel.resetUIState()
    }
}

