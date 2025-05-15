package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

private val lowScreenAppBarHeight = 75.dp
private val normalScreenAppBarHeight = 90.dp

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun appBarHeight() = if (LocalConfiguration.current.screenHeightDp < 450) lowScreenAppBarHeight
else normalScreenAppBarHeight
