package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ShoppingTripEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingTripDao {
    @Query("SELECT * FROM shopping_trips ORDER BY date DESC")
    fun getAllTrips(): Flow<List<ShoppingTripEntity>>

    @Query("SELECT * FROM shopping_trips WHERE id = :tripId LIMIT 1")
    fun getTripById(tripId: Long): Flow<ShoppingTripEntity?>

    @Query("SELECT * FROM shopping_trips WHERE id = :tripId LIMIT 1")
    suspend fun getTripByIdSync(tripId: Long): ShoppingTripEntity?

    @Query("SELECT * FROM shopping_trips WHERE isCompleted = 0 ORDER BY date DESC LIMIT 1")
    fun getActiveTrip(): Flow<ShoppingTripEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: ShoppingTripEntity): Long

    @Update
    suspend fun updateTrip(trip: ShoppingTripEntity)

    @Query("UPDATE shopping_trips SET currentSpent = :currentSpent WHERE id = :tripId")
    suspend fun updateTripSpent(tripId: Long, currentSpent: Double)

    @Query("UPDATE shopping_trips SET isCompleted = 1 WHERE id = :tripId")
    suspend fun markTripCompleted(tripId: Long)

    @Query("DELETE FROM shopping_trips WHERE id = :tripId")
    suspend fun deleteTrip(tripId: Long)
}
