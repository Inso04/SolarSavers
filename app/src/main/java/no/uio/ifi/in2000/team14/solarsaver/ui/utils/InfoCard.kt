package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun Information(onDismiss: () -> Unit) {
    val informationCardList = InformationCardList()
    var index: Int by remember { mutableIntStateOf(value = 0) }
    val indexMax: Int = informationCardList.informationList.size
    val showDialog by remember { mutableStateOf(true) }

    if (showDialog) {
        Dialog(onDismissRequest = onDismiss) {
            Card {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row {
                        Box(
                            modifier = Modifier
                                .align(alignment = Alignment.CenterVertically)
                        ) {
                            IconButton(
                                modifier = Modifier,
                                onClick = { index -= 1 },
                                enabled = index != 0  // Will be disabled if index is at the first page
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = ""
                                )
                            }
                        }
                        InformationCard(
                            title = informationCardList.informationList[index][0].toString(),
                            image = informationCardList.informationList[index][1] as Int?,
                            information = informationCardList.informationList[index][2].toString()
                        )
                        Box(
                            modifier = Modifier
                                .align(alignment = Alignment.CenterVertically)
                        ) {
                            IconButton(
                                modifier = Modifier,
                                onClick = { index += 1 },
                                enabled = index != (indexMax - 1)  // Will be disabled if index is at the last page
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = ""
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.size(15.dp))
                    HorizontalDivider(thickness = 2.dp)
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(text = "${index + 1}/$indexMax")
                    Spacer(modifier = Modifier.size(5.dp))
                    TextButton(onClick = onDismiss) {  // Closes the dialog/card
                        Text("Lukk")
                    }
                }
            }
        }
    }
}