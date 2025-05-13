package no.uio.ifi.in2000.team14.solarsaver.data.finance.datasource

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo
import java.net.UnknownHostException

// Datasource for HvaKosterStrommen-api
class FinanceDatasource {

    private val ktorHttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
        // with logging for debugging purposes
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
    }

    // Same procedure: Format -> serialize -> return responses or throw errors
    suspend fun getFinanceDataForDate(
        year: String,
        month: String,
        day: String,
        area: String
    ): List<FinanceInfo>? {
        // needed to split the url with a '+' due to it not being able to handle the underscore at $day_$area
        Log.d("RunningTestBefore", "Dette er før krasj")

        val url: String =
            "https://www.hvakosterstrommen.no/api/v1/prices/$year/$month-$day" + "_$area.json"

        Log.d("Monthstring", month)
        Log.d("Daystring", day)

        return try {
            val serializedResponse: List<FinanceInfo> = ktorHttpClient.get(url).body()
            serializedResponse

        } catch (e: UnknownHostException) {
            throw e
        } catch (e: NoTransformationFoundException) {  // Invalid date
            Log.w("DateWarning", "$year-$month-$day is not a legal date")
            null
        } catch (e: JsonConvertException) {
            Log.w("ConvertWarning", "$year-$month-$day is date. $area is area")
            null
        }
    }

}
