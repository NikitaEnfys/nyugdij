package com.nikitaenfys.nyugdij.data.tour

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tours")
data class TourEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val origin: String = "",
    val destination: String = "",
    val distanceKm: Double? = null,
    val fuelConsumptionL100Km: Double? = null,
    val fuelPricePerLiter: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val originLat: Double? = null,
    val originLon: Double? = null,
    val destinationLat: Double? = null,
    val destinationLon: Double? = null,
)

@Entity(
    tableName = "tour_places",
    foreignKeys = [
        ForeignKey(
            entity = TourEntity::class,
            parentColumns = ["id"],
            childColumns = ["tourId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tourId")],
)
data class TourPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val kind: String = "STOP",
    val name: String = "",
    val address: String = "",
    val notes: String = "",
    val orderIndex: Int = 0,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Entity(
    tableName = "tour_companions",
    foreignKeys = [
        ForeignKey(
            entity = TourEntity::class,
            parentColumns = ["id"],
            childColumns = ["tourId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tourId")],
)
data class TourCompanionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val name: String = "",
    val notes: String = "",
)
