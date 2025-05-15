package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import no.uio.ifi.in2000.team14.solarsaver.data.finance.repository.FinanceRepository
import java.time.LocalDate

class FinanceViewModel : ViewModel() {

    private val _financeRepository: FinanceRepository = FinanceRepository()
    private val coordinateRepository: CoordinateRepository = CoordinateRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()
    private val _financeUIStateGetter: FinanceUIState
        get() = _financeUIState.value

    private var _dailyDataList = emptyList<Double>()

    fun setUIState(
        lat: Double, lon: Double, kwh: Double
    ) {

        _financeUIState.update {
            it.copy(
                lat = lat,
                lon = lon,
                kWhPerMonth = kwh,
                finished = false,
                internationalPointer = false
            )
        }

    }

    // First retrieves region from CoordinateRepository through GeoNorgeDatasource,
    // Then retrieves the electricity-costs from HvaKosterStrommen, followed by calculations
    fun runCalculations() {
        viewModelScope.launch {

            val currentDate = LocalDate.now()

            try {
                val area: String? = coordinateRepository.getRegionFromCoordinates(
                    _financeUIStateGetter.lat, _financeUIStateGetter.lon
                )

                findDailyCost(
                    year = currentDate.year,
                    month = currentDate.monthValue,
                    day = currentDate.dayOfMonth,
                    area = area ?: "NO1"
                )
                Log.d(
                    "Date",
                    "${currentDate.year}, ${currentDate.monthValue}, ${currentDate.dayOfMonth}"
                )

                calculateEstimatedSavingsPerMonth()
                calculateEnovaSupport()

                _financeUIState.update {
                    it.copy(finished = true)
                }
            } catch (_: IllegalArgumentException) {
                _financeUIState.update { financeUIState ->
                    financeUIState.copy(
                        internationalPointer = true, finished = true
                    )
                }
            } catch (e: Exception) {
                Log.e("FinanceViewModel", "Error in calculations: ${e.message}")
            }
        }
    }

    // Retrieves the HvaKosterStrommen-data
    private suspend fun findDailyCost(year: Int, month: Int, day: Int, area: String) {
        try {

            val list: List<Double> = _financeRepository.getFinanceDataForDate(
                year = year, month = month, day = day, area = area
            )

            _dailyDataList = list

            Log.d("dailyList", "$_dailyDataList")

            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    dailyDataList = list, internationalPointer = false
                )
            }
        } catch (_: IllegalArgumentException) {
            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    internationalPointer = true
                )
            }
        }
    }

    // Calculations for governmental support based on electricity-costs and power-consumption (from user)
    fun calculateGovernmentalSupport() {
        if (_financeUIStateGetter.power.isEmpty()) {
            _financeUIState.update {
                it.copy(governmentalSupport = -1.0)
            }
        }
        val estimatedPowerConsumption = try {
            _financeUIStateGetter.power.toInt()
        } catch (_: NumberFormatException) {
            return
        }
        val findTotalPrice: () -> Double = {
            var total = 0.0
            _dailyDataList.forEach { hour ->
                total += hour
            }
            total
        }

        val findSupport: () -> Double = {
            var economicSavings = 0.0
            _dailyDataList.forEach { hour ->
                if (hour > 0.75) {
                    economicSavings += ((hour - 0.75) * 0.9)
                }
            }
            economicSavings
        }

        val findSupportCounter: () -> Int = {
            var counter = 0
            _dailyDataList.forEach { hour ->
                if (hour > 0.75) {
                    counter++
                }
            }
            counter
        }

        val totalPrice: Double = (findTotalPrice() / 24) * estimatedPowerConsumption
        val energyPriceAfterSupport: Double =
            (findTotalPrice() / 24) - (findSupport() / findSupportCounter())
        val priceAfterSupport: Double = energyPriceAfterSupport * estimatedPowerConsumption

        var economicSavings: Double = totalPrice - priceAfterSupport

        economicSavings = if (economicSavings <= 0) 0.01 else economicSavings

        Log.i(
            "FinanveViewModel.calculateGovernmentalSupport",
            "Governmental support is: $economicSavings, totalPrice is: $totalPrice, priceAfterSupport is: $priceAfterSupport, energyPriceAfterSupport: $energyPriceAfterSupport, estimatedPowerConsumption: $estimatedPowerConsumption, _dailyDataList is: $_dailyDataList" + "\nfindTotalPrice(): ${findTotalPrice()}, findSupport(): ${findSupport()}, findSupportCounter(): ${findSupportCounter()}"
        )

        if (economicSavings.isNaN()) economicSavings = 0.0

        _financeUIState.update { financeUIState ->
            financeUIState.copy(
                governmentalSupport = economicSavings
            )
        }
    }

    // Calculations for Enova-support (installation included)
    private fun calculateEnovaSupport() {
        val installationSupport = 7500

        val hoursOfMaximumEfficiencyPerYear = 1000
        val yearlyProduction: Int = (_financeUIStateGetter.kWhPerMonth * 12).toInt()
        val numberOfkWh: Int = yearlyProduction / hoursOfMaximumEfficiencyPerYear

        val supportPerkWp = 1250
        val additionalSupport = supportPerkWp * numberOfkWh

        val enovaSupport: Int = if (installationSupport + additionalSupport <= 32500) {
            installationSupport + additionalSupport
        } else {
            32500  // Maximum amount of Enova support
        }

        _financeUIState.update { financeUIState ->
            financeUIState.copy(
                enovaSupport = enovaSupport
            )
        }
    }

    // Calculates monthly savings based on power-production and electricity costs
    private fun calculateEstimatedSavingsPerMonth() {
        val solarkWhPerMonth: Int = _financeUIStateGetter.kWhPerMonth.toInt()

        val totalCost: () -> Double = {
            var total = 0.0
            _dailyDataList.forEach { hour ->
                total += hour
            }
            total
        }

        _financeUIState.update { financeUIState ->
            financeUIState.copy(
                savingsPerMonth = (solarkWhPerMonth * (totalCost() / 24))
            )
        }
    }

    // Resets all of the UI-states when navigating to home-screen
    fun resetUIState() {
        _financeUIState.update {
            it.copy(
                dailyDataList = emptyList(),
                savingsPerMonth = 0.0,
                governmentalSupport = 0.0,
                enovaSupport = 0,
                lat = 0.0,
                lon = 0.0,
                kWhPerMonth = 0.0,
                area = "NO1",
                finished = false,
                internationalPointer = false,
                power = ""
            )
        }
    }

    fun setPower(power: String) {
        _financeUIState.update {
            it.copy(power = power)
        }

    }

    fun showDialog() {
        _financeUIState.update {
            it.copy(showDialog = true)
        }
    }

    fun hideDialog() {
        _financeUIState.update {
            it.copy(showDialog = false)
        }
    }

    fun setSnackbarMessage(msg: String?) {
        _financeUIState.update {
            it.copy(snackBarMessage = msg)
        }
    }

    fun setOnline(value: Boolean) {
        _financeUIState.update {
            it.copy(hasInternet = value)
        }
    }
}
