package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor

@Composable
fun MapIconButton(
    onClick: ()-> Unit,
    content: @Composable () -> Unit
    ){
    IconButton(
        modifier = Modifier.alpha(0.8f),
        colors = IconButtonColors(
            containerColor = buttonColor,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray,
            disabledContentColor = Color.Black
        ),
        onClick = onClick,
        content = content
    )
}