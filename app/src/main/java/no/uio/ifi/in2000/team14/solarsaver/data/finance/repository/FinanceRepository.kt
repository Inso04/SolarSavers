package no.uio.ifi.in2000.team14.solarsaver.data.finance.repository

import no.uio.ifi.in2000.team14.solarsaver.data.finance.datasource.FinanceDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo

class FinanceRepository {
    private val _datasource: FinanceDatasource = FinanceDatasource()

    suspend fun getFinanceDataForDate(
        year: Int,
        month: Int,
        day: Int,
        area: String = "NO1"
    ): List<Double> {
        // Inputs under 10 will be be formated as 01 - 09, number 10 will skip that and just become string
        val formattedMonth: String = "%02d".format(month)
        val formattedDay: String = "%02d".format(day)

        val financeResults: List<FinanceInfo>? = _datasource.getFinanceDataForDate(
            year = year.toString(), // formated due to url not handling int
            month = formattedMonth, // was formated to string above
            day = formattedDay,     // was formated to string above
            area = area
        )

        val financeList: MutableList<Double> = mutableListOf()

        financeResults?.forEach { hour ->
            financeList.add(hour.NOK_per_kWh)
        }

        return financeList
    }

    suspend fun getAverageFinanceDataForDate(
        year: Int,
        month: Int,
        day: Int,
        area: String = "NO1"
    ): Double {
        val financeDayResults: List<Double> = getFinanceDataForDate(year, month, day, area)

        var average = 0.0
        financeDayResults.forEach { hour ->
            average += hour
        }

        return average / financeDayResults.size
    }
}