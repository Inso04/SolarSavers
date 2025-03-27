package no.uio.ifi.in2000.team14.solarsaver.ui.location

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import no.uio.ifi.in2000.team14.solarsaver.DataScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import org.maplibre.android.maps.Style
import org.ramani.compose.MapLibre
import org.ramani.compose.MapProperties
import org.ramani.compose.Symbol
import org.ramani.compose.UiSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(navController: NavController, viewModel: LocationScreenViewModel) {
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

            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                MapLibre(
                    modifier = Modifier.fillMaxSize(),
                    onMapClick = {
                        viewModel.onCoordinateChange(it)
                    },
                    cameraPosition = state.cameraPosition,
                    styleBuilder = Style.Builder()
                        .fromUri("https://api.maptiler.com/maps/basic-v2/style.json?key=D9c6YaVwQPc9K4edMDf1"),
                    properties = MapProperties(
                        maxPitch = 0.0,
                        minZoom = LocationUIState().cameraPosition.zoom
                    ),
                    uiSettings = UiSettings(
                        isLogoEnabled = false,
                        isAttributionEnabled = false,
                        rotateGesturesEnabled = false
                    )
                ) {
                    val coordinate = state.coordinate
                    coordinate?.let {
                        Symbol(
                            center = coordinate
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TextField(
                        value = state.address,
                        onValueChange = { viewModel.onAddressChange(it) },
                        label = { Text(text = "Adresse") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(top = 10.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { keyboardController?.hide(); viewModel.onAddressCommitted() }),
                        shape = RoundedCornerShape(10.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            IconButton(
                                modifier = Modifier.padding(end = 7.dp),
                                colors = IconButtonColors(
                                    containerColor = buttonColor,
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.Gray,
                                    disabledContentColor = Color.Black
                                ),
                                onClick = { viewModel.zoomIn() },
                                content = {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = "zoom inn",
                                        tint = Color.White
                                    )
                                }
                            )
                            IconButton(
                                modifier = Modifier.padding(end = 7.dp),
                                colors = IconButtonColors(
                                    containerColor = buttonColor,
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.Gray,
                                    disabledContentColor = Color.Black
                                ),
                                onClick = { viewModel.zoomOut() },
                                content = {
                                    Icon(
                                        Icons.Filled.Clear,
                                        contentDescription = "zoom ut",
                                        tint = Color.White
                                    )
                                }
                            )
                            Button(
                                onClick = {
                                    navController.navigate(
                                        DataScreen(
                                            state.coordinate!!.latitude,
                                            state.coordinate!!.longitude
                                        )
                                    )
                                },
                                modifier = Modifier.padding(bottom = 10.dp, end = 7.dp),
                                colors = ButtonColors(
                                    containerColor = buttonColor,
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.Gray.copy(alpha = 0.5f),
                                    disabledContentColor = Color.Black.copy(alpha = 0.5f),
                                ),
                                enabled = state.hasLocation
                            ) {
                                Text("Ferdig")
                            }
                        }


                    }
                }

            }
        }
    }
}