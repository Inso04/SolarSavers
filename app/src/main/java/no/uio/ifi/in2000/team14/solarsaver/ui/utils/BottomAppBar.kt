package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor

/**
 * Bottom app bar for the result screens.
 * @param buttonContent is a list of triples, each entry in the list is the content for one button.
 *      the first item is text that is displayed
 *      the second item is a composable that is displayed above the text (ideally an icon)
 *      the third item is the function called when the button is pressed
 * @param isActive is the index of the button from [buttonContent] to disable and show as active.
 */
@Composable
fun CustomBottomAppBar(
    buttonContent: List<Triple<String, @Composable () -> Unit, () -> Unit>>, isActive: Int
) {
    BottomAppBar(
        modifier = Modifier.height(appBarHeight()),
        contentColor = buttonColor
    ) {
        SplitButton(buttonContent, isActive, roundedEnd = false)
    }
}


@Preview
@Composable
fun PreviewCustomBottomAppBar() {
    var s by remember { mutableIntStateOf(0) }
    val a: Triple<String, @Composable () -> Unit, () -> Unit> = Triple(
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