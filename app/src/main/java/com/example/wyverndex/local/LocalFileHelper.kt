package com.example.wyverndex.local

import android.content.Context
import android.net.Uri
import com.example.wyverndex.model.HuntLogDto
import java.io.File
import java.io.FileOutputStream

object LocalFileHelper {

    fun saveHuntProofImage(context: Context, uri: Uri): String? {
        return try {
            val proofsDir = File(context.filesDir, "hunt_proofs")
            if (!proofsDir.exists()) {
                proofsDir.mkdirs()
            }
            val destinationFile = File(proofsDir, "proof_${System.currentTimeMillis()}.jpg")

            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destinationFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            destinationFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun exportHuntLogsToTxt(context: Context, logs: List<HuntLogDto>): File {
        val reportFile = File(context.filesDir, "wyverndex_hunt_report.txt")
        val content = buildString {
            appendLine("========================================")
            appendLine("      WYVERNDEX HUNT REPORT RECAP       ")
            appendLine("========================================")
            appendLine("Total Hunts Logged: ${logs.size}")
            appendLine("Generated at: ${System.currentTimeMillis()}")
            appendLine("----------------------------------------")
            appendLine()
            for ((index, log) in logs.withIndex()) {
                appendLine("Hunt #${index + 1}")
                appendLine("  - ID: ${log.id}")
                appendLine("  - Monster: ${log.monster_name ?: "Unknown"} (ID: ${log.monster_id})")
                appendLine("  - Hunter: ${log.username ?: "Unknown"} (User ID: ${log.user_id})")
                appendLine("  - Weapon Used: ${log.weapon_used}")
                appendLine("  - Clear Time: ${log.clear_time}")
                appendLine("  - Status: ${log.hunt_status}")
                appendLine("  - Strategy Notes: ${log.strategy_notes ?: "-"}")
                appendLine("  - Hunted At: ${log.hunted_at ?: "-"}")
                appendLine("----------------------------------------")
            }
        }
        reportFile.writeText(content)
        return reportFile
    }

    fun readHuntReportTxt(context: Context): String? {
        val reportFile = File(context.filesDir, "wyverndex_hunt_report.txt")
        return if (reportFile.exists()) {
            reportFile.readText()
        } else {
            null
        }
    }
}
