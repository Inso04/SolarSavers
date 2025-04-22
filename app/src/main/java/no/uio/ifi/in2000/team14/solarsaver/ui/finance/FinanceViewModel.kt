package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.finance.repository.FinanceRepository
import java.util.Calendar

class FinanceViewModel : ViewModel() {
    private val _financeRepository: FinanceRepository = FinanceRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()
    private val _financeUIStateGetter: FinanceUIState
        get() = _financeUIState.value

    private var _dailyDataList = emptyList<Double>()

    init {
        val calendar: Calendar = Calendar.getInstance()
        findDailyCost(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH),
            day = calendar.get(Calendar.DAY_OF_MONTH),
            area = _financeUIStateGetter.area
        )
    }

    private fun findDailyCost(year: Int, month: Int, day: Int, area: String) {
        viewModelScope.launch(Dispatchers.IO) {

            val list: List<Double> = _financeRepository.getFinanceDataForDate(
                year = year,
                month = month,
                day = day,
                area = area
            )

            _dailyDataList = list

            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    dailyDataList = list
                )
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

        val supportPerkWp = 1250
        val numberOfkWp: Int = (_financeUIStateGetter.kWhPerMonth * 12) / 1000

        val additionalSupport = supportPerkWp * numberOfkWp

        _financeUIState.update { financeUIState ->
            financeUIState.copy(
                enovaSupport = (installationSupport + additionalSupport)
            )
        }
    }

    fun calculateEstimatedSavingsPerMonth(estimatedConsumption: Int) {
        val solarkWhPerMonth: Int = _financeUIStateGetter.kWhPerMonth

        val actualkWhPerMonth: Int = estimatedConsumption - solarkWhPerMonth

        val totalCost: () -> Double = {
            var total = 0.0
            _dailyDataList.forEach { hour ->
                total += hour
            }
            total
        }

        _financeUIState.update { financeUIState ->
            financeUIState.copy(
                savingsPerMonth = (actualkWhPerMonth * totalCost())
            )
        }
    }
}