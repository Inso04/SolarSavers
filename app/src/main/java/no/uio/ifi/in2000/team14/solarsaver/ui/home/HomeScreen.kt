package no.uio.ifi.in2000.team14.solarsaver.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun HomeScreen(
    navController: NavController,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ){
        Text(text = "Skriv inn din adresse:")
        OutlinedTextField(
            modifier = Modifier
                .padding(5.dp),
            readOnly = false,
            value = "",
            onValueChange = {}
        )
        Text(text = "Skriv inn takarealet på taket du øsnker å legge solceller på:")
        OutlinedTextField(
            modifier = Modifier
                .padding(5.dp),
            readOnly = false,
            value = "",
            onValueChange = {},
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Number
            )
        )
        Text(text = "Skriv inn vinkelen på taket ditt:")
        OutlinedTextField(
            modifier = Modifier
                .padding(5.dp),
            readOnly = false,
            value = "",
            onValueChange = {},
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Number
            )
        )
    }
}