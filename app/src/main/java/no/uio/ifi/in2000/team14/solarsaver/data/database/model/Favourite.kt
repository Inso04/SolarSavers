package no.uio.ifi.in2000.team14.solarsaver.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import no.uio.ifi.in2000.team14.solarsaver.ui.utils.Name
import org.maplibre.android.geometry.LatLng

// The table used in the Room-database. Includes the column for the information that is being stored.
@Entity
data class Favourite(
    @PrimaryKey val nickname: String,
    @ColumnInfo(name = "address") val address: String,
    @ColumnInfo(name = "latitude") val lat: Double,
    @ColumnInfo(name = "longitude") val lon: Double,
    @ColumnInfo(name = "area") val area: String,
    @ColumnInfo(name = "degrees") val degrees: String,
    @ColumnInfo(name = "direction") val direction: String,
    )
