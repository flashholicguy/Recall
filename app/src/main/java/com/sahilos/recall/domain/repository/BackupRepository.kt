package com.sahilos.recall.domain.repository
import com.sahilos.recall.domain.model.BackupInfo
import java.io.OutputStream
interface BackupRepository{
 suspend fun createBackup(password:String?):ByteArray
 suspend fun restoreBackup(bytes:ByteArray,password:String?):Result<BackupInfo>
 suspend fun verifyBackup(bytes:ByteArray,password:String?):Boolean
 suspend fun getLastBackup():BackupInfo?
}
