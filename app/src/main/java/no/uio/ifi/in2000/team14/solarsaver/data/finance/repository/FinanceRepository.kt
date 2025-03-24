package no.uio.ifi.in2000.team14.solarsaver.data.finance.repository

import android.util.Log
import no.uio.ifi.in2000.team14.solarsaver.data.finance.datasource.FinanceDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo
import java.util.Calendar
import java.util.Date

class FinanceRepository {
    private val _datasource: FinanceDatasource = FinanceDatasource()

    private suspend fun _getFinanceDataForDate(year: Int, month: Int, day: Int, area: String = "NO1"): List<FinanceInfo>? {
        // Inputs under 10 will be be formated as 01 - 09, number 10 will skip that and just become string
        val formattedMonth = "%02d".format(month+1)  // Needs to be month+1 due to January being month 0 in input, but API month 1 in API
        val formattedDay = "%02d".format(day)

        val financeResults = _datasource.getFinanceDataForDate(
            year = year.toString(), // formated due to url not handling int
            month = formattedMonth, // was formated to string above
            day = formattedDay,     // was formated to string above
            area = area
        )
        return financeResults
    }

    suspend fun getFinanceDataForYear(area: String): List<Double> {
        val calendar: Calendar = Calendar.getInstance()

        // Sets current date as end date for the interval
        val endDate: Date = calendar.time

        // Subtracts 365 days from current date to get start date
        calendar.add(Calendar.DAY_OF_YEAR, -365)
        val startDate: Date = calendar.time

        val averageList = mutableListOf<Double>()
        val startCalendar = Calendar.getInstance().apply { time = startDate }

        // Initialize start month and year
        var currentYear = startCalendar.get(Calendar.YEAR)
        var currentMonth = startCalendar.get(Calendar.MONTH)

        val endCalendar = Calendar.getInstance().apply { time = endDate }

        // Iterates as long as we haven't made it or gone over the end date
        while (startCalendar.before(endCalendar)) {
            val monthlyAverage = _getFinanceDataForMonth(currentYear, currentMonth, area)
            averageList.add(monthlyAverage)

            // Adds one month
            startCalendar.add(Calendar.MONTH, 1)

            // Updates relevant/current(?) year and month
            currentYear = startCalendar.get(Calendar.YEAR)
            currentMonth = startCalendar.get(Calendar.MONTH)

            if (currentMonth == 12) {  // When the Calendar/month becomes "UNDECEMBER", an illegal month according to the Gregorian calendar
                currentMonth = startCalendar.get(Calendar.MONTH+1)  // Sets the month to Janurary
            }
        }
        return averageList
    }

    suspend fun getFinanceDataForMonth(year: Int, month: Int, area: String = "NO1"): List<Double> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)

        // Sets to first day of the month
        calendar[Calendar.DAY_OF_MONTH] = 1
        val maxDay: Int = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val averageList = mutableListOf<Double>()
        // Loops over all days in the month
        for (day: Int in 1..maxDay) {
            calendar[Calendar.DAY_OF_MONTH] = day
            val dailyAverage: Double? = _getAverageFinanceDataForDate(year, month, day, area)
            if (dailyAverage != null) {
                averageList.add(dailyAverage)
            }
        }
        Log.d("MaxDayInMonth", "$month: $maxDay")
        Log.d("ReturnConfirmed", "Listen for måned $month er returnert - $averageList")
        return averageList
    }

    private suspend fun _getFinanceDataForMonth(year: Int, month: Int, area: String = "NO1"): Double {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)

        // Sets to first day of the month
        calendar[Calendar.DAY_OF_MONTH] = 1
        val maxDay: Int = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        var average = 0.0
        // Loops over all days in the month
        for (day: Int in 1..maxDay) {
            calendar[Calendar.DAY_OF_MONTH] = day
            val dailyAverage: Double? = _getAverageFinanceDataForDate(year, month, day, area)
            if (dailyAverage != null) {
                average += dailyAverage
            }
        }
        return average/maxDay
    }

    private suspend fun _getAverageFinanceDataForDate(year: Int, month: Int, day: Int, area: String = "NO1"): Double? {
        val financeDayResults = _getFinanceDataForDate(year, month, day, area)

        var average = 0.0
        financeDayResults?.forEach { hour ->
            average += hour.NOK_per_kWh
        }

        return if (financeDayResults != null) {
            average/financeDayResults.size
        } else {
            null
        }
    }
}