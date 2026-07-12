package com.felipepalma14.tap2transfer.ui.screens.settings

import com.felipepalma14.tap2transfer.data.local.SettingsDataStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var settingsDataStore: SettingsDataStore
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        settingsDataStore = mockk(relaxed = true)
        every { settingsDataStore.isSenderMode } returns flowOf(true)
        every { settingsDataStore.amount } returns flowOf(0.0)
        every { settingsDataStore.agency } returns flowOf("")
        every { settingsDataStore.account } returns flowOf("")
        every { settingsDataStore.holderName } returns flowOf("")
        viewModel = SettingsViewModel(settingsDataStore)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads from SharedPreferences`() = runTest {
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSenderMode)
        assertEquals(0.0, viewModel.uiState.value.amount, 0.0)
        assertEquals("", viewModel.uiState.value.agency)
        assertEquals("", viewModel.uiState.value.account)
        assertEquals("", viewModel.uiState.value.holderName)
    }

    @Test
    fun `setSenderMode updates state and persists`() = runTest {
        advanceUntilIdle()

        viewModel.setSenderMode(false)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSenderMode)
        verify { settingsDataStore.setSenderMode(false) }
    }

    @Test
    fun `setAmount updates state and persists`() = runTest {
        advanceUntilIdle()

        viewModel.setAmount(100.0)
        advanceUntilIdle()

        assertEquals(100.0, viewModel.uiState.value.amount, 0.0)
        verify { settingsDataStore.setAmount(100.0) }
    }

    @Test
    fun `setAgency updates state and persists`() = runTest {
        advanceUntilIdle()

        viewModel.setAgency("0001")
        advanceUntilIdle()

        assertEquals("0001", viewModel.uiState.value.agency)
        verify { settingsDataStore.setAgency("0001") }
    }
}
