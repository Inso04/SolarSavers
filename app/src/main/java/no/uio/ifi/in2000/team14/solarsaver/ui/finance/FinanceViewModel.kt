package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.data.finance.repository.FinanceRepository
import java.net.UnknownHostException
import java.util.Calendar
import java.util.Date

class FinanceViewModel: ViewModel() {
    private val _financeRepository: FinanceRepository = FinanceRepository()

    private val _financeUIState = MutableStateFlow(FinanceUIState())
    val financeUIState = _financeUIState.asStateFlow()

    fun findYearAverage(area: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val calendar: Calendar = Calendar.getInstance()

            // Sets current date as end date for the interval
            val endDate: Date = calendar.time

            // Subtracts 365 days from current date to get start date
            calendar.add(Calendar.DAY_OF_YEAR, -365)
            val startDate: Date = calendar.time

            val startCalendar = Calendar.getInstance().apply { time = startDate }
            val endCalendar = Calendar.getInstance().apply { time = endDate }

            val scope = CoroutineScope(Dispatchers.IO)
            val deferredList = mutableListOf<Deferred<List<Double>>>()

            var currentYear = startCalendar.get(Calendar.YEAR)
            var currentMonth = startCalendar.get(Calendar.MONTH)

            while (startCalendar.before(endCalendar)) {
                deferredList.add(scope.async {
                    _financeRepository.getFinanceDataForMonth(
                        year = currentYear,
                        month = currentMonth,
                        area = area
                    )
                })

                startCalendar.add(Calendar.MONTH, 1)

                // Updates relevant/current year and month
                currentYear = startCalendar.get(Calendar.YEAR)
                currentMonth = startCalendar.get(Calendar.MONTH)
            }

            val averageList: List<List<Double>> = deferredList.awaitAll()

            _financeUIState.update { financeUIState ->
                financeUIState.copy(
                    coroutineYearlyAverage = averageList
                )
            }
        }
    }


//    fun findYearAverage() {
//        viewModelScope.launch (Dispatchers.IO) {
//            val yearList = try {
//                _financeRepository.getFinanceDataForYear(area = "NO1")
//            } catch (e: UnknownHostException) {
//                throw e
//            }
//
//            _financeUIState.update { financeUIState ->
//                financeUIState.copy(
//                    yearlyAverage = yearList
//                )
//            }
//        }
//    }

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