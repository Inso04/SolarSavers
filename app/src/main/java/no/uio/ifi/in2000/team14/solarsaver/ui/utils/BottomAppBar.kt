package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.R

@Composable
fun CustomBottomAppBar(
    buttonContent: List<Triple<String, @Composable () -> Unit, () -> Unit>>, isActive: Int
) {
    BottomAppBar {
        Row {
            val spacerWidth = 5
            val modifier =
                Modifier
                    .width((LocalConfiguration.current.screenWidthDp - (buttonContent.size - 1) * spacerWidth).dp / buttonContent.size)
                    .fillMaxHeight()
            for (i in buttonContent.indices) {
                if (i != 0) Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(spacerWidth.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
                Button(
                    onClick = buttonContent[i].third,
                    modifier = modifier,
                    shape = RoundedCornerShape(
                        bottomStartPercent = if (i == 0) 50 else 0,
                        topStartPercent = if (i == 0) 50 else 0,
                        bottomEndPercent = if (i == buttonContent.size - 1) 50 else 0,
                        topEndPercent = if (i == buttonContent.size - 1) 50 else 0,
                    ),
                    colors = ButtonDefaults.buttonColors(
                        disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    enabled = isActive != i
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        buttonContent[i].second()
                        Text(buttonContent[i].first)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewCustomBottomAppBar() {
    var s by remember { mutableIntStateOf(0) }
    val a: Triple<String, @Composable () -> Unit, () -> Unit> =
        Triple(
            "Plus",
            { Icon(imageVector = Icons.Filled.Add, contentDescription = "Add") },
            { s = 0 })
    val b: Triple<String, @Composable () -> Unit, () -> Unit> =
        Triple("Minus", { Icon(painterResource(R.drawable.remove_24px), "Minus") }, { s = 1 })
    val c: Triple<String, @Composable () -> Unit, () -> Unit> = Triple("Sky", {
        Icon(
            painterResource(R.drawable.clouds), "Clouds", modifier = Modifier.height(25.dp)
        )
    }, { s = 2 })
    CustomBottomAppBar(
        listOf(a, b, c), s
    )
}