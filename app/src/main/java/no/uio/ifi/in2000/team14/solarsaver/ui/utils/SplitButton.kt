package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor

/**
 * Button for use in the [CustomBottomAppBar] and for navigation to the result screens.
 * @param buttonContent is a list of triples, each entry in the list is the content for one button.
 *      the first item is text that is displayed
 *      the second item is a composable that is displayed above the text (ideally an icon)
 *      the third item is the function called when the button is pressed
 * @param isActive is the index of the button from [buttonContent] to disable and show as active.
 * @param roundedEnd indicates whether the left and right ends should be half circles
 */
@Composable
fun SplitButton(
    buttonContent: List<Triple<String, @Composable () -> Unit, () -> Unit>>,
    isActive: Int,
    roundedEnd: Boolean = true
) {
    Row {
        val spacerWidth = 5
        for (i in buttonContent.indices) {
            if (i != 0) Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(spacerWidth.dp)
                    .background(MaterialTheme.colorScheme.outline)
            )
            Button(
                onClick = buttonContent[i].third,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(
                    bottomStartPercent = if (i == 0 && roundedEnd) 50 else 0,
                    topStartPercent = if (i == 0 && roundedEnd) 50 else 0,
                    bottomEndPercent = if (i == buttonContent.size - 1 && roundedEnd) 50 else 0,
                    topEndPercent = if (i == buttonContent.size - 1 && roundedEnd) 50 else 0,
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                enabled = isActive != i,
                border = BorderStroke(width = 4.dp, color = buttonColor)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    buttonContent[i].second()
                    if (buttonContent[i].first.isNotEmpty()) Text(buttonContent[i].first)
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewSplitButton() {
    val a: Triple<String, @Composable () -> Unit, () -> Unit> =
        Triple("Plus", { Icon(imageVector = Icons.Filled.Add, contentDescription = "Add") }, { })
    val b: Triple<String, @Composable () -> Unit, () -> Unit> =
        Triple("Minus", { Icon(painterResource(R.drawable.remove_24px), "Minus") }, { })
    val c: Triple<String, @Composable () -> Unit, () -> Unit> = Triple("Sky", {
        Icon(
            painterResource(R.drawable.clouds), "Clouds", modifier = Modifier.height(25.dp)
        )
    }, { })
    Box(
        modifier = Modifier.height(80.dp)
    ) {
        SplitButton(
            listOf(a, b, c), -1
        )
    }
}
