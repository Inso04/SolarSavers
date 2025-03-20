package no.uio.ifi.in2000.team14.solarsaver.ui.location

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import org.ramani.compose.MapLibre

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen() {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor, //uses topBarColor
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor  //uses topBarColor
                )
            )
        }
    ) {innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            MapLibre(modifier = Modifier.fillMaxSize())
        }
    }
}