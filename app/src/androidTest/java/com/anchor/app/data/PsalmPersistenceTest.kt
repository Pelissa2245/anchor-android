package com.anchor.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anchor.app.data.local.AnchorDatabase
import com.anchor.app.data.repository.AnchorRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PsalmPersistenceTest {
    @Test fun readingNotesAndFavoriteAreSavedTogetherWithoutDuplicateVictories() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AnchorDatabase::class.java,
        ).build()
        try {
            val repository = AnchorRepository(db)
            repository.savePsalmDetails(1, "Reflection", "Passage", true, true)
            val reading = db.psalmDao().get(1)!!
            assertNotNull(reading.completedAt)
            assertEquals("Reflection", reading.reflection)
            assertEquals("Passage", reading.favoritePassage)
            assertTrue(reading.favorite)
            repository.savePsalmDetails(1, "Edited", "Passage", false, false)
            assertNotNull(db.psalmDao().get(1)!!.completedAt)
            repository.setPsalmCompleted(1, false)
            repository.savePsalmDetails(1, "Edited", "Passage", false, true)
            assertEquals(1, repository.victories.first().count { it.sourceKey == "psalm-reading:1" })
        } finally {
            db.close()
        }
    }
}
