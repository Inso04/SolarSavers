package no.uio.ifi.in2000.team14.solarsaver.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Direction
import org.maplibre.android.geometry.LatLng


@Entity
data class Favourite(
    @PrimaryKey val nickname: String,
    @ColumnInfo(name = "coordinates") val coordinates: LatLng?,
    @ColumnInfo(name = "area") val area: Double?,
    @ColumnInfo(name = "degrees") val degrees: Double?,
    @ColumnInfo(name = "direction") val direction: Direction?,
    )
