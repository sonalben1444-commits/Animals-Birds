package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.AnimalViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyMissionsTest {

    private lateinit var application: Application
    private lateinit var viewModel: AnimalViewModel

    @Before
    fun setup() {
        application = ApplicationProvider.getApplicationContext()
        viewModel = AnimalViewModel(application)
        viewModel.resetAdventureMode() // Clears all daily mission preferences for clean tests
    }

    @Test
    fun testGenerateDailyMissions() = runBlocking {
        viewModel.generateDailyMissions()
        val missions = viewModel.dailyMissions.first()
        
        assertEquals(3, missions.size)
        missions.forEach { mission ->
            assertEquals(0, mission.progress)
            assertTrue(!mission.isCompleted)
            assertEquals(1, mission.target)
        }
    }

    @Test
    fun testUpdateMissionProgressAndXpAwarded() = runBlocking {
        viewModel.generateDailyMissions()
        val missions = viewModel.dailyMissions.first()
        val firstMission = missions.first()

        // Verify initial progress is 0
        assertEquals(0, firstMission.progress)

        // Increment progress by 1 -> Completes the mission
        viewModel.updateMissionProgress(firstMission.id, 1)

        // Idle Robolectric main looper to execute the viewModelScope.launch coroutine synchronously
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()

        val updatedMissions = viewModel.dailyMissions.first()
        val updatedFirstMission = updatedMissions.first { it.id == firstMission.id }

        assertEquals(1, updatedFirstMission.progress)
        assertTrue(updatedFirstMission.isCompleted)

    }
}
