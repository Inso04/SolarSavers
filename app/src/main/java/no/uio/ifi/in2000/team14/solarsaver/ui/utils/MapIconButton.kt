package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor

// Button used in the MapLibre-composables.
@Composable
fun MapIconButton(
    onClick: () -> Unit, content: @Composable () -> Unit,
) {
    IconButton(
        colors = IconButtonColors(
            containerColor = buttonColor,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray,
            disabledContentColor = Color.Black
        ), onClick = onClick, content = content
    )
}