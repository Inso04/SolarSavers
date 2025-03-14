package no.uio.ifi.in2000.team14.solarsaver.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@Composable
fun HomeScreen(
    navController: NavController,
) {
    var address: String by remember { mutableStateOf(value = "") }
    var textLength: String by remember { mutableStateOf(value = "") }
    var textWidth: String by remember { mutableStateOf(value = "") }
    var textDegrees: String by remember { mutableStateOf(value = "") }
    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ){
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
        Text(text = "Skriv inn takarealet på taket du ønsker å legge solceller på:")
        OutlinedTextField(
            value = textLength,
            onValueChange = { if (it.isDigitsOnly()) textLength = it },
            label = { Text(text = "Lengde") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        OutlinedTextField(
            value = textWidth,
            onValueChange = { if (it.isDigitsOnly()) textWidth = it },
            label = { Text(text = "Bredde") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        Text(text = "Skriv inn vinkelen på taket ditt:")
        OutlinedTextField(
            value = textDegrees,
            onValueChange = { if (it.isDigitsOnly()) textDegrees = it },
            label = { Text(text = "Grader") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(navController = rememberNavController())
}