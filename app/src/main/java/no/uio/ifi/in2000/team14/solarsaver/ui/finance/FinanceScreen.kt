package no.uio.ifi.in2000.team14.solarsaver.ui.finance

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@Composable
fun FinanceScreen(
    navController: NavController,
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier) {

    viewModel.findMontlyAverage()

    val uiState by viewModel.financeUIState.collectAsState()

    Text(uiState.montlyAverage.toString())

}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FinanceScreenPreview() {
    FinanceScreen(navController = rememberNavController(), viewModel = FinanceViewModel())
}
