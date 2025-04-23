package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.ui.theme.buttonColor


@Composable
fun ZoomButton(
        onClickIn: Unit,
        onClickOut: Unit
){
    Column(
        modifier = Modifier
            .padding(3.dp)
            .alpha(0.9f)
            .background(buttonColor, shape = RoundedCornerShape(25.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MapIconButton(
            onClick = { onClickIn }
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = "zoom inn",
                tint = Color.White
            )
        }
        Box(  //spacer-type?
            modifier = Modifier
                .height(3.dp)
                .width(40.dp)
                .background(MaterialTheme.colorScheme.outline)
        )
        MapIconButton(
            onClick = { onClickOut }
        ) {
            Icon(
                painter = painterResource(R.drawable.remove_24px),
                contentDescription = "zoom ut",
                tint = Color.White
            )
        }
    }
}