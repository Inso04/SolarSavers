package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import no.uio.ifi.in2000.team14.solarsaver.data.finance.model.FinanceInfo
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Dates
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.DropDownMenu
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.PriceArea

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    navController: NavController,
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier) {

    // viewModel.findMonthlyAverage(year = 2024, month = 1)
    viewModel.findYearAverage(area = "NO1")

    val uiState by viewModel.financeUIState.collectAsState()

    var year by remember { mutableStateOf(value = "") }
    var month by remember { mutableStateOf(value = "") }
    var day by remember { mutableStateOf(value = "") }
    var areas: Name by remember { mutableStateOf(PriceArea.NO1) }
    var date: Name by remember { mutableStateOf(Dates.DATE1) }
    var financeData by remember { mutableStateOf<List<FinanceInfo>>(emptyList()) }

    var areasExpanded: Boolean by remember { mutableStateOf(false) }
    var dateExpanded: Boolean by remember { mutableStateOf(false) }

    // Check if inputs are empty
    val isButtonEnabled by remember {
        derivedStateOf {
            year.isNotEmpty() &&
            month.isNotEmpty() &&
            day.isNotEmpty()
        }
    }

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
                ),
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,

                ) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "Skriv inn din dag, måned og år")
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = day,

                        onValueChange = { if (it.isDigitsOnly()) day = it },
                        label = { Text(text = "dag") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = month,
                        onValueChange = { if (it.isDigitsOnly()) month = it },
                        label = { Text(text = "måned") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { if (it.isDigitsOnly()) year = it },
                        label = { Text(text = "år") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "Velg området du tilhører og tidsintervallet du er interresert i")
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        DropDownMenu(
                            nameList = PriceArea.entries,
                            chosenOption = areas,
                            onOptionChange = {areas = it},
                            expanded = areasExpanded,
                            setExpanded = {areasExpanded = it},
                            label = "Velg tidsintervall"

                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        DropDownMenu(
                            nameList = Dates.entries,
                            chosenOption = date,
                            onOptionChange = {date = it},
                            expanded = dateExpanded,
                            setExpanded = {dateExpanded = it},
                            label = "Velg tidsintervall"

                        )
                    }

                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    // TODO: onClick funksjon
                    onClick = {
                        /*viewModel.onButtonClick(
                            address,
                            textArea.toDouble(),
                            textDegrees.toDouble(),
                            chosenOption
                        )*/
                    },
                    enabled = isButtonEnabled,
                    colors = ButtonColors(
                        containerColor = buttonColor, // uses buttonColor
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
                Text("Output:")
                Text(uiState.coroutineYearlyAverage.toString())
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenPreview() {
    FinanceScreen(navController = rememberNavController(), viewModel = FinanceViewModel())
}
