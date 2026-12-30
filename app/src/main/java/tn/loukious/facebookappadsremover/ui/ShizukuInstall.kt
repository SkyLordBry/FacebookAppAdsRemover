package tn.loukious.facebookappadsremover.ui

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import rikka.shizuku.Shizuku
import java.io.File

/**
 * Minimal Shizuku helper: checks availability/permission and installs an APK
 * without root by running `pm install` through Shizuku's privileged shell.
 */
object ShizukuInstall {

    const val PERMISSION_REQUEST_CODE = 0x5348 // "SH"

    fun isAvailable(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean {
        if (!isAvailable() || Shizuku.isPreV11()) return false
        return runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }
            .getOrDefault(false)
    }

    /** Returns true if a permission request was launched. */
    fun requestPermissionIfNeeded(): Boolean {
        if (!isAvailable() || Shizuku.isPreV11()) return false
        val granted = runCatching { Shizuku.checkSelfPermission() }
            .getOrDefault(PackageManager.PERMISSION_DENIED)
        if (granted == PackageManager.PERMISSION_GRANTED) return false
        // The system only shows the request dialog the first time; if it
        // already asked, the user has to grant it from settings.
        if (runCatching { Shizuku.shouldShowRequestPermissionRationale() }.getOrDefault(false)) return false
        runCatching { Shizuku.requestPermission(PERMISSION_REQUEST_CODE) }
        return true
    }

    /**
     * Installs an APK from a content Uri by streaming it to /data/local/tmp then
     * invoking `pm install` via Shizuku. Returns null on success, or an error message.
     */
    fun installApk(context: Context, uri: Uri): String? = runCatching {
        if (!isAvailable()) return "Shizuku is not running"
        val granted = runCatching { Shizuku.checkSelfPermission() }
            .getOrDefault(PackageManager.PERMISSION_DENIED)
        if (granted != PackageManager.PERMISSION_GRANTED) {
            return "Shizuku permission not granted"
        }

        val tmpName = "fbar-install-${System.currentTimeMillis()}.apk"
        val remoteTmp = "/data/local/tmp/$tmpName"
        val localTmp = File(context.cacheDir, tmpName)
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                localTmp.outputStream().use { out -> input.copyTo(out) }
            } ?: return "Couldn't read the APK"

            val cp = runShizuku("cp ${shellQuote(localTmp.absolutePath)} ${shellQuote(remoteTmp)} && chmod 644 ${shellQuote(remoteTmp)}")
            if (cp.first != 0) return "Copy failed: ${cp.second.ifBlank { cp.third.ifBlank { "exit ${cp.first}" } }}"

            val install = runShizuku("pm install -r -d ${shellQuote(remoteTmp)}")
            val out = (install.second + "\n" + install.third).trim()
            if (install.first != 0 || !out.contains("Success")) {
                return "Install failed: ${out.ifBlank { "exit ${install.first}" }}"
            }
            null
        } finally {
            runCatching { localTmp.delete() }
            runCatching { runShizuku("rm -f ${shellQuote(remoteTmp)}") }
        }
    }.getOrElse { it.message ?: "Install failed" }

    private fun shellQuote(s: String): String = "'" + s.replace("'", "'\\''") + "'"

    private fun runShizuku(command: String): Triple<Int, String, String> {
        val process = newProcess(arrayOf("sh", "-c", command))
        val stdout = process.inputStream.bufferedReader().readText()
        val stderr = process.errorStream.bufferedReader().readText()
        val code = process.waitFor()
        runCatching { process.destroy() }
        return Triple(code, stdout.trim(), stderr.trim())
    }

    private fun newProcess(cmd: Array<String>): Process {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        return method.invoke(null, cmd, null, null) as Process
    }
}
