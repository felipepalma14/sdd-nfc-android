package com.felipepalma14.tap2transfer.ui.screens.sender

import com.felipepalma14.tap2transfer.data.local.SettingsDataStore
import com.felipepalma14.tap2transfer.data.nfc.reader.NfcReaderService
import com.felipepalma14.tap2transfer.domain.usecase.StartTransferUseCase
import com.felipepalma14.tap2transfer.mockLog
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SenderViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var startTransferUseCase: StartTransferUseCase
    private lateinit var stateMapper: StateMapper
    private lateinit var settingsDataStore: SettingsDataStore
    private lateinit var readerService: NfcReaderService
    private lateinit var viewModel: SenderViewModel

    @Before
    fun setup() {
        mockLog()
        Dispatchers.setMain(testDispatcher)
        startTransferUseCase = mockk()
        stateMapper = StateMapper()
        settingsDataStore = mockk()
        readerService = mockk(relaxed = true)
        every { settingsDataStore.amount } returns flowOf(0.0)
        viewModel = SenderViewModel(startTransferUseCase, stateMapper, settingsDataStore, readerService)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Idle`() {
        assertEquals(NfcState.Idle, viewModel.uiState.value)
    }

    @Test
    fun `startTransfer sets Connecting state`() = runTest {
        every { startTransferUseCase(any()) } returns flowOf()

        viewModel.startTransfer(50.0)

        assertEquals(NfcState.Connecting, viewModel.uiState.value)
    }

    @Test
    fun `startTransfer calls use case`() = runTest {
        every { startTransferUseCase(any()) } returns flowOf()

        viewModel.startTransfer(50.0)
        advanceUntilIdle()

        verify { startTransferUseCase(50.0) }
    }

    @Test
    fun `resetState sets Idle state`() = runTest {
        every { startTransferUseCase(any()) } returns flowOf()
        viewModel.startTransfer(50.0)

        viewModel.resetState()

        assertEquals(NfcState.Idle, viewModel.uiState.value)
    }
}
