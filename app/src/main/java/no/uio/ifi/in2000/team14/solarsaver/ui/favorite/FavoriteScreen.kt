package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.StartScreen
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.CustomSnackbar
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Information
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.InformationCardList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    navController: NavController,
    viewModel: FavoriteScreenViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    val showInfoDialog by viewModel.showInfoDialog.collectAsState()
    // For delete confirmation
    val itemToDelete by viewModel.itemToDelete.collectAsState()
    // For editing — could later show an edit dialog
    val itemToEdit by viewModel.itemToEdit.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    // When navigated to update favorites from database
    LaunchedEffect(Unit) {
        viewModel.updateFavorites()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = { Text("SolarSaver", fontWeight = FontWeight.Bold) },
                colors = TopAppBarColors (
                    scrolledContainerColor = topBarColor,
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black,
                    actionIconContentColor = Color.White,
                    containerColor = topBarColor

                ),
                actions = {
                    IconButton(onClick = { viewModel.setShowInfoDialog(true) }) {
                        Icon(Icons.Outlined.Info, contentDescription = "Informasjon")
                    }
                }
            )
        },
        snackbarHost = { CustomSnackbar(snackBarHostState) },
        bottomBar = {
            CustomBottomAppBar(
                listOf(
                    Triple(
                        "Kart",
                        { Icon(painterResource(R.drawable.kart2), "Kart") },
                        { navController.navigate(LocationScreen(false)) }
                    ),
                    Triple(
                        "Startscreen",
                        {
                            Icon(
                                painterResource(R.drawable.solarsaver_lilla_med_tekst_outlined),
                                "StartScreen"
                            )
                        },
                        { navController.navigate(StartScreen) }
                    )
                ), 2
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Text(
                "Favoritter",
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 16.dp, top = 15.dp),
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(16.dp))

            // If no favorites are stored
            if (uiState.favorites.isEmpty()) {
                Text(
                    "Ingen favoritter ennå – legg til noen!",
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                // Show list of stored favorites
                LazyColumn {
                    items(uiState.favorites) { fav ->
                        FavoriteCard(
                            viewModel,
                            favourite = fav,
                            onRemove = { viewModel.setItemToDelete(fav)},
                            onEdit = { viewModel.setItemToEdit(fav)
                                viewModel.setEditDialog()},
                            navController,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate(LocationScreen(true)) },
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth(0.9f)
                    .height(40.dp),
            ) {
                Text("+ Legg til favoritte",

                    )
            }
        }
    }


    // Information dialog
    if (showInfoDialog) {
        Information(
            onDismiss = { viewModel.setShowInfoDialog(false) },
            infocardList =  InformationCardList.forFavorites()
        )
    }

    // Delete confirmation dialog
    itemToDelete?.let { fav ->
        AlertDialog(
            onDismissRequest = { viewModel.setItemToDelete(fav) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onDeleteFavorite(fav)
                    viewModel.setItemToDelete(null)
                    scope.launch {
                        snackBarHostState.showSnackbar("Favoritt slettet.")
                    }
                }) {
                    Text("Ja, slett")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setItemToDelete(null)
                }) {
                    Text("Avbryt")
                }
            },
            title = { Text("Bekreft sletting") },
            text = { Text("Er du sikker på at du vil slette denne favoritten?" )}
        )
    }

}
@Composable
fun FavoriteCard(
    viewModel: FavoriteScreenViewModel,
    favourite: Favorite,
    onRemove: () -> Unit,
    onEdit: () -> Unit,
    navController: NavController,
)
{
    var isExpanded by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { isExpanded = !isExpanded },
        elevation = if (isExpanded) CardDefaults.cardElevation(8.dp) else CardDefaults.cardElevation(2.dp),
    ) {
        if (uiState.showEditDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setEditDialog() },
                title = { Text("Velg nytt kallenavn") },
                text = {
                    Column(Modifier.padding(10.dp)) {
                        if (uiState.snackbarMessage != null) {
                            Text(
                                text = uiState.snackbarMessage.toString(),
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        TextField(
                            value = uiState.labelInput,
                            onValueChange = { viewModel.onInputChange(it) },
                            label = { Text("navn") }
                        )
                    }

                },
                confirmButton = {
                    Button(
                        enabled = uiState.labelInput.isNotBlank(),
                        onClick = {
                            viewModel.onChangedLabel(favourite.label, uiState.labelInput)
                        }
                    ) {
                        Text("Fullfør")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            viewModel.setEditDialog()
                            viewModel.resetInput()

                        }) {
                        Text("Avbryt")
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = favourite.label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Left

            )
            Text(
                text = favourite.address,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Left
            )

            if (isExpanded) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 15.dp)
                ){
                    Text(
                        text = "Tak-informasjon",
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .weight(1.5f)
                            .height(3.dp)
                            .padding(top = 5.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.Center

                    ){
                        Column(
                            Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ){
                            Text(text = "Areal")
                            Text(text = favourite.roofArea.toString())
                        }
                        Column(Modifier.padding(10.dp)){
                            Text(text = "Vinkel")
                            Text(text = favourite.roofDegrees.toString())
                        }
                        Column(Modifier.padding(10.dp)){
                            Text(text = "Retning")
                            Text(text = favourite.roofDirection.fetchName()
                            )
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    Text(
                        text = "Naviger til dine resultater",
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1.5f)
                            .padding(top = 5.dp)
                            .height(3.dp)
                            .fillMaxWidth(0.9f)
                    )
                    Row(Modifier.padding(top = 15.dp, bottom = 4.dp)){
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(favourite)
                                navController.navigate(ProductionScreen) },
                            modifier = Modifier.padding(3.dp)
                        ){
                            Text(text = "Produksjon")
                        }
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(favourite)
                                navController.navigate(FinanceScreen) },
                            modifier = Modifier.padding(3.dp)
                        ){
                            Text(text = "Finans")
                        }
                        Button(
                            onClick = {
                                viewModel.onChosenFavorite(favourite)
                                navController.navigate(WeatherScreen) },
                            modifier = Modifier.padding(3.dp)
                        ){
                            Text(text = "Værvariabler")
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()
        ) {

            Spacer(Modifier.height(0.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End,


                ) {
                TextButton(onClick = { onEdit() }) {
                    Text("Rediger Kallenavn",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(onClick = { onRemove() }) {
                    Text("Slett favoritt",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// Preview function showing a few demo favorites
@Preview(showBackground = true)
@Composable
fun FavoriteScreenPreview() {
}
