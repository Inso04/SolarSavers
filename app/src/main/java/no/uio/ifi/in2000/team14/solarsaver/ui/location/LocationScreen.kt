package no.uio.ifi.in2000.team14.solarsaver.ui.location

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import org.maplibre.android.maps.Style
import org.ramani.compose.MapLibre
import org.ramani.compose.Symbol

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(viewModel: LocationScreenViewModel) {
    val state by viewModel.locationUIState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(topBar = {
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
    }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            OutlinedTextField(
                value = state.address,
                onValueChange = { viewModel.onAddressChange(it) },
                label = { Text(text = "Adresse") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide(); viewModel.onAddressCommitted() })
            )

            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                MapLibre(
                    modifier = Modifier.fillMaxSize(),
                    onMapClick = {
                        viewModel.onCoordinateChange(it)
                    },
                    cameraPosition = state.cameraPosition,
                    styleBuilder = Style.Builder()
                        .fromUri("https://api.maptiler.com/maps/basic-v2/style.json?key=D9c6YaVwQPc9K4edMDf1")
                ) {
                    val coordinate = state.coordinate
                    coordinate?.let {
                        Symbol(
                            center = coordinate
                        )
                    }
                }
            }
        }
    }
}