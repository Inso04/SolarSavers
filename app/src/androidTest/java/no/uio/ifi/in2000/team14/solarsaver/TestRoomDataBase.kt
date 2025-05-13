package no.uio.ifi.in2000.team14.solarsaver

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team14.solarsaver.data.database.datasource.AppDatabase
import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite
import no.uio.ifi.in2000.team14.solarsaver.data.database.repository.FavouriteDao
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

// Instrumental test for the database
@RunWith(AndroidJUnit4::class)
class FavouriteDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var favouriteDao: FavouriteDao

    // First we build a mock-database
    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        favouriteDao = db.favouriteDao()
    }

    // And shut it down after the test is finished
    @After
    @Throws(IOException::class)
    fun tearDown() {
        db.close()
    }

    // Tests insert() and get()
    @Test
    fun test_Insert_And_Get_Favourite() = runTest {
        val favourite = Favourite(
            nickname = "Home",
            address = "test",
            lat = 59.221,
            lon = 10.949,
            area = "50",
            degrees = "30",
            direction = "SØR"
        )
        favouriteDao.insertAll(favourite)

        val favourites = favouriteDao.getAll()
        assertEquals(1, favourites.size)
        assertEquals(favourite, favourites[0])
    }

    // Tests findByName()
    @Test
    fun test_FindByName() = runTest {
        val favourite = Favourite(
            nickname = "hytta",
            address = "aker brygge 23",
            lat = 58.945,
            lon = 11.123,
            area = "150",
            degrees = "45",
            direction = "NORD"
        )
        favouriteDao.insertAll(favourite)

        val foundFavourite = favouriteDao.findByName("hytta")
        assertEquals(favourite, foundFavourite)
    }

    // Tests delete()
    @Test
    fun test_DeleteFavourite() = runTest {
        val favourite = Favourite(
            nickname = "hus2",
            address = "adresse3",
            lat = 58.945,
            lon = 11.123,
            area = "150",
            degrees = "45",
            direction = "NORD"
        )
        favouriteDao.insertAll(favourite)
        favouriteDao.delete(favourite)

        val favourites = favouriteDao.getAll()
        assertEquals(0, favourites.size)
    }
}