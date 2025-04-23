package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.room.Room
import no.uio.ifi.in2000.team14.solarsaver.R
import no.uio.ifi.in2000.team14.solarsaver.data.database.datasource.AppDatabase
import no.uio.ifi.in2000.team14.solarsaver.ui.datascreen.DataViewModel
import no.uio.ifi.in2000.team14.solarsaver.ui.production.ProductionScreenViewModel

//TODO: I cannot work out how to make a super-variable that can be several different types.  Either create a super-viewModel that does
//TODO: what my when-statement currently does and send *that* to the ZoomButton function, or find another solution with AI.

@Composable
fun ZoomButton(
    viewModelInput: viewModelDetermination,
    context: Context?
){

    var viewModel: ViewModel
    when (viewModelInput) {
        viewModelDetermination.LOCATION -> run { viewModel = ProductionScreenViewModel() }
        viewModelDetermination.DATA -> run {
            viewModel = DataViewModel(
                db = Room.databaseBuilder(
                    context!!,
                    AppDatabase::class.java, "FavouriteDatabase"
                ).build()
            )
        }
        viewModelDetermination.PRODUCTION -> run { viewModel = ProductionScreenViewModel() }
    }

    Column(
        modifier = Modifier.padding(3.dp),
    ) {
        MapIconButton(
            onClick = { /*viewModel.zoomIn()*/ }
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
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.outline)
        )
        MapIconButton(
            onClick = { /*viewModel.zoomOut()*/ }
        ) {
            Icon(
                painter = painterResource(R.drawable.remove_24px),
                contentDescription = "zoom ut",
                tint = Color.White
            )
        }
    }
}