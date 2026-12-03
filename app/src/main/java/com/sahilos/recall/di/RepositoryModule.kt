package com.sahilos.recall.di

import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.core.common.DefaultDispatcherProvider
import com.sahilos.recall.core.common.DispatcherProvider
import com.sahilos.recall.core.common.SystemClockProvider
import com.sahilos.recall.data.repository.TaskRepositoryImpl
import com.sahilos.recall.domain.repository.TaskRepository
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
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindClockProvider(impl: SystemClockProvider): ClockProvider

    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider
}
