package no.uio.ifi.in2000.team14.solarsaver.ui.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team14.solarsaver.ui.location.LocationUIState
import org.maplibre.android.geometry.LatLng
import org.ramani.compose.CameraPosition
import org.ramani.compose.MapLibre
import org.ramani.compose.MapProperties
import org.ramani.compose.Symbol
import org.ramani.compose.UiSettings

// Composable to show the chosen location in a minimap in the data-screen and production-screen
@Composable
fun MiniMapComposable(
    lat: Double,
    lon: Double,
    zoom: Double,
    zoomIn: () -> Unit,
    zoomOut: () -> Unit,
) {

    val coordinate = LatLng(lat, lon)
    MapLibre(
        modifier = Modifier.fillMaxSize(),
        cameraPosition = CameraPosition(target = coordinate, zoom = zoom),
        styleBuilder = mapStyle,
        properties = MapProperties(
            maxPitch = 0.0, minZoom = LocationUIState().cameraPosition.zoom
        ),
        uiSettings = UiSettings(
            isLogoEnabled = false,
            isAttributionEnabled = false,
            rotateGesturesEnabled = false,
            scrollGesturesEnabled = false,
            zoomGesturesEnabled = false,
        )
    ) {
        Symbol(
            center = coordinate
        )
    }
    Column(
        modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
        ) {
            Column(
                modifier = Modifier.padding(3.dp),
            ) {
                ZoomButton(onClickIn = zoomIn, onClickOut = zoomOut)
            }
        }
    }
}
