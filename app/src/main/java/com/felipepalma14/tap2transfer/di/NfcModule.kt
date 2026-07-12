package com.felipepalma14.tap2transfer.di

import com.felipepalma14.tap2transfer.data.nfc.protocol.NfcTransport
import com.felipepalma14.tap2transfer.data.nfc.reader.NfcReaderTransport
import com.felipepalma14.tap2transfer.data.nfc.protocol.CommandPipeline
import com.felipepalma14.tap2transfer.data.repository.NfcRepositoryImpl
import com.felipepalma14.tap2transfer.domain.repository.NfcRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NfcModule {
    
    @Binds
    @Singleton
    abstract fun bindNfcTransport(impl: NfcReaderTransport): NfcTransport
    
    @Binds
    @Singleton
    abstract fun bindNfcRepository(impl: NfcRepositoryImpl): NfcRepository
    
    companion object {
        @Provides
        @Singleton
        fun provideCommandPipeline(transport: NfcTransport): CommandPipeline {
            return CommandPipeline(transport)
        }
    }
}
