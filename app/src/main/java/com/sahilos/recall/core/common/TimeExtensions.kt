package com.sahilos.recall.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun Long.toLocalDate(zoneId: ZoneId): LocalDate =
    Instant.ofEpochMilli(this).atZone(zoneId).toLocalDate()

fun LocalDate.startOfDayEpochMs(zoneId: ZoneId): Long =
    atStartOfDay(zoneId).toInstant().toEpochMilli()

fun LocalDate.endOfDayExclusiveEpochMs(zoneId: ZoneId): Long =
    plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
