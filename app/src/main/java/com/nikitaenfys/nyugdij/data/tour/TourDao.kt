package com.nikitaenfys.nyugdij.data.tour

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TourDao {

    @Query("SELECT COUNT(*) FROM tours")
    fun observeTourCount(): Flow<Int>

    @Query("SELECT * FROM tours ORDER BY updatedAt DESC")
    fun observeTours(): Flow<List<TourEntity>>

    @Query("SELECT * FROM tours WHERE id = :tourId LIMIT 1")
    fun observeTour(tourId: Long): Flow<TourEntity?>

    @Query("SELECT * FROM tour_places WHERE tourId = :tourId ORDER BY orderIndex, id")
    fun observePlaces(tourId: Long): Flow<List<TourPlaceEntity>>

    @Query("SELECT * FROM tour_companions WHERE tourId = :tourId ORDER BY id")
    fun observeCompanions(tourId: Long): Flow<List<TourCompanionEntity>>

    @Insert
    suspend fun insertTour(tour: TourEntity): Long

    @Update
    suspend fun updateTour(tour: TourEntity)

    @Delete
    suspend fun deleteTour(tour: TourEntity)

    @Insert
    suspend fun insertPlace(place: TourPlaceEntity): Long

    @Update
    suspend fun updatePlace(place: TourPlaceEntity)

    @Delete
    suspend fun deletePlace(place: TourPlaceEntity)

    @Insert
    suspend fun insertCompanion(companion: TourCompanionEntity): Long

    @Update
    suspend fun updateCompanion(companion: TourCompanionEntity)

    @Delete
    suspend fun deleteCompanion(companion: TourCompanionEntity)
}
