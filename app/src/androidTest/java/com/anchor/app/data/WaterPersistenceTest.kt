package com.anchor.app.data

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anchor.app.AnchorApplication
import com.anchor.app.data.local.AnchorDatabase
import com.anchor.app.data.repository.AnchorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class WaterPersistenceTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test fun notificationTokenIsCountedOnlyOnceAndDatesStaySeparate() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AnchorDatabase::class.java).build()
        try {
            val repository = AnchorRepository(db)
            val day = LocalDate.of(2026, 12, 16)
            assertTrue(repository.addWater("notification:one", day, 250))
            assertFalse(repository.addWater("notification:one", day, 250))
            assertTrue(repository.addWater("manual:two", day, 150))
            assertTrue(repository.addWater("manual:three", day.plusDays(1), 300))
            assertFalse(repository.addWater("invalid", day, -1))
            assertEquals(400, repository.waterTotal(day))
            assertEquals(300, repository.waterTotal(day.plusDays(1)))
        } finally {
            db.close()
        }
    }

    @Test fun migrationCreatesWaterTableWithoutChangingExistingData() {
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE existing_record (id INTEGER PRIMARY KEY, value TEXT NOT NULL)")
                        db.execSQL("INSERT INTO existing_record VALUES (1, 'kept')")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                }).build(),
        )
        try {
            val db = helper.writableDatabase
            AnchorApplication.MIGRATION_4_5.migrate(db)
            db.execSQL("INSERT INTO water_entries VALUES ('test', '2026-12-16', 250, 1)")
            db.query("SELECT value FROM existing_record WHERE id = 1").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("kept", cursor.getString(0))
            }
            db.query("SELECT milliliters FROM water_entries WHERE id = 'test'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(250, cursor.getInt(0))
            }
        } finally {
            helper.close()
        }
    }
}
