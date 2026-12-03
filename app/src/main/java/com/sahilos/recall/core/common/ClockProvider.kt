package com.sahilos.recall.core.common

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

interface ClockProvider {
    fun nowEpochMs(): Long
    fun nowInstant(): Instant
    fun zoneId(): ZoneId
}

@Singleton
class SystemClockProvider @Inject constructor() : ClockProvider {
    override fun nowEpochMs(): Long = Instant.now().toEpochMilli()
    override fun nowInstant(): Instant = Instant.now()
    override fun zoneId(): ZoneId = Clock.systemDefaultZone().zone
}
