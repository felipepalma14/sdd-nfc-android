package com.felipepalma14.tap2transfer.data.nfc.protocol

import com.felipepalma14.tap2transfer.mockLog
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CommandPipelineTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var transport: NfcTransport
    private lateinit var pipeline: CommandPipeline

    @Before
    fun setup() {
        mockLog()
        Dispatchers.setMain(testDispatcher)
        transport = mockk(relaxed = true)
        pipeline = CommandPipeline(transport)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sendCommand calls transport connect when not connected`() = runTest {
        coEvery { transport.send(any()) } returns byteArrayOf(0x90.toByte(), 0x00)

        val command = mockk<NfcCommand>(relaxed = true)
        coEvery { command.toApdu() } returns byteArrayOf(0x00)
        coEvery { command.parseResponse(any()) } returns CommandResult.SelectSent(byteArrayOf())

        pipeline.sendCommand(command)

        coVerify { transport.connect() }
    }

    @Test
    fun `disconnect calls transport close`() {
        pipeline.disconnect()

        coVerify { transport.close() }
    }
}
