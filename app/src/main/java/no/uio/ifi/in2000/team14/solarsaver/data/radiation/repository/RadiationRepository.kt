package no.uio.ifi.in2000.team14.solarsaver.data.radiation.repository

import no.uio.ifi.in2000.team14.solarsaver.data.radiation.datasource.RadiationDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.radiation.model.MonthlyRadiation

// Repo for radiation data from PVGIS
class RadiationRepository {

    private val datasource: RadiationDatasource = RadiationDatasource()

    // Returns a list of average radiations in kW/m^2/month ; Total, summertime and wintertime over multiple years
    suspend fun getRadiationData(latitude: Double, longitude: Double): List<Double> {

        return try {
            val radiationResults = datasource.getRadiationForLocation(latitude, longitude)
            calculateAverage(radiationResults)
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the average radiations in kW/m^2 for the specified month over the years
    suspend fun getRadiationDataForMonth(latitude: Double, longitude: Double, month: Int): Double {

        return try {
            val radiationResults = datasource.getRadiationForLocation(latitude, longitude)
            radiationResults.filter { it.month == month }.map { it.radiation }.average()
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    // Helper function to split the data into summer, winter and total
    private fun calculateAverage(items: List<MonthlyRadiation>): List<Double> {
        val summerMonths = listOf(4, 5, 6, 7, 8)
        val winterMonths = listOf(9, 10, 11, 12, 1, 2, 3)

        // Average radiation in the summer and winter
        val summerAverage = items.filter { it.month in summerMonths }.map { it.radiation }.average()
        val winterAverage = items.filter { it.month in winterMonths }.map { it.radiation }.average()

        // Regardless of period:
        val overallAverage = items.map { it.radiation }.average()

        return listOf(overallAverage, summerAverage, winterAverage)
    }
}
