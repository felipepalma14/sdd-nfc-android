package com.felipepalma14.tap2transfer.domain.usecase

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.domain.repository.NfcRepository
import com.felipepalma14.tap2transfer.mockLog
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class StartTransferUseCaseTest {

    private lateinit var nfcRepository: NfcRepository
    private lateinit var useCase: StartTransferUseCase

    @Before
    fun setup() {
        mockLog()
        nfcRepository = mockk()
        useCase = StartTransferUseCase(nfcRepository)
    }

    @Test
    fun `invoke calls repository startTransfer`() = runTest {
        val amount = 50.0
        every { nfcRepository.startTransfer(amount) } returns flowOf()

        useCase(amount)

        verify { nfcRepository.startTransfer(amount) }
    }

    @Test
    fun `invoke returns flow from repository`() = runTest {
        val amount = 50.0
        val expectedResult = CommandResult.SessionInitialized("test-session")
        every { nfcRepository.startTransfer(amount) } returns flowOf(expectedResult)

        val result = useCase(amount).first()

        assertEquals(expectedResult, result)
    }

    @Test
    fun `invoke with different amount calls repository with that amount`() = runTest {
        val amount = 100.0
        every { nfcRepository.startTransfer(amount) } returns flowOf()

        useCase(amount)

        verify { nfcRepository.startTransfer(amount) }
    }
}
