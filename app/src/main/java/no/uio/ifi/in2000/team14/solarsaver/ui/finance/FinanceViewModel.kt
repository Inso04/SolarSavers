package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.finance.repository.FinanceRepository

class FinanceViewModel : ViewModel() {
    private val _financeRepository: FinanceRepository = FinanceRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()

    init{
        findDailyCost(
            year = 2025,
            month = 1,
            day = 1,
            area = "NO1" // make sure to get the area from the function in coordinaterepository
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

            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    dailyDataList = list
                )
            }
        }
    }
}