package no.uio.ifi.in2000.team14.solarsaver.ui

import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.finance.FinanceViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.weather.WeatherViewModel
import java.util.Calendar

/*
   Superior viewmodel which sets all the ui-states for the result screens.
   This will be called from either datascreen or favoritescreen, before navigating to the desired
   screen. From datascreen, all the arguments will be available from its own ui-state.
   From favorites, we need to first call the calculateSolarPower-function from dataViewModel, and
   then use its ui-state variables to call the setAllUIStates-function.
*/

class ResultsViewModel : ViewModel() {

    private val weatherViewModel: WeatherViewModel = WeatherViewModel()
    private val financeViewModel: FinanceViewModel = FinanceViewModel()
    private val productionViewModel: ProductionScreenViewModel = ProductionScreenViewModel()

    fun setAllUIStatesAndCallFunctions(
        lat: Double,
        lon: Double,
        cloud: Double,
        snow: Double,
        temp: Double,
        radiation: Double,
        powerProd: Double,
        roofArea: Double,
        roofDirection: Direction,

        ){
            // Weather-screen
            weatherViewModel.setUIState(cloud, snow, temp, radiation)

            // Finance-screen
            financeViewModel.setUIState(lat, lon, powerProd)

            val calendar: Calendar = Calendar.getInstance()
            financeViewModel.findDailyCost(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH),
                day = calendar.get(Calendar.DAY_OF_MONTH),
            )

            // Production-screen
            productionViewModel.setUIState(lat, lon, powerProd)

            productionViewModel.setPosition(lon, lat)
            productionViewModel.calculateNumPanels(roofArea)
            productionViewModel.setAffectDegree(roofDirection)
            productionViewModel.calculatePerPanel(radiation)
    }
}

