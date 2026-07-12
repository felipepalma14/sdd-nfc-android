package com.felipepalma14.tap2transfer.di

import com.felipepalma14.tap2transfer.data.repository.ConfirmationStateHolderImpl
import com.felipepalma14.tap2transfer.domain.repository.ConfirmationStateHolder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindConfirmationStateHolder(impl: ConfirmationStateHolderImpl): ConfirmationStateHolder
}
