package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// SnackBar-composable used to display information to the user in all of the screens
@Composable
fun CustomSnackBar(
    snackBarHostState: SnackbarHostState, modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = snackBarHostState, modifier = modifier, snackbar = {
            Box(
                contentAlignment = Alignment.Companion.Center,
                modifier = Modifier.Companion
                    .offset(y = (-100).dp)
                    .fillMaxWidth(0.9F)
                    .height(80.dp)
                    .background(
                        color = Color.Companion.Black, shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = it.visuals.message, style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.Companion.White,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        fontWeight = FontWeight.Companion.SemiBold
                    ), textAlign = TextAlign.Companion.Center
                )
            }
        })
}