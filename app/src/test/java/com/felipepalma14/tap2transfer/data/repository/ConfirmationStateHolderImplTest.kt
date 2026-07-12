package com.felipepalma14.tap2transfer.data.repository

import com.felipepalma14.tap2transfer.domain.model.ConfirmationState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmationStateHolderImplTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var holder: ConfirmationStateHolderImpl

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        holder = ConfirmationStateHolderImpl()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Pending`() = runTest {
        assertEquals(ConfirmationState.Pending, holder.state.value)
    }

    @Test
    fun `waiting sets Waiting state`() = runTest {
        holder.waiting("session-123", 50.0)

        val state = holder.state.value
        assertTrue(state is ConfirmationState.Waiting)
        assertEquals("session-123", (state as ConfirmationState.Waiting).sessionId)
        assertEquals(50.0, state.amount, 0.0)
    }

    @Test
    fun `confirm sets Confirmed state`() = runTest {
        holder.waiting("session-123", 50.0)
        holder.confirm("0001", "12345-6", "John Doe")

        val state = holder.state.value
        assertTrue(state is ConfirmationState.Confirmed)
        val confirmed = state as ConfirmationState.Confirmed
        assertEquals("session-123", confirmed.sessionId)
        assertEquals(50.0, confirmed.amount, 0.0)
        assertEquals("0001", confirmed.agency)
        assertEquals("12345-6", confirmed.account)
        assertEquals("John Doe", confirmed.holderName)
    }

    @Test
    fun `cancel sets Cancelled state`() = runTest {
        holder.waiting("session-123", 50.0)
        holder.cancel()

        assertEquals(ConfirmationState.Cancelled, holder.state.value)
    }

    @Test
    fun `cleanup sets Done state`() = runTest {
        holder.waiting("session-123", 50.0)
        holder.cleanup()

        assertEquals(ConfirmationState.Done, holder.state.value)
    }

    @Test
    fun `currentState returns current state`() = runTest {
        assertEquals(ConfirmationState.Pending, holder.currentState)

        holder.waiting("session-123", 50.0)
        assertTrue(holder.currentState is ConfirmationState.Waiting)
    }
}
