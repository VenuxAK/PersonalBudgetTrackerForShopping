package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.entity.TripItemEntity
import com.example.data.model.TripItemWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface TripItemDao {
    @Transaction
    @Query("SELECT * FROM trip_items WHERE tripId = :tripId ORDER BY timestamp DESC")
    fun getTripItemsWithDetails(tripId: Long): Flow<List<TripItemWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripItem(tripItem: TripItemEntity): Long

    @Query("DELETE FROM trip_items WHERE id = :id")
    suspend fun deleteTripItemById(id: Long)

    @Transaction
    @Query("SELECT SUM(actualPricePaid * quantity) FROM trip_items WHERE tripId = :tripId")
    suspend fun calculateTripTotal(tripId: Long): Double?
}
