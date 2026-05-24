package com.juan.lift.data

import com.juan.lift.data.local.LiftStateStore
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiftRepositoryTest {
    @Test
    fun updateDoesNotWaitForSlowPersistenceAndFinalStateWins() = runBlocking {
        val store = BlockingStore()
        val repo = LiftRepository(store, Dispatchers.Default)

        repo.saveProfile(LiftProfile(name = "Ana"))

        assertTrue(store.firstSaveStarted.await(2, TimeUnit.SECONDS))
        repo.saveProfile(LiftProfile(name = "Luz"))

        assertEquals("Luz", repo.state.value.profile.name)

        store.releaseFirstSave.countDown()
        repo.awaitPendingSaves()

        assertEquals("Luz", store.savedState?.profile?.name)
    }

    private class BlockingStore : LiftStateStore {
        val firstSaveStarted = CountDownLatch(1)
        val releaseFirstSave = CountDownLatch(1)
        private val saveCalls = AtomicInteger(0)

        @Volatile
        var savedState: LiftAppState? = null

        override fun load(): LiftAppState = LiftAppState()

        override fun save(state: LiftAppState) {
            if (saveCalls.incrementAndGet() == 1) {
                firstSaveStarted.countDown()
                releaseFirstSave.await(2, TimeUnit.SECONDS)
            }
            savedState = state
        }
    }
}
