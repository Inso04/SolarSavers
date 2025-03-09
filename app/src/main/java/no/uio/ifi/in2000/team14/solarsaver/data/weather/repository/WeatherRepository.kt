package no.uio.ifi.in2000.team14.solarsaver.data.weather.repository

import no.uio.ifi.in2000.team14.solarsaver.data.weather.datasource.FrostDatasource
import no.uio.ifi.in2000.team14.solarsaver.data.weather.model.ObservationInfo

class WeatherRepository {

    private val datasource = FrostDatasource(clientId = "bf9bb916-9b2d-48c1-b521-77040f83b947", clientPassword = "7d4c6c4b-b118-46f0-96ac-c44bf86c0ef5")

    suspend fun getCurrentWeatherData(longitude: Double, latitude: Double): List<ObservationInfo>{

        val locationIdsForCloud = datasource.getLocationInfo(longitude, latitude, "cloud").map{ it.id }
        //val locationIdsForSnow = datasource.getLocationInfo(longitude, latitude, "snow").map{ it.id }
        //val locationIdsForTemperature = datasource.getLocationInfo(longitude, latitude, "temperature").map{ it.id }

        val cloudData = datasource.getObservation(locationIdsForCloud, "cloud")
        //val snowData = datasource.getObservation(locationIdsForSnow, "snow")
        //val temperatureData = datasource.getObservation(locationIdsForTemperature, "temperature")

        return cloudData
    }

    suspend fun getHistoricalAverageWeatherData(longitude: Double, latitude: Double, timeframe: String): List<Double>{

        val locationIdsForCloud = datasource.getLocationInfo(longitude, latitude, "cloud", timeframe).map{ it.id }
        //val locationIdsForSnow = datasource.getLocationInfo(longitude, latitude, "snow", timeframe).map{ it.id }
        //val locationIdsForTemperature = datasource.getLocationInfo(longitude, latitude, "temperature", timeframe).map{ it.id }

        val cloudDataAverage = datasource.getObservation(locationIdsForCloud, "cloud", timeframe).map{it.value}.average()
        //val snowDataAverage = datasource.getObservation(locationIdsForSnow, "snow", timeframe).map{it.value}.average()
        //val temperatureDataAverage = datasource.getObservation(locationIdsForTemperature, "temperature", timeframe).map{it.value}.average()

        return listOf(cloudDataAverage,
            //snowDataAverage, temperatureDataAverage)
        )
    }
}