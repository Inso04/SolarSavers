package no.uio.ifi.in2000.team14.solarsaver.ui.home

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.DropDownMenu
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    var address: String by remember { mutableStateOf(value = "") }
    var textArea: String by remember { mutableStateOf(value = "") }
    var textDegrees: String by remember { mutableStateOf(value = "") }

    var chosenOption: Name by remember { mutableStateOf(Direction.NORTH) }
    var expanded: Boolean by remember { mutableStateOf(false) }

    val uiState by viewModel.homeUIState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Check if inputs are empty
    val isButtonEnabled by remember {
        derivedStateOf {
            address.isNotBlank() &&
                    textArea.toDoubleOrNull() != null &&
                    textDegrees.toDoubleOrNull() != null
        }
    }

    // Launches the snackbarmessage if it is not null on recomposition
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(it)
                viewModel.clearSnackbarMessage()
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors(
                    scrolledContainerColor = topBarColor,
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor
                ),
            )
        },
        snackbarHost = { CustomSnackbar(snackbarHostState = snackbarHostState) },

        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,

                ) {
                Spacer(modifier = Modifier.height(100.dp))
                Text(text = "Skriv inn din adresse:")
                /*
                Known bug: Æ, Ø and Å is not allowed to type in the input field of "Adresse"
                 */
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(text = "Adresse") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .padding(8.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Areal:"
                        )
                        OutlinedTextField(
                            value = textArea,
                            onValueChange = { if (it.isDigitsOnly()) textArea = it },
                            modifier = Modifier.width(130.dp),
                            label = { Text(text = "Areal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            suffix = { Text(text = "m\u00B2") }
                        )
                    }
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Takets vinkel:")

                        OutlinedTextField(
                            value = textDegrees,
                            onValueChange = { if (it.isDigitsOnly()) textDegrees = it },
                            modifier = Modifier.width(130.dp),
                            label = { Text(text = "Grader") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            suffix = { Text(text = "\u00B0") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                DropDownMenu(
                    nameList = Direction.entries,
                    chosenOption = chosenOption,
                    onOptionChange = { chosenOption = it },
                    expanded = expanded,
                    setExpanded = { expanded = it },
                    label = "Velg retning"
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        viewModel.onButtonClick(
                            address,
                            textArea.toDouble(),
                            textDegrees.toDouble(),
                            chosenOption
                        )
                    },
                    enabled = isButtonEnabled,
                    colors = ButtonColors(
                        containerColor = buttonColor,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.White
                        ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 50.dp, end = 50.dp)
                ) {
                    Text(text = "Beregn estimert energi")
                }

                Spacer(modifier = Modifier.height(20.dp))
                ResultCard(viewModel)
            }
        }
    )
}

@Composable
fun ResultCard(viewModel: HomeViewModel, modifier: Modifier = Modifier){
    val uiState by viewModel.homeUIState.collectAsState()

    Card(modifier = Modifier.padding(8.dp)){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            Text(
                text = "Estimert netto inkommende solstråling",
                modifier = Modifier.padding(10.dp)
            )
            Text(
                text = "${Math.round(uiState.incomingSolarEnergy)} kWh/m²/måned"
            )
            Text(
                text = "Estimert månedlig strømproduksjon",
                modifier = Modifier.padding(10.dp)
            )
            Text(
                text = "${Math.round(uiState.expectedPowerProduction)} kWh/måned",
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(navController = rememberNavController(), viewModel = HomeViewModel())
}
