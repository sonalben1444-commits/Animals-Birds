package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.UserProgressEntity
import com.example.data.repository.AnimalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class XpTrackingTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: AnimalRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AnimalRepository(db, context)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testInitialProgress() = runBlocking {
        val progress = repository.userProgress.first()
        assertEquals(0, progress.xp)
        assertEquals(1, progress.level)
        assertEquals(0, progress.stars)
    }

    @Test
    fun testAwardXpAndLevelUp() = runBlocking {
        // Award 50 XP
        repository.awardXp(50)
        var progress = repository.userProgress.first()
        assertEquals(50, progress.xp)
        assertEquals(1, progress.level)
        // 1 star per 10 XP -> 5 stars
        assertEquals(5, progress.stars)

        // Award another 70 XP (Total 120 XP) -> Should level up to Level 2
        repository.awardXp(70)
        progress = repository.userProgress.first()
        assertEquals(120, progress.xp)
        assertEquals(2, progress.level)
        // 12 stars (from 120 XP) + 5 stars bonus for level up -> 17 stars
        assertEquals(17, progress.stars)
    }

    @Test
    fun testDailyChallengeBonus() = runBlocking {
        val completed = repository.completeDailyChallenge()
        assertTrue(completed)

        val progress = repository.userProgress.first()
        // Daily challenge awards 50 XP and 10 stars bonus
        assertEquals(50, progress.xp)
        assertEquals(10, progress.stars)

        // Running again on the same day should return false and not award further points
        val completedAgain = repository.completeDailyChallenge()
        assertTrue(!completedAgain)
    }
}
