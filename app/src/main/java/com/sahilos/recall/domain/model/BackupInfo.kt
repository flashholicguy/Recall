package com.sahilos.recall.domain.model
enum class BackupDestination { LOCAL, GOOGLE_DRIVE }
enum class BackupAutoInterval { DAILY, WEEKLY, MONTHLY }
data class BackupInfo(val fileName:String,val uri:String,val createdAt:Long,val taskCount:Int,val ideaCount:Int,val isEncrypted:Boolean,val sizeBytes:Long,val isValid:Boolean)
