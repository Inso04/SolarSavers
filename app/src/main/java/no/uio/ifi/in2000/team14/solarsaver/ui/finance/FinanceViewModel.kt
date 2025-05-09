package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.coordinates.repository.CoordinateRepository
import no.uio.ifi.in2000.team14.solarsaver.data.finance.repository.FinanceRepository
import java.util.Calendar

class FinanceViewModel : ViewModel() {

    private val _financeRepository: FinanceRepository = FinanceRepository()
    private val coordinateRepository: CoordinateRepository = CoordinateRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()
    private val _financeUIStateGetter: FinanceUIState
        get() = _financeUIState.value

    private var _dailyDataList = emptyList<Double>()

    fun setUIState(
        lat: Double,
        lon: Double,
        kwh: Double
    ) {

        _financeUIState.update {
            it.copy(lat = lat, lon = lon, kWhPerMonth = kwh)
        }

        val calendar: Calendar = Calendar.getInstance()
        findDailyCost(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH),
            day = calendar.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun findDailyCost(year: Int, month: Int, day: Int) {
        viewModelScope.launch(Dispatchers.IO) {

            try {
                val area: String? = coordinateRepository.getRegionFromCoordinates(
                    _financeUIStateGetter.lat,
                    _financeUIStateGetter.lon
                )

                val list: List<Double> = _financeRepository.getFinanceDataForDate(
                    year = year,
                    month = month,
                    day = day,
                    area = area!!
                )

                _dailyDataList = list

                _financeUIState.update { financeUIState ->
                    financeUIState.copy(
                        dailyDataList = list,
                        internationalPointer = false
                    )
                }
            } catch (e: IllegalArgumentException) {
                _financeUIState.update { financeUIState ->
                    financeUIState.copy(
                        internationalPointer = true
                    )
                }
            }
        }
    }

    fun calculateGovernmentalSupport() {
        var economicSavings = 0.0

        _dailyDataList.forEach { hour ->
            if (hour > 0.75) {
                economicSavings += 0.75 + ((hour - 0.75) * 0.1)
            }
        }

        _financeUIState.update { financeUIState ->
            financeUIState.copy(
                governmentalSupport = economicSavings
            )
        }
    }

    fun calculateEnovaSupport() {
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

    fun calculateEstimatedSavingsPerMonth() {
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

    fun isLoading(): Boolean {
        return _financeUIState.value.kWhPerMonth == 0.0
    }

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
            )
        }
    }
}