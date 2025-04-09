package no.uio.ifi.in2000.team14.solarsaver.ui.favorite


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Favorite screen showing a list of saved favorite addresses and allowing users to add new ones
@Composable
fun FavoriteScreen(viewModel: FavoriteScreenViewModel = FavoriteScreenViewModel()) {
    val favorites by viewModel.favorites.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val labelInput by viewModel.labelInput.collectAsState()
    val addressInput by viewModel.addressInput.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Favoritter",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp, top = 10.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // If no favorites are stored
        if (favorites.isEmpty()) {
            Text(
                "Ingen favoritter ennå – legg til noen!",
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            // Show list of stored favorites
            LazyColumn {
                items(favorites) { fav ->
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
            onClick = { viewModel.setShowDialog(true) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Legg til favoritt")
        }

        // Dialog for adding a new favorite
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setShowDialog(false) },
                confirmButton = {
                    TextButton(onClick = { viewModel.onAddFavorite() }) {
                        Text("Lagre")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setShowDialog(false) }) {
                        Text("Avbryt")
                    }
                },
                title = { Text("Legg til favoritt") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = labelInput,
                            onValueChange = { viewModel.onLabelInputChange(it) },
                            label = { Text("Adresseetikett") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = addressInput,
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
        FavoriteScreen(viewModel = viewModel)
    }
}
