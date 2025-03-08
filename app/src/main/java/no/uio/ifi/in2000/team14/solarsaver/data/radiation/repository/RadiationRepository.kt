package no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository

import no.uio.ifi.in2000.team14.solarsaver.data.radiation.datasource.RadiationDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.model.MonthlyRadiation

class RadiationRepository {

    private val datasource: RadiationDatasource = RadiationDatasource()

    // Return a list of average radiations; Total, summertime and wintertime
    suspend fun getRadiationData(latitude: Double, longitude: Double): List<Double>{
        val radiationResults = datasource.getRadiationForLocation(latitude, longitude)

        // Calculate the historically average radiation for the location

        return calculateAverage(radiationResults)
    }

    private fun calculateAverage(items: List<MonthlyRadiation>): List<Double>{
        val summerMonths = listOf(4, 5, 6, 7, 8)
        val winterMonths = listOf(9, 10, 11, 12, 1, 2, 3)

        // Average radiation in the summer and winter
        val summerAverage = items.filter{ it.month in summerMonths }.map{ it.radiation }.average()
        val winterAverage = items.filter{ it.month in winterMonths }.map{ it.radiation }.average()

        // Regardless of period
        val overallAverage = items.map{ it.radiation }.average()

        return listOf(overallAverage, summerAverage, winterAverage)
    }
}
