package no.uio.ifi.in2000.team14.solarsaver.data.finance.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfoList
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinancialTest
import java.net.UnknownHostException

class FinanceDatasource {

    private val ktorHttpClient = HttpClient{
        install(ContentNegotiation){
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
        install(Logging){
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
    }

    suspend fun getFinanceDataForDate(year: String, month: String, day: String, area: String = "NO1"): List<FinanceInfo> {
        val url: String = "https://www.hvakosterstrommen.no/api/v1/prices/$year/$month-$day"+"_$area.json"

        return try {
            val serializedResponse = ktorHttpClient.get(url)
            serializedResponse.body()
        } catch (e: UnknownHostException) {
            throw e
        }
    }

}
