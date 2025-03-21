package no.uio.ifi.in2000.team14.solarsaver.data.finance.repository

import android.util.Log
import no.uio.ifi.in2000.team14.solarsaver.data.finance.datasource.FinanceDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo
import java.util.Calendar
import java.util.Date

class FinanceRepository {

    private val _datasource: FinanceDatasource = FinanceDatasource()

    private suspend fun _getFinanceDataForDate(year: Int, month: Int, day: Int, area: String = "NO1"): List<FinanceInfo> {

        var monthString = month.toString()
        var dayString = day.toString()

        if (month < 10) monthString = "0$monthString"
        if (day < 10) dayString = "0$dayString"

        Log.d("MonthString", monthString)
        Log.d("DayString", dayString)

        val financeResults = _datasource.getFinanceDataForDate(year = year.toString(), month = monthString, day = dayString, area = area)
        return financeResults
    }

    suspend fun getFinanceDataForYear(area: String): List<Double> {
        val calendar: Calendar = Calendar.getInstance()


        // Sett dagens dato som sluttdato for intervallet
        val endDate: Date = calendar.time


        // Trekke 365 dager fra dagens dato for å få startdatoen
        calendar.add(Calendar.DAY_OF_YEAR, -365)
        val startDate: Date = calendar.time

        val averageList = mutableListOf<Double>()
        val startCalendar = Calendar.getInstance().apply { time = startDate }

        // Initialiser startmåned og år
        var currentYear = startCalendar.get(Calendar.YEAR)
        var currentMonth = startCalendar.get(Calendar.MONTH)

        val endCalendar = Calendar.getInstance().apply { time = endDate }

        // Iterer så lenge vi ikke har nådd eller gått forbi sluttdatoen
        while (startCalendar.before(endCalendar)) {
            val monthlyAverage = _getFinanceDataForMonth(currentYear, currentMonth, area)
            averageList.add(monthlyAverage)

            // Legg til én måned
            startCalendar.add(Calendar.MONTH, 1)

            // Oppdater gjeldende år og måned
            currentYear = startCalendar.get(Calendar.YEAR)
            currentMonth = startCalendar.get(Calendar.MONTH)
        }

        return averageList
    }

    suspend fun getFinanceDataForMonth(year: Int, month: Int, area: String = "NO1"): List<Double> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)

        // Sett til første dag i måneden
        calendar[Calendar.DAY_OF_MONTH] = 1
        val maxDay: Int = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val averageList = mutableListOf<Double>()
        // Loop over alle dager i måneden
        for (day: Int in 1..maxDay) {
            calendar[Calendar.DAY_OF_MONTH] = day
            averageList += _getAverageFinanceDataForDate(year, month, day, area)
        }

        return averageList
    }

    private suspend fun _getFinanceDataForMonth(year: Int, month: Int, area: String = "NO1"): Double {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)

        // Sett til første dag i måneden
        calendar[Calendar.DAY_OF_MONTH] = 1
        val maxDay: Int = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        var average = 0.0
        // Loop over alle dager i måneden
        for (day: Int in 1..maxDay) {
            calendar[Calendar.DAY_OF_MONTH] = day
            average += _getAverageFinanceDataForDate(year, month, day, area)
        }

        return average/maxDay

    }

    private suspend fun _getAverageFinanceDataForDate(year: Int, month: Int, day: Int, area: String = "NO1"): Double {
        val financeDayResults = _getFinanceDataForDate(year, month, day, area)

        var average = 0.0
        financeDayResults.forEach { hour ->
            average += hour.NOK_per_kWh
        }

        return average/financeDayResults.size
    }
}
