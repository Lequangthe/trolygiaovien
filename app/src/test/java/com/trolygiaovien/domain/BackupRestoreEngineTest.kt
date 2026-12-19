package com.trolygiaovien.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRestoreEngineTest {

    @Test
    fun createFullBackupJson_containsAppNameAndVersion() {
        val (fileName, content) = BackupRestoreEngine.createFullBackupJson("Lớp 3A6", 35)
        assertTrue(fileName.startsWith("trolygiaovien_backup_"))
        assertTrue(content.contains("TroLyGiaoVien"))
        assertTrue(content.contains("1.0.0"))
    }

    @Test
    fun validateAndRestoreBackup_validContent_returnsTrue() {
        val (_, content) = BackupRestoreEngine.createFullBackupJson()
        val isValid = BackupRestoreEngine.validateAndRestoreBackup(content)
        assertTrue(isValid)
    }
}
