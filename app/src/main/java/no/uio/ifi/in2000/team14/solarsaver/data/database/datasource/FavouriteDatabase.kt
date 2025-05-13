package no.uio.ifi.in2000.team14.solarsaver.data.database.datasource

import androidx.room.Database
import androidx.room.RoomDatabase
import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite
import no.uio.ifi.in2000.team14.solarsaver.data.database.repository.FavouriteDao

// Room database class
@Database(entities = [Favourite::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favouriteDao(): FavouriteDao
}
