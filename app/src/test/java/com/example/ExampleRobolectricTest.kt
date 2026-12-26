package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.DuroodCatalog
import com.example.data.TasbeehDatabase
import com.example.data.TasbeehRepository
import com.example.notifications.FeedbackPerformer
import com.example.ui.TasbeehViewModel
import com.example.ui.theme.DuroodTasbeehTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeFeedbackPerformer : FeedbackPerformer {
    var tickCalls = 0
    var completionCalls = 0
    var lastCompletedTitle: String? = null
    var lastCompletedCount: Int = 0

    override fun onCountTick(vibrationEnabled: Boolean) {
        tickCalls++
    }

    override fun onTargetCompleted(
        duroodTitle: String,
        targetCount: Int,
        vibrationEnabled: Boolean,
        notificationEnabled: Boolean
    ) {
        completionCalls++
        lastCompletedTitle = duroodTitle
        lastCompletedCount = targetCount
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: TasbeehDatabase
    private lateinit var repository: TasbeehRepository
    private lateinit var feedback: FakeFeedbackPerformer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TasbeehDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TasbeehRepository(database.tasbeehDao(), database)
        feedback = FakeFeedbackPerformer()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appNameAndCatalogIntegrityAreValid() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Durood o Tasbeeh", context.getString(R.string.app_name))

        val ids = DuroodCatalog.items.map { it.id }.toSet()
        assertEquals("Duplicate Durood IDs found", DuroodCatalog.items.size, ids.size)
        assertTrue(DuroodCatalog.items.size >= 6)
        DuroodCatalog.items.forEach { item ->
            assertTrue("Missing Arabic text for ${item.id}", item.arabicText.isNotBlank())
            assertTrue("Missing Urdu text for ${item.id}", item.urduTranslation.isNotBlank())
            assertTrue("Missing reference for ${item.id}", item.reference.isNotBlank())
            assertTrue(
                "Reference must cite Quran or authentic Hadith book for ${item.id}",
                item.reference.contains("Bukhari") ||
                    item.reference.contains("Muslim") ||
                    item.reference.contains("Nasa'i") ||
                    item.reference.contains("Quran")
            )
        }
    }

    @Test
    fun perDuroodProgressAndHistoryPersistIndependently() = runBlocking {
        repository.ensureSeeded()
        val firstId = DuroodCatalog.items[0].id
        val secondId = DuroodCatalog.items[1].id

        repository.updateTarget(firstId, 3)
        repository.updateTarget(secondId, 5)
        repository.updateInterval(firstId, 0.2f)
        repository.updateInterval(secondId, 60.0f)

        // Increment first to completion (3/3)
        val r1 = repository.incrementCount(firstId)
        assertFalse(r1.reachedTarget)
        val r2 = repository.incrementCount(firstId)
        assertFalse(r2.reachedTarget)
        val r3 = repository.incrementCount(firstId)
        assertTrue(r3.reachedTarget)

        // Increment second twice (2/5)
        repository.incrementCount(secondId)
        repository.incrementCount(secondId)

        // Reset first; verify second, daily stats, and history remain intact
        repository.resetCurrentCount(firstId)

        val progressMap = repository.allProgress.first()
        assertEquals(0, progressMap[firstId]?.currentCount)
        assertEquals(1, progressMap[firstId]?.completedSessions)
        assertEquals(3L, progressMap[firstId]?.totalLifetimeCount)
        assertEquals(0.2f, progressMap[firstId]?.intervalSeconds)

        assertEquals(2, progressMap[secondId]?.currentCount)
        assertEquals(0, progressMap[secondId]?.completedSessions)
        assertEquals(2L, progressMap[secondId]?.totalLifetimeCount)
        assertEquals(60.0f, progressMap[secondId]?.intervalSeconds)

        assertEquals(5L, repository.observeTodayCount().first())
        assertEquals(5L, repository.totalCount.first())
        assertEquals(1, repository.totalSessions.first())

        val history = repository.history.first()
        assertEquals(1, history.size)
        assertEquals(3, history.first().countCompleted)
    }

    @Test
    fun intervalIsClampedBetweenPointTwoAndSixtySeconds() = runBlocking {
        repository.ensureSeeded()
        val id = DuroodCatalog.items.first().id

        repository.updateInterval(id, 0.01f)
        var saved = repository.allProgress.first()[id]!!
        assertEquals(0.2f, saved.intervalSeconds, 0.001f)

        repository.updateInterval(id, 120f)
        saved = repository.allProgress.first()[id]!!
        assertEquals(60.0f, saved.intervalSeconds, 0.001f)

        repository.updateInterval(id, 2.34f)
        saved = repository.allProgress.first()[id]!!
        assertEquals(2.3f, saved.intervalSeconds, 0.001f)
    }

    @Test
    fun autoTimerCountsPausesResumesAndTriggersCompletion() = runBlocking {
        val viewModel = TasbeehViewModel(repository, feedback)
        repository.ensureSeeded()
        val id = DuroodCatalog.items.first().id
        repository.updateTarget(id, 2)
        repository.updateInterval(id, 0.2f)

        // Pump Robolectric main looper so viewModelScope collects Room StateFlows
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        val waitStart = System.currentTimeMillis()
        while (viewModel.uiState.value.activeProgress.targetCount != 2 &&
            System.currentTimeMillis() - waitStart < 1500L
        ) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            kotlinx.coroutines.delay(25L)
        }
        assertEquals(2, viewModel.uiState.value.activeProgress.targetCount)

        viewModel.startAuto()
        assertEquals(com.example.ui.AutoTimerStatus.RUNNING, viewModel.uiState.value.timerStatus)

        val tickDeadline = System.currentTimeMillis() + 1500L
        while ((repository.allProgress.first()[id]?.currentCount ?: 0) < 1 &&
            System.currentTimeMillis() < tickDeadline
        ) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(
                java.time.Duration.ofMillis(60)
            )
            kotlinx.coroutines.delay(40L)
        }

        viewModel.pauseAuto()
        assertEquals(com.example.ui.AutoTimerStatus.PAUSED, viewModel.uiState.value.timerStatus)
        val countAfterPause = repository.allProgress.first()[id]?.currentCount ?: 0
        assertTrue("Expected auto timer to increment at least once, got $countAfterPause", countAfterPause >= 1)

        viewModel.resumeAuto()
        assertEquals(com.example.ui.AutoTimerStatus.RUNNING, viewModel.uiState.value.timerStatus)

        val completeDeadline = System.currentTimeMillis() + 2000L
        while (viewModel.uiState.value.timerStatus != com.example.ui.AutoTimerStatus.IDLE &&
            System.currentTimeMillis() < completeDeadline
        ) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(
                java.time.Duration.ofMillis(60)
            )
            kotlinx.coroutines.delay(40L)
        }

        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        assertEquals(com.example.ui.AutoTimerStatus.IDLE, viewModel.uiState.value.timerStatus)
        assertEquals(2, repository.allProgress.first()[id]?.currentCount)
        assertEquals(1, feedback.completionCalls)
        assertEquals(2, feedback.lastCompletedCount)
    }

    @Test
    fun composeManualCountAndTabNavigationWork() {
        val viewModel = TasbeehViewModel(repository, feedback)

        composeTestRule.setContent {
            DuroodTasbeehTheme {
                DuroodTasbeehRoot(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("manual_count_button").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            viewModel.uiState.value.activeProgress.currentCount == 1
        }
        assertEquals(1L, viewModel.uiState.value.beadStepTrigger)
        assertEquals(1, feedback.tickCalls)

        composeTestRule.onNodeWithTag("tab_library").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Authentic Durood Library").assertIsDisplayed()

        composeTestRule.onNodeWithTag("tab_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Stats & History").assertIsDisplayed()
    }
}
