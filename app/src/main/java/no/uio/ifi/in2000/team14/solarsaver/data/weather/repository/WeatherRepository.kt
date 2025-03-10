package no.uio.ifi.in2000.team14.solarsaver.data.weather.repository

import no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource.FrostDatasource

class WeatherRepository {

    private val datasource = FrostDatasource(clientId = "bf9bb916-9b2d-48c1-b521-77040f83b947", clientPassword = "7d4c6c4b-b118-46f0-96ac-c44bf86c0ef5")

    suspend fun getCurrentWeatherData(longitude: Double, latitude: Double): List<Double>{

        val locationIds = datasource.getLocationInfo(longitude, latitude).map { it.id }
        val observations = datasource.getObservations(locationIds)

        val temperatureDataAverage = if (observations.none { it.elementId == "air_temperature" }) 0.0
                                     else observations.filter { it.elementId == "air_temperature" }.map { it.value }.average()

        val cloudDataAverage = if (observations.none { it.elementId == "cloud_area_fraction" }) 0.0
                               else observations.filter { it.elementId == "cloud_area_fraction" }.map { it.value }.average()

        val snowDataAverage = if (observations.none { it.elementId == "snow_coverage_type" }) 0.0
                              else observations.filter { it.elementId == "snow_coverage_type" }.map { it.value }.average()


        return listOf(temperatureDataAverage, cloudDataAverage, snowDataAverage)
    }

    suspend fun getHistoricalAverageWeatherData(longitude: Double, latitude: Double, timeframe: String): List<Double>{

        val locationIds = datasource.getLocationInfo(longitude, latitude, timeframe).map { it.id }
        val observations = datasource.getObservations(locationIds, timeframe)

        val temperatureDataAverage = observations.filter { it.elementId == "mean(air_temperature P1M)" }.map { it.value }.average()
        val cloudDataAverage = observations.filter { it.elementId == "mean(cloud_area_fraction P1M)" }.map { it.value }.average()
        val snowDataAverage = observations.filter { it.elementId == "mean(snow_coverage_type P1M)" }.map { it.value }.average()

        return listOf(temperatureDataAverage, cloudDataAverage, snowDataAverage)
    }
}