package no.uio.ifi.in2000.team14.solarsaver.data.weather.repository

import no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource.FrostDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.ObservationInfo

class WeatherRepository {

    private val datasource = FrostDatasource()

    suspend fun getCurrentWeatherData(longitude: Double, latitude: Double): List<ObservationInfo>{

        val locationId = datasource.getLocationInfo(longitude, latitude)[0].id
        val cloudData = datasource.getObservation(locationId, "cloud")
        val snowData = datasource.getObservation(locationId, "snow")
        val temperatureData = datasource.getObservation(locationId, "temperature")

        return listOf(cloudData[0], snowData[0], temperatureData[0])
    }

    suspend fun getHistoricalAverageWeatherData(longitude: Double, latitude: Double, timeframe: String): List<Double>{

        val locationId = datasource.getLocationInfo(longitude, latitude)[0].id
        val cloudDataAverage = datasource.getObservation(locationId, "cloud", timeframe).map{it.value}.average()
        val snowDataAverage = datasource.getObservation(locationId, "snow", timeframe).map{it.value}.average()
        val temperatureDataAverage = datasource.getObservation(locationId, "temperature", timeframe).map{it.value}.average()

        return listOf(cloudDataAverage, snowDataAverage, temperatureDataAverage)
    }
}