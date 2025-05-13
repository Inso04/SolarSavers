package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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

// The outer informative card which are presented when the info-icon is clicked on every screen
// Consists of one or more informationcards in a list.
@Composable
fun Information(onDismiss: () -> Unit, infocardList: InformationCardList = InformationCardList()) {
    var index: Int by remember { mutableIntStateOf(value = 0) }
    val indexMax: Int = infocardList.informationList.size
    val showDialog by remember { mutableStateOf(true) }

    if (showDialog) {
        Dialog(onDismissRequest = onDismiss) {
            Card {
                LazyColumn(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(15.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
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
                            InformationCard(
                                title = infocardList.informationList[index][0].toString(),
                                image = infocardList.informationList[index][1] as Int?,
                                information = infocardList.informationList[index][2].toString(),
                                modifier = Modifier.weight(1f)
                            )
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

                    item {
                        Spacer(modifier = Modifier.size(15.dp))
                    }
                    item {
                        HorizontalDivider(thickness = 2.dp)
                    }
                    item {
                        Spacer(modifier = Modifier.size(5.dp))
                    }
                    item {
                        Text(text = "${index + 1}/$indexMax")
                    }
                    item {
                        Spacer(modifier = Modifier.size(5.dp))
                    }
                    item {
                        TextButton(onClick = onDismiss) {  // Closes the dialog/card
                            Text("Lukk")
                        }
                    }
                }
            }
        }
    }
}