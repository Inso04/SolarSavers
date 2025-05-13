package no.uio.ifi.in2000.team14.solarsaver.data.database.repository

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team14.solarsaver.data.database.model.Favourite

// The interface which the FavouriteDao utilizes to query the database for information/changes
@Dao
interface FavouriteDao {
    @Query("SELECT * FROM favourite")
    fun getAll(): List<Favourite>

    @Query("SELECT * FROM favourite WHERE nickname LIKE :nickname LIMIT 1")
    fun findByName(nickname: String): Favourite?

    @Insert
    fun insertAll(vararg favourites: Favourite)

    @Delete
    fun delete(favourite: Favourite)

    @Query("UPDATE favourite SET nickname = :newNickName WHERE nickname = :oldNickName")
    fun updateNickname(oldNickName: String, newNickName: String)
}