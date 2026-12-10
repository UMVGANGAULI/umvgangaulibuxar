package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Environment
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.AppreciationCertificate
import com.example.data.model.CertificateRecipientType
import com.example.data.model.CertificateTheme
import java.io.File
import java.io.FileOutputStream

object CertificateExportHelper {

    fun exportCertificatePng(
        context: Context,
        certificate: AppreciationCertificate
    ): File? {
        return try {
            val bitmap = renderCertificateBitmap(context, certificate)
            val outDir = File(context.filesDir, "certificates").apply {
                if (!exists()) mkdirs()
            }
            val safeSerial = certificate.serialNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(outDir, "Certificate_${safeSerial}.png")

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }

            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { dlDir ->
                if (!dlDir.exists()) dlDir.mkdirs()
                val dlFile = File(dlDir, "Certificate_${safeSerial}.png")
                FileOutputStream(dlFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            }

            bitmap.recycle()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareCertificateImage(context: Context, file: File, recipientName: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "प्रशस्ति पत्र - $recipientName")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "उच्च माध्यमिक विद्यालय, गंगौली (सिमरी, बक्सर) — प्रशस्ति पत्र (Certificate of Appreciation): $recipientName"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "प्रशस्ति पत्र शेयर करें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "प्रमाणपत्र साझा करने में त्रुटि", Toast.LENGTH_SHORT).show()
        }
    }

    fun openCertificateImage(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "image/png")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "प्रशस्ति पत्र देखें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "इमेज खोलने के लिए ऐप उपलब्ध नहीं है", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderCertificateBitmap(
        context: Context,
        cert: AppreciationCertificate
    ): Bitmap {
        val w = 1600
        val h = 1130
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val theme = CertificateTheme.entries.find { it.name == cert.themeName } ?: CertificateTheme.ROYAL_GOLD
        val primaryColor = theme.primaryColorHex.toInt()
        val goldColor = theme.accentGoldHex.toInt()
        val bgColor = theme.bgTintHex.toInt()

        canvas.drawColor(bgColor)

        // Subtle watermark rings
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(14, Color.red(primaryColor), Color.green(primaryColor), Color.blue(primaryColor))
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        for (i in 1..10) {
            canvas.drawCircle(w / 2f, h / 2f, i * 62f, wmPaint)
        }

        // Ornamental Double Borders
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawRect(36f, 36f, w - 36f, h - 36f, outerBorder)

        val goldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.drawRect(56f, 56f, w - 56f, h - 56f, goldBorder)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRect(68f, 68f, w - 68f, h - 68f, innerBorder)

        // Corner Accents
        val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldColor }
        val corners = listOf(
            56f to 56f,
            (w - 56f) to 56f,
            56f to (h - 56f),
            (w - 56f) to (h - 56f)
        )
        corners.forEach { (cx, cy) ->
            canvas.drawCircle(cx, cy, 16f, cornerPaint)
        }

        // Logo
        val logo = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_school_logo)
        } catch (_: Exception) {
            null
        }
        if (logo != null) {
            val logoRect = RectF(w / 2f - 52f, 96f, w / 2f + 52f, 200f)
            val save = canvas.save()
            val clip = Path().apply { addOval(logoRect, Path.Direction.CW) }
            canvas.clipPath(clip)
            canvas.drawBitmap(logo, Rect(0, 0, logo.width, logo.height), logoRect, null)
            canvas.restoreToCount(save)
            canvas.drawCircle(logoRect.centerX(), logoRect.centerY(), 53f, goldBorder)
        }

        // School Header
        val schoolPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 40f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("उच्च माध्यमिक विद्यालय, गंगौली", w / 2f, 250f, schoolPaint)

        val addrPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 23f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रखंड: सिमरी • जिला: बक्सर (बिहार) - 802130 • संबद्धता: BSEB, Patna", w / 2f, 286f, addrPaint)

        // Title Ribbon
        val ribbonRect = RectF(w / 2f - 390f, 315f, w / 2f + 390f, 385f)
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
        canvas.drawRoundRect(ribbonRect, 35f, 35f, ribbonPaint)
        canvas.drawRoundRect(ribbonRect, 35f, 35f, goldBorder)

        val ribbonText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 31f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रशस्ति पत्र • CERTIFICATE OF APPRECIATION", w / 2f, 361f, ribbonText)

        // Recipient Role Tag
        val roleLabel = if (cert.recipientType == CertificateRecipientType.STAFF.name) {
            "शिक्षक / स्टाफ सम्मान (STAFF EXCELLENCE AWARD)"
        } else {
            "छात्र-छात्रा मेधा सम्मान (STUDENT MERIT AWARD)"
        }
        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(roleLabel, w / 2f, 434f, rolePaint)

        // Presented To
        val presentedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("यह प्रमाण पत्र ससम्मान प्रदान किया जाता है:", w / 2f, 476f, presentedPaint)

        // Recipient Name
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 54f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(cert.recipientName, w / 2f, 548f, namePaint)

        val underlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            strokeWidth = 3f
        }
        canvas.drawLine(w / 2f - 290f, 566f, w / 2f + 290f, 566f, underlinePaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(cert.recipientSubtitle, w / 2f, 606f, subPaint)

        // Achievement Title
        val achPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#92400E")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("★ ${cert.achievementTitle} ★", w / 2f, 660f, achPaint)

        // Citation Paragraph using StaticLayout
        val citPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 25f
        }
        val citWidth = w - 280
        val staticLayout = StaticLayout.Builder.obtain(
            cert.citationText, 0, cert.citationText.length, citPaint, citWidth
        ).setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1.15f)
            .build()

        canvas.save()
        canvas.translate(140f, 692f)
        staticLayout.draw(canvas)
        canvas.restore()

        // Footer: Date/Serial on Left | Gold Seal Center | Signature Right
        val footerY = h - 180f
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("दिनांक (Date): ${cert.issueDate}", 120f, footerY + 28f, metaPaint)
        canvas.drawText("क्रमांक (Serial): ${cert.serialNumber}", 120f, footerY + 62f, metaPaint)

        // Gold Seal
        val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.FILL
        }
        canvas.drawCircle(w / 2f, footerY + 34f, 54f, sealPaint)
        val sealInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(w / 2f, footerY + 34f, 44f, sealInner)
        val sealTxt = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("OFFICIAL", w / 2f, footerY + 26f, sealTxt)
        canvas.drawText("SEAL", w / 2f, footerY + 46f, sealTxt)

        // Principal Signature
        val sigLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            strokeWidth = 2.5f
        }
        canvas.drawLine(w - 430f, footerY + 36f, w - 120f, footerY + 36f, sigLinePaint)
        val sigTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 23f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रधानाध्यापक", w - 275f, footerY + 20f, sigTitle)
        val sigSub = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(cert.issuedBy, w - 275f, footerY + 64f, sigSub)

        return bmp
    }
}
