package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.finance.repository.FinanceRepository
import java.net.UnknownHostException

class FinanceViewModel: ViewModel() {
    /*
    TODO: Check if 00 month (check logcat) can be fixed. If so, revert all previous bug-fixes for
     non-leap year. Suspicion: When turning to a new year, the calender starts at 00. We need 01.
     */

    private val _financeRepository: FinanceRepository = FinanceRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()

    fun findYearAverage() {
        viewModelScope.launch (Dispatchers.IO) {
            val yearList = try {
                _financeRepository.getFinanceDataForYear(area = "NO1")
            } catch (e: UnknownHostException) {
                throw e
            }

            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    yearlyAverage = yearList
                )
            }
        }
    }

    fun findMonthlyAverage(year: Int, month: Int, area: String = "NO1") {
        viewModelScope.launch (Dispatchers.IO) {
            val monthList = try {
                _financeRepository.getFinanceDataForMonth(year = year, month = month, area = area)
            } catch (e: UnknownHostException) {
                throw e
            }

            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    montlyAverage = monthList
                )
            }
        }
    }
}