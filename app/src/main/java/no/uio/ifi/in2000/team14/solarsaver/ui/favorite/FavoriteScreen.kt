package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team14.solarsaver.FavoriteScreen
import no.uio.ifi.in2000.team14.solarsaver.FinanceScreen
import no.uio.ifi.in2000.team14.solarsaver.LocationScreen
import no.uio.ifi.in2000.team14.solarsaver.ProductionScreen
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.WeatherScreen
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.topBarColor
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.CustomBottomAppBar

// Favorite screen showing a list of saved favorite addresses and allowing users to add new ones
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    navController: NavController,
    viewModel: FavoriteScreenViewModel = FavoriteScreenViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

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
                actions = {
                    IconButton(onClick = {viewModel.setShowDialog()}){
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
                        "Kart",
                        { Icon(painterResource(R.drawable.kart2), "Kart") },
                        { navController.navigate(LocationScreen) }
                    ),
                    Triple(
                        "Favoritter",
                        { Icon(painterResource(R.drawable.favoritter), "Favoritter") },
                        { navController.navigate(FavoriteScreen) }
                    )
                ), 1
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                "Favoritter",
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 16.dp, top = 10.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // If no favorites are stored
            if (uiState.favorites.isEmpty()) {
                Text(
                    "Ingen favoritter ennå – legg til noen!",
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                // Show list of stored favorites
                LazyColumn {
                    items(uiState.favorites) { fav ->
                        FavoriteCard(
                            fav = fav,
                            onEdit = {
                                // Optional: Add editing functionality later
                            },
                            onDelete = {
                                viewModel.onDeleteFavorite(fav)
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Button to open dialog
            Button(
                onClick = { viewModel.setShowDialog() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Legg til favoritt")
            }

            // Dialog for adding a new favorite
            if (uiState.showDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.setShowDialog() },
                    confirmButton = {
                        TextButton(onClick = { viewModel.onAddFavorite() }) {
                            Text("Lagre")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.setShowDialog() }) {
                            Text("Avbryt")
                        }
                    },
                    title = { Text("Legg til favoritt") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = uiState.labelInput,
                                onValueChange = { viewModel.onLabelInputChange(it) },
                                label = { Text("Adresseetikett") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = uiState.addressInput,
                                onValueChange = { viewModel.onAddressInputChange(it) },
                                label = { Text("Adresse") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                )
            }
        }
    }
}

// Card UI for displaying a single favorite entry
@Composable
fun FavoriteCard(fav: Favorite, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = fav.label, fontSize = 18.sp)
            Text(
                text = fav.address,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Redigere")
                }
                TextButton(onClick = onDelete) {
                    Text("Slett")
                }
            }
        }
    }
}

// Preview function showing a few demo favorites
@Preview(showBackground = true)
@Composable
fun FavoriteScreenPreview() {
    val viewModel = FavoriteScreenViewModel().apply {
        // Add demo favorites for preview
        onLabelInputChange("Huset")
        onAddressInputChange("Gamle Storgate 1")
        onAddFavorite()

        onLabelInputChange("Huset_2")
        onAddressInputChange("Fløytarvegen 3C")
        onAddFavorite()

        onLabelInputChange("Hytta")
        onAddressInputChange("Snipemyrveien 50")
        onAddFavorite()
    }

    MaterialTheme {
        FavoriteScreen(rememberNavController(), viewModel = viewModel)
    }
}
