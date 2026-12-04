package com.sahilos.recall.domain.usecase.backup
import com.sahilos.recall.domain.repository.BackupRepository
import javax.inject.Inject
class CreateBackupUseCase @Inject constructor(private val repo:BackupRepository){
 suspend operator fun invoke(password:String?=null):ByteArray=repo.createBackup(password)
}
