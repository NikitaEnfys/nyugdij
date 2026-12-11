package com.nikitaenfys.nyugdij.data

import com.nikitaenfys.nyugdij.data.project.ProjectEntity
import com.nikitaenfys.nyugdij.data.project.ProjectTaskEntity
import com.nikitaenfys.nyugdij.data.tour.TourEntity

object InitialContentSeeder {

    suspend fun seedIfNeeded(
        database: AppDatabase,
        preferences: AppPreferences,
    ) {
        if (preferences.initialContentSeeded()) return

        val now = System.currentTimeMillis()

        val projectId = database.projectDao().insertProject(
            ProjectEntity(
                title = "MZ ETZ 250 felújítása",
                description = "Az MZ ETZ 250 teljes átnézése, felújítása és újra forgalomba állítása.",
                status = "Tervezés",
                notes = "Induló projekt – minden tétel szabadon szerkeszthető, kipipálható vagy törölhető.",
                createdAt = now,
                updatedAt = now,
            ),
        )

        listOf(
            ProjectTaskEntity(
                projectId = projectId,
                title = "Állapotfelmérés",
                taskType = "Feladat",
                orderIndex = 0,
            ),
            ProjectTaskEntity(
                projectId = projectId,
                title = "Motor szétszerelése",
                taskType = "Feladat",
                orderIndex = 1,
            ),
            ProjectTaskEntity(
                projectId = projectId,
                title = "Szükséges alkatrészek listája",
                taskType = "Feladat",
                orderIndex = 2,
            ),
            ProjectTaskEntity(
                projectId = projectId,
                title = "Alkatrészek beszerzése",
                taskType = "Eszközbeszerzés",
                orderIndex = 3,
            ),
            ProjectTaskEntity(
                projectId = projectId,
                title = "Tisztítás és felújítás",
                taskType = "Feladat",
                orderIndex = 4,
            ),
            ProjectTaskEntity(
                projectId = projectId,
                title = "Összeszerelés",
                taskType = "Feladat",
                orderIndex = 5,
            ),
            ProjectTaskEntity(
                projectId = projectId,
                title = "Próbaút és finombeállítás",
                taskType = "Feladat",
                orderIndex = 6,
            ),
        ).also { tasks ->
            for (task in tasks) {
                database.projectDao().insertTask(task)
            }
        }

        database.tourDao().insertTour(
            TourEntity(
                title = "Sándorfalva – Sopron motoros túra",
                origin = "Sándorfalva",
                destination = "Sopron",
                notes = "Induló túraterv. Az útvonal, megállók, szállás, programok és társak szabadon szerkeszthetők.",
                createdAt = now,
                updatedAt = now,
                originLat = 46.36574,
                originLon = 20.10422,
                destinationLat = 47.6850,
                destinationLon = 16.5905,
            ),
        )

        preferences.markInitialContentSeeded()
    }
}
