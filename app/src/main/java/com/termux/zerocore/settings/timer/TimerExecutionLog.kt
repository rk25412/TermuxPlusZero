package com.termux.zerocore.settings.timer

import com.termux.zerocore.url.FileUrl
import java.io.File
import java.io.RandomAccessFile

object TimerExecutionLog {
    private val logDir: String
        get() = FileUrl.timerShellLogDir
    private const val SHELL_LOG_NAME = "shell_timer.log"
    private const val TERMUX_LOG_NAME = "termux_timer.log"

    fun logFile(isZeroTermux: Boolean): File {
        ensureLogDir()
        val name = if (isZeroTermux) TERMUX_LOG_NAME else SHELL_LOG_NAME
        return File(logDir, name)
    }

    fun logFilePath(isZeroTermux: Boolean): String = logFile(isZeroTermux).absolutePath

    fun ensureLogDir() {
        File(logDir).mkdirs()
    }

    fun formatRunHeader(count: Int): String {
        return "Run $count"
    }

    fun readLastLines(isZeroTermux: Boolean, maxLines: Int = 100): String {
        val file = logFile(isZeroTermux)
        if (!file.exists() || file.length() == 0L) {
            return ""
        }
        return try {
            val lines = ArrayDeque<String>(maxLines)
            file.bufferedReader().useLines { sequence ->
                sequence.forEach { line ->
                    if (lines.size == maxLines) {
                        lines.removeFirst()
                    }
                    lines.addLast(line)
                }
            }
            lines.asReversed().joinToString("\n")
        } catch (_: Exception) {
            ""
        }
    }

    fun readTail(isZeroTermux: Boolean, maxBytes: Int = 12_288): String {
        val file = logFile(isZeroTermux)
        if (!file.exists() || file.length() == 0L) {
            return ""
        }
        return try {
            RandomAccessFile(file, "r").use { raf ->
                val length = raf.length()
                val readSize = minOf(length, maxBytes.toLong()).toInt()
                raf.seek(length - readSize)
                val bytes = ByteArray(readSize)
                raf.readFully(bytes)
                val text = String(bytes, Charsets.UTF_8)
                if (readSize < length) {
                    val firstNewline = text.indexOf('\n')
                    if (firstNewline >= 0) text.substring(firstNewline + 1) else text
                } else {
                    text
                }
            }
        } catch (_: Exception) {
            ""
        }
    }
}
