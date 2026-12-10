package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppInstallMetadata(
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val packageName: String
)

object AppShareInstallHelper {

    fun getAppMetadata(context: Context): AppInstallMetadata {
        return try {
            val pm = context.packageManager
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            val verCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            AppInstallMetadata(
                appName = "उच्च माध्यमिक विद्यालय (+2), गंगौली",
                versionName = pkgInfo.versionName ?: "1.0",
                versionCode = verCode,
                packageName = context.packageName
            )
        } catch (_: Exception) {
            AppInstallMetadata(
                appName = "उच्च माध्यमिक विद्यालय (+2), गंगौली",
                versionName = "1.0",
                versionCode = 1L,
                packageName = context.packageName
            )
        }
    }

    suspend fun prepareShareableApk(context: Context): File? = withContext(Dispatchers.IO) {
        try {
            val sourcePath = context.applicationInfo?.sourceDir ?: return@withContext null
            val sourceApk = File(sourcePath)
            if (!sourceApk.exists() || !sourceApk.canRead()) return@withContext null

            val shareDir = File(context.cacheDir, "app_share").apply {
                if (!exists()) mkdirs()
            }
            val destApk = File(shareDir, "UMV_Gangauli_School_App.apk")
            sourceApk.inputStream().use { input ->
                destApk.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (destApk.exists() && destApk.length() > 0L) destApk else null
        } catch (_: Exception) {
            null
        }
    }

    fun launchShareApkIntent(context: Context, apkFile: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "उच्च माध्यमिक विद्यालय (+2), गंगौली — आधिकारिक Android App (APK)")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "उच्च माध्यमिक विद्यालय (+2), गंगौली (प्रखंड: सिमरी, जिला: बक्सर, बिहार) का आधिकारिक Android ऐप इंस्टॉल करने के लिए इस APK फ़ाइल को खोलें।"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, "ऐप APK शेयर / इंस्टॉल करने हेतु भेजें")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareInstallInstructionsText(context: Context) {
        val meta = getAppMetadata(context)
        val message = buildString {
            appendLine("🏫 उच्च माध्यमिक विद्यालय (+2), गंगौली")
            appendLine("प्रखंड: सिमरी, जिला: बक्सर (बिहार) • BSEB डिजिटल पोर्टल")
            appendLine()
            appendLine("📱 ऐप संस्करण: v${meta.versionName} (${meta.versionCode})")
            appendLine("✨ मुख्य सुविधाएं:")
            appendLine("• डिजिटल छात्र एवं स्टाफ ID कार्ड")
            appendLine("• बिहार सरकार आधिकारिक नामांकन प्रपत्र (PDF/PNG)")
            appendLine("• लाइव सूचना पट्ट (Notice Board) एवं उपस्थिति ट्रैकर")
            appendLine("• BSEB MCQ प्रैक्टिस टेस्ट, प्रश्न-पत्र डाउनलोड व अंक-पत्र")
            appendLine()
            append("📲 इंस्टॉल विधि: प्राप्त APK फ़ाइल पर टैप करें → 'Install' चुनें → अपने मोबाइल नंबर से लॉगिन या नया पंजीकरण करें।")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "उ० मा० विद्यालय गंगौली आधिकारिक ऐप")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(
            Intent.createChooser(intent, "ऐप जानकारी शेयर करें")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
