package no.uio.ifi.in2000.team14.solarsaver.data.finance.model

data class FinancialTestItem(
    val EUR_per_kWh: Double,
    val EXR: Double,
    val NOK_per_kWh: Double,
    val time_end: String,
    val time_start: String
)