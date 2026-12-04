package com.sahilos.recall.domain.usecase.backup
import com.sahilos.recall.domain.repository.BackupRepository
import javax.inject.Inject
class VerifyBackupUseCase @Inject constructor(private val repo:BackupRepository){
 suspend operator fun invoke(bytes:ByteArray,password:String?=null):Boolean=repo.verifyBackup(bytes,password)
}
