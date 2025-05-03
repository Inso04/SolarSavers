package no.uio.ifi.in2000.team14.solarsaver.ui.weather

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.LoadingScreen
import kotlin.math.roundToInt


@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    navController: NavController,
    viewModel: WeatherViewModel
){

    val state by viewModel.weatherUIState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(LocationScreen(false)) }) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            tint = Color.Black,
                            contentDescription = "Home"
                        )
                    }
                },
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor,
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor
                ),
                actions = {
                    IconButton(onClick = {viewModel.showDialog()}){
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Informasjon"
                        )
                    }
                }
            )
        },
        bottomBar = {
            CustomBottomAppBar(
                listOf(
                    Triple(
                        "Results",
                        { Icon(painterResource(R.drawable.results), "Results") },
                        { navController.navigate(ProductionScreen) }
                    ),
                    Triple(
                        "Finance",
                        { Icon(painterResource(R.drawable.finance), "Finance") },
                        { navController.navigate(FinanceScreen) }
                    ),
                    Triple(
                        "Weather",
                        { Icon(painterResource(R.drawable.weather), "Weather") },
                        { navController.navigate(WeatherScreen) }
                    )
                ), 2
            )
        }
    ){ innerPadding ->

        if (state.radiation == 0.0){
            LoadingScreen()
        } else {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center

            ) {
                if (state.showDialog) {
                    Information(onDismiss = { viewModel.hideDialog() })
                }
                Text(
                    text = "Gjennomsnittlige værvariabler for din lokasjon i løpet av et år",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 20.dp, top = 10.dp)
                )
                HorizontalDivider(
                    modifier = Modifier
                        .height(3.dp)
                        .background(Color.Black)
                )
                LazyColumn(
                    modifier = Modifier.padding(
                        start = 10.dp,
                        bottom = 10.dp,
                        end = 30.dp,
                        top = 10.dp
                    )
                ) {
                    item {
                        WeatherCard(R.drawable.clouds, "Skydekke", viewModel.calculateCloudLevel())
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.height(5.dp))
                    }
                    item {
                        WeatherCard(
                            R.drawable.temperature,
                            "Temperatur",
                            "${String.format("%.1f", state.temperature)} °C"
                        )
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.height(5.dp))
                    }
                    item {
                        WeatherCard(R.drawable.snow, "Snø", viewModel.calculateSnowLevel())
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.height(5.dp))
                    }
                    item {
                        WeatherCard(
                            R.drawable.radiation,
                            "Solstråling",
                            viewModel.calculateRadiationLevel()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCard(
    painter: Int,
    headline: String,
    value: String
){
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(0.4f)
        ) {
            Text(
                text = headline,
                textAlign = TextAlign.Justify,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(100.dp),
                painter = painterResource(painter),
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
        }
        Text(
            text = value,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.3f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WeatherScreenPreview() {
}