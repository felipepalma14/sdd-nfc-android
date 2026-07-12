package com.felipepalma14.tap2transfer.ui.screens.sender

import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandResult
import com.felipepalma14.tap2transfer.domain.model.AccountData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StateMapperTest {

    private val mapper = StateMapper()

    @Test
    fun `mapToNfcState with SelectSent returns Connecting`() {
        val result = CommandResult.SelectSent(byteArrayOf())
        val state = mapper.mapToNfcState(result)

        assertTrue(state is NfcState.Connecting)
    }

    @Test
    fun `mapToNfcState with SessionInitialized returns Connecting`() {
        val result = CommandResult.SessionInitialized("test-session")
        val state = mapper.mapToNfcState(result)

        assertTrue(state is NfcState.Connecting)
    }

    @Test
    fun `mapToNfcState with WaitingConfirmation returns WaitingConfirmation`() {
        val result = CommandResult.WaitingConfirmation
        val state = mapper.mapToNfcState(result)

        assertTrue(state is NfcState.WaitingConfirmation)
    }

    @Test
    fun `mapToNfcState with AccountReceived returns Success with data`() {
        val accountData = AccountData("0001", "12345-6", "John Doe")
        val result = CommandResult.AccountReceived(accountData)
        val state = mapper.mapToNfcState(result)

        assertTrue(state is NfcState.Success)
        assertEquals(accountData, (state as NfcState.Success).data)
    }

    @Test
    fun `mapToNfcState with Error returns Error with message`() {
        val result = CommandResult.Error("Test error")
        val state = mapper.mapToNfcState(result)

        assertTrue(state is NfcState.Error)
        assertEquals("Test error", (state as NfcState.Error).message)
    }
}
