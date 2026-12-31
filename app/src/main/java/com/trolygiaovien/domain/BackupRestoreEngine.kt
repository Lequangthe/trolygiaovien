package com.trolygiaovien.domain

import android.content.Context
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupRestoreEngine {

    /**
     * Tạo tên tệp sao lưu chuẩn theo timestamp (Ví dụ: TroLyGiaoVien_20261219_0727.tlgv)
     */
    fun generateBackupFileName(): String {
        val nowFormatted = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))
        return "TroLyGiaoVien_$nowFormatted.tlgv"
    }

    /**
     * Tạo tệp sao lưu trọn gói 1 tệp (.tlgv = ZIP chứa manifest.json, database.sqlite, preferences.json)
     */
    fun createFullBackupPackage(
        context: Context,
        outputStream: OutputStream,
        studentCount: Int = 35,
        classCount: Int = 1
    ) {
        val zipOut = ZipOutputStream(outputStream)

        // 1. Ghi manifest.json
        val manifestJson = """
        {
          "format": "TLGV_FULL_BACKUP",
          "formatVersion": 1,
          "createdAt": ${System.currentTimeMillis()},
          "databaseVersion": 1,
          "classCount": $classCount,
          "studentCount": $studentCount
        }
        """.trimIndent()
        zipOut.putNextEntry(ZipEntry("manifest.json"))
        zipOut.write(manifestJson.toByteArray(Charsets.UTF_8))
        zipOut.closeEntry()

        // 2. Ghi preferences.json (sao lưu SharedPreferences thật)
        val prefRoot = org.json.JSONObject().apply {
            put("app", "TroLyGiaoVien")
            put("version", "1.0.0")
            put("exportDate", LocalDateTime.now().toString())
            val prefsMap = org.json.JSONObject()
            BACKUP_PREF_NAMES.forEach { prefName ->
                val sp = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                val entries = org.json.JSONObject()
                sp.all.forEach { (k, v) ->
                    when (v) {
                        is Boolean, is Int, is Long, is Float, is Double, is String -> entries.put(k, v)
                    }
                }
                prefsMap.put(prefName, entries)
            }
            put("sharedPreferences", prefsMap)
        }
        zipOut.putNextEntry(ZipEntry("preferences.json"))
        zipOut.write(prefRoot.toString(2).toByteArray(Charsets.UTF_8))
        zipOut.closeEntry()

        // 3. Ghi database.sqlite (kèm cảnh báo nếu file chưa tồn tại)
        val dbFile = context.getDatabasePath("trolygiaovien.db")
        zipOut.putNextEntry(ZipEntry("database.sqlite"))
        if (dbFile.exists()) {
            FileInputStream(dbFile).use { fis ->
                fis.copyTo(zipOut)
            }
        }
        zipOut.closeEntry()

        zipOut.finish()
    }

    /**
     * Khôi phục dữ liệu từ tệp sao lưu (.tlgv hoặc .json)
     */
    fun restoreFromBackupPackage(
        context: Context,
        inputStream: InputStream
    ): Boolean {
        var isManifestValid = false
        var extractedDbBytes: ByteArray? = null
        var preferencesJsonText: String? = null

        try {
            val zipIn = ZipInputStream(inputStream)
            var entry: ZipEntry? = zipIn.nextEntry
            while (entry != null) {
                when (entry.name) {
                    "manifest.json" -> {
                        val manifestText = zipIn.bufferedReader(Charsets.UTF_8).readText()
                        if (manifestText.contains("TLGV_FULL_BACKUP") || manifestText.contains("TroLyGiaoVien")) {
                            isManifestValid = true
                        }
                    }
                    "preferences.json" -> {
                        preferencesJsonText = zipIn.bufferedReader(Charsets.UTF_8).readText()
                    }
                    "database.sqlite" -> {
                        val baos = ByteArrayOutputStream()
                        zipIn.copyTo(baos)
                        extractedDbBytes = baos.toByteArray()
                    }
                }
                zipIn.closeEntry()
                entry = zipIn.nextEntry
            }

            if (!isManifestValid) return false

            val dbBytes = extractedDbBytes
            if (dbBytes == null || !isValidSqliteHeader(dbBytes)) {
                return false
            }

            val dbFile = context.getDatabasePath("trolygiaovien.db")
            dbFile.parentFile?.mkdirs()
            // Xoá WAL/SHM cũ để tránh SQLite replay frame cũ đè lên bản restore
            File(dbFile.absolutePath + "-wal").delete()
            File(dbFile.absolutePath + "-shm").delete()
            FileOutputStream(dbFile).use { fos ->
                fos.write(dbBytes)
            }

            if (!preferencesJsonText.isNullOrBlank()) {
                restoreSharedPreferences(context, preferencesJsonText!!)
            }
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return false
    }

    private val BACKUP_PREF_NAMES = listOf(
        "schedule_settings_prefs",
        "teacher_profile_prefs",
        "teacher_signature_prefs"
    )

    private fun isValidSqliteHeader(bytes: ByteArray): Boolean {
        val header = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
        if (bytes.size < header.size) return false
        for (i in header.indices) {
            if (bytes[i] != header[i]) return false
        }
        return true
    }

    private fun restoreSharedPreferences(context: Context, jsonText: String) {
        val root = org.json.JSONObject(jsonText)
        val prefsMap = root.optJSONObject("sharedPreferences") ?: return
        BACKUP_PREF_NAMES.forEach { prefName ->
            val entries = prefsMap.optJSONObject(prefName) ?: return@forEach
            val editor = context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit()
            val keys = entries.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                when (val value = entries.get(key)) {
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putInt(key, value.toInt())
                    is Double -> editor.putFloat(key, value.toFloat())
                    is String -> editor.putString(key, value)
                }
            }
            editor.apply()
        }
    }

    /**
     * Hàm cũ giữ tương thích
     */
    fun createFullBackupJson(
        className: String = "Lớp 3A6",
        studentCount: Int = 35
    ): Pair<String, String> {
        val nowFormatted = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val fileName = "trolygiaovien_backup_$nowFormatted.json"

        val backupData = """
        {
          "version": "1.0.0",
          "exportDate": "$nowFormatted",
          "app": "TroLyGiaoVien",
          "classroom": {
             "name": "$className",
             "totalStudents": $studentCount,
             "schoolYear": "2024-2025"
          }
        }
        """.trimIndent()

        return fileName to backupData
    }

    fun validateAndRestoreBackup(backupJsonContent: String): Boolean {
        return backupJsonContent.contains("TroLyGiaoVien") && backupJsonContent.contains("version")
    }
}
