package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.StaffCardOrientation
import com.example.data.model.StaffCardProfile
import com.example.data.model.StaffCardTheme
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object StaffIdCardExportHelper {

    fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun exportStaffIdCardPng(
        context: Context,
        profile: StaffCardProfile,
        theme: StaffCardTheme,
        orientation: StaffCardOrientation,
        photoBitmap: Bitmap?
    ): File? {
        return try {
            val bitmap = renderCardSheetBitmap(
                context = context,
                profile = profile,
                theme = theme,
                orientation = orientation,
                photoBitmap = photoBitmap
            )

            val outDir = File(context.filesDir, "staff_id_cards").apply {
                if (!exists()) mkdirs()
            }
            val safeName = profile.employeeCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(outDir, "Staff_ID_${safeName}.png")

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }

            // Also save a copy to app external downloads if available
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { dlDir ->
                if (!dlDir.exists()) dlDir.mkdirs()
                val dlFile = File(dlDir, "Staff_ID_${safeName}.png")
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

    fun shareIdCardImage(context: Context, file: File, staffName: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "स्टाफ पहचान पत्र - $staffName")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "उच्च माध्यमिक विद्यालय, गंगौली (सिमरी, बक्सर) — आधिकारिक स्टाफ आई-कार्ड: $staffName"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "स्टाफ आई-कार्ड शेयर करें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "आई-कार्ड साझा करने में त्रुटि हुई", Toast.LENGTH_SHORT).show()
        }
    }

    fun openIdCardImage(context: Context, file: File) {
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
            val chooser = Intent.createChooser(intent, "स्टाफ आई-कार्ड देखें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "इमेज खोलने के लिए ऐप उपलब्ध नहीं है", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderCardSheetBitmap(
        context: Context,
        profile: StaffCardProfile,
        theme: StaffCardTheme,
        orientation: StaffCardOrientation,
        photoBitmap: Bitmap?
    ): Bitmap {
        val logoBitmap = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_school_logo)
        } catch (_: Exception) {
            null
        }

        return if (orientation == StaffCardOrientation.VERTICAL) {
            // Side-by-side Front & Back Vertical Badges (1400 x 1080)
            val sheetW = 1440
            val sheetH = 1120
            val bmp = Bitmap.createBitmap(sheetW, sheetH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.parseColor("#EFF4FA"))

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            // Front card rect
            val cardW = 620f
            val cardH = 960f
            val frontRect = RectF(70f, 95f, 70f + cardW, 95f + cardH)
            val backRect = RectF(750f, 95f, 750f + cardW, 95f + cardH)

            canvas.drawText("अग्रभाग (FRONT SIDE)", frontRect.centerX(), 62f, labelPaint)
            canvas.drawText("पृष्ठभाग (BACK SIDE)", backRect.centerX(), 62f, labelPaint)

            drawVerticalFrontCard(canvas, frontRect, profile, theme, logoBitmap, photoBitmap)
            drawVerticalBackCard(canvas, backRect, profile, theme, logoBitmap)
            bmp
        } else {
            // Stacked Front & Back Horizontal CR80 Cards (1120 x 1420)
            val sheetW = 1120
            val sheetH = 1440
            val bmp = Bitmap.createBitmap(sheetW, sheetH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.parseColor("#EFF4FA"))

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            val cardW = 960f
            val cardH = 600f
            val frontRect = RectF(80f, 90f, 80f + cardW, 90f + cardH)
            val backRect = RectF(80f, 775f, 80f + cardW, 775f + cardH)

            canvas.drawText("अग्रभाग (FRONT SIDE)", frontRect.centerX(), 60f, labelPaint)
            canvas.drawText("पृष्ठभाग (BACK SIDE)", backRect.centerX(), 745f, labelPaint)

            drawHorizontalFrontCard(canvas, frontRect, profile, theme, logoBitmap, photoBitmap)
            drawHorizontalBackCard(canvas, backRect, profile, theme, logoBitmap)
            bmp
        }
    }

    private fun drawCardShell(canvas: Canvas, rect: RectF, theme: StaffCardTheme) {
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 15, 23, 42)
        }
        canvas.drawRoundRect(
            RectF(rect.left + 6f, rect.top + 10f, rect.right + 6f, rect.bottom + 10f),
            34f,
            34f,
            shadowPaint
        )

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        canvas.drawRoundRect(rect, 32f, 32f, bgPaint)

        // Subtle watermark arcs
        val save = canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, 32f, 32f, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(14, Color.red(theme.androidPrimaryDark), Color.green(theme.androidPrimaryDark), Color.blue(theme.androidPrimaryDark))
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        for (i in 0..8) {
            canvas.drawCircle(rect.right - 40f, rect.bottom - 40f, 90f + i * 32f, wavePaint)
        }
        canvas.restoreToCount(save)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(rect, 32f, 32f, borderPaint)
    }

    private fun drawVerticalFrontCard(
        canvas: Canvas,
        rect: RectF,
        profile: StaffCardProfile,
        theme: StaffCardTheme,
        logoBitmap: Bitmap?,
        photoBitmap: Bitmap?
    ) {
        drawCardShell(canvas, rect, theme)
        val save = canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, 32f, 32f, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        // Top Gradient Header
        val headerH = 265f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.top + headerH,
                theme.androidPrimaryDark, theme.androidPrimaryLight,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect.left, rect.top, rect.right, rect.top + headerH, headerPaint)

        // Gold Metallic Strip under header
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
        }
        canvas.drawRect(rect.left, rect.top + headerH - 10f, rect.right, rect.top + headerH, goldPaint)

        // Lanyard Slot Punch
        val slotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        val slotRect = RectF(rect.centerX() - 46f, rect.top + 16f, rect.centerX() + 46f, rect.top + 32f)
        canvas.drawRoundRect(slotRect, 8f, 8f, slotPaint)

        // School Logo
        if (logoBitmap != null) {
            val logoBox = RectF(rect.left + 26f, rect.top + 52f, rect.left + 114f, rect.top + 140f)
            val circleBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawCircle(logoBox.centerX(), logoBox.centerY(), 46f, circleBg)
            drawCircularBitmap(canvas, logoBitmap, logoBox)
        }

        // School Title Text
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 255, 255)
            textSize = 18f
        }
        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawText("उच्च माध्यमिक विद्यालय, गंगौली", rect.left + 130f, rect.top + 82f, titlePaint)
        canvas.drawText("प्रखंड: सिमरी, जिला: बक्सर (बिहार) - 802130", rect.left + 130f, rect.top + 110f, subPaint)
        canvas.drawText("STAFF IDENTITY CARD • सत्र 2025-27", rect.left + 130f, rect.top + 138f, tagPaint)

        // Circular Staff Photo overlapping header
        val photoRadius = 92f
        val photoCy = rect.top + headerH + 22f
        val photoOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(rect.centerX(), photoCy, photoRadius + 8f, photoOuterPaint)
        val photoGoldRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.drawCircle(rect.centerX(), photoCy, photoRadius + 4f, photoGoldRing)

        val photoRect = RectF(
            rect.centerX() - photoRadius, photoCy - photoRadius,
            rect.centerX() + photoRadius, photoCy + photoRadius
        )
        if (photoBitmap != null) {
            drawCircularBitmap(canvas, photoBitmap, photoRect)
        } else {
            val avatarBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
            canvas.drawCircle(rect.centerX(), photoCy, photoRadius, avatarBg)
            val initialsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.androidPrimaryDark
                textSize = 54f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val initials = profile.fullName.trim().split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().toString() }
                .ifBlank { "ST" }
            canvas.drawText(initials, rect.centerX(), photoCy + 18f, initialsPaint)
        }

        // Staff Name & Designation
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val ellipsizedName = TextUtils.ellipsize(profile.fullName, namePaint, rect.width() - 48f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellipsizedName, rect.centerX(), photoCy + photoRadius + 48f, namePaint)

        // Designation pill
        val pillW = rect.width() - 100f
        val pillRect = RectF(rect.centerX() - pillW / 2f, photoCy + photoRadius + 64f, rect.centerX() + pillW / 2f, photoCy + photoRadius + 108f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.androidPrimaryDark }
        canvas.drawRoundRect(pillRect, 22f, 22f, pillPaint)

        val desigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val ellipsizedDesig = TextUtils.ellipsize(profile.designation, desigPaint, pillW - 24f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellipsizedDesig, rect.centerX(), pillRect.centerY() + 7f, desigPaint)

        // Key-Value Info Block
        var y = pillRect.bottom + 36f
        val fields = listOf(
            "कर्मचारी कोड (Emp ID)" to profile.employeeCode,
            "विभाग / विषय (Dept)" to profile.department,
            "नियुक्त कक्षाएं (Classes)" to profile.classesAssigned,
            "शैक्षणिक योग्यता" to profile.qualification,
            "मोबाइल (Mobile)" to profile.mobileNumber,
            "रक्त समूह (Blood Grp)" to profile.bloodGroup
        )
        fields.forEach { (label, value) ->
            drawKeyValueLine(canvas, rect.left + 32f, rect.right - 32f, y, label, value, theme)
            y += 42f
        }

        // Bottom Footer Band with QR & Verified Seal
        val footerTop = rect.bottom - 145f
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRect(rect.left, footerTop, rect.right, rect.bottom, footerPaint)
        canvas.drawRect(rect.left, footerTop, rect.right, footerTop + 4f, goldPaint)

        // QR Code Matrix on left
        val qrSize = 104f
        val qrLeft = rect.left + 32f
        val qrTop = footerTop + 20f
        drawVectorQr(canvas, RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), profile.employeeCode + profile.mobileNumber, theme.androidPrimaryDark)

        // Verified Label + Barcode/ID on right
        val verPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("VERIFIED STAFF • BSEB", qrLeft + qrSize + 24f, footerTop + 48f, verPaint)

        val validPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 17f
        }
        canvas.drawText("वैधता: ${profile.validTill}", qrLeft + qrSize + 24f, footerTop + 76f, validPaint)
        drawVectorBarcode(canvas, RectF(qrLeft + qrSize + 24f, footerTop + 88f, rect.right - 32f, footerTop + 124f), profile.employeeCode, theme.androidPrimaryDark)

        canvas.restoreToCount(save)
    }

    private fun drawVerticalBackCard(
        canvas: Canvas,
        rect: RectF,
        profile: StaffCardProfile,
        theme: StaffCardTheme,
        logoBitmap: Bitmap?
    ) {
        drawCardShell(canvas, rect, theme)
        val save = canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, 32f, 32f, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        // Header Band
        val headerH = 120f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.top + headerH,
                theme.androidPrimaryDark, theme.androidPrimaryLight,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect.left, rect.top, rect.right, rect.top + headerH, headerPaint)

        val slotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        canvas.drawRoundRect(RectF(rect.centerX() - 46f, rect.top + 16f, rect.centerX() + 46f, rect.top + 32f), 8f, 8f, slotPaint)

        val hText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("निर्देश एवं विद्यालय विवरण", rect.centerX(), rect.top + 78f, hText)
        val subH = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("TERMS, EMERGENCY & OFFICIAL SEAL", rect.centerX(), rect.top + 104f, subH)

        // Emergency Box
        val boxRect = RectF(rect.left + 28f, rect.top + 148f, rect.right - 28f, rect.top + 285f)
        val boxBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF2F2") }
        val boxBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FECACA")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(boxRect, 18f, 18f, boxBg)
        canvas.drawRoundRect(boxRect, 18f, 18f, boxBorder)

        val emTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#991B1B")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val emText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 18f
        }
        canvas.drawText("आपातकालीन सूचना (Emergency Info)", boxRect.left + 20f, boxRect.top + 34f, emTitle)
        canvas.drawText("रक्त समूह (Blood Group): ${profile.bloodGroup}", boxRect.left + 20f, boxRect.top + 68f, emText)
        canvas.drawText("आपातकालीन फोन: ${profile.emergencyContact}", boxRect.left + 20f, boxRect.top + 96f, emText)
        canvas.drawText("कार्यभार वर्ष: ${profile.joiningYear} | UDISE: ${profile.udiseCode}", boxRect.left + 20f, boxRect.top + 124f, emText)

        // Instructions
        val instTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val instBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 18f
        }
        var iy = boxRect.bottom + 42f
        canvas.drawText("महत्वपूर्ण निर्देश (Instructions):", rect.left + 32f, iy, instTitle)
        iy += 34f
        val rules = listOf(
            "1. विद्यालय परिसर एवं ड्यूटी के दौरान यह कार्ड धारण करना अनिवार्य है।",
            "2. यह पहचान पत्र अहस्तांतरणीय (Non-Transferable) है।",
            "3. कार्ड खो जाने पर तुरंत प्रधानाध्यापक कार्यालय में सूचित करें।",
            "4. यह कार्ड बिहार विद्यालय परीक्षा समिति संबद्धता अंतर्गत मान्य है।"
        )
        rules.forEach { rule ->
            canvas.drawText(rule, rect.left + 32f, iy, instBody)
            iy += 34f
        }

        // School Address
        iy += 16f
        canvas.drawText("विद्यालय पता (School Address):", rect.left + 32f, iy, instTitle)
        iy += 30f
        canvas.drawText("उच्च माध्यमिक विद्यालय, गंगौली", rect.left + 32f, iy, instBody)
        iy += 28f
        canvas.drawText("प्रखंड: सिमरी, जिला: बक्सर, बिहार - 802130", rect.left + 32f, iy, instBody)

        // Round Stamp & Signature
        val stampCx = rect.left + 125f
        val stampCy = rect.bottom - 185f
        drawOfficialRoundStamp(canvas, stampCx, stampCy, 64f, theme.androidPrimaryDark)

        val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val sigX = rect.right - 150f
        canvas.drawText("प्रधानाध्यापक", sigX, rect.bottom - 190f, sigPaint)
        val sigLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            strokeWidth = 2f
        }
        canvas.drawLine(sigX - 95f, rect.bottom - 175f, sigX + 95f, rect.bottom - 175f, sigLine)
        val sigSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रधानाध्यापक के हस्ताक्षर", sigX, rect.bottom - 150f, sigSub)
        canvas.drawText("उ० मा० वि० गंगौली, बक्सर", sigX, rect.bottom - 128f, sigSub)

        // Bottom Barcode Band
        val footerTop = rect.bottom - 95f
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.androidPrimaryDark }
        canvas.drawRect(rect.left, footerTop, rect.right, rect.bottom, footerBg)
        drawVectorBarcode(canvas, RectF(rect.left + 70f, footerTop + 14f, rect.right - 70f, footerTop + 56f), profile.employeeCode, Color.WHITE)
        val codeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
            textSize = 17f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.employeeCode, rect.centerX(), footerTop + 80f, codeText)

        canvas.restoreToCount(save)
    }

    private fun drawHorizontalFrontCard(
        canvas: Canvas,
        rect: RectF,
        profile: StaffCardProfile,
        theme: StaffCardTheme,
        logoBitmap: Bitmap?,
        photoBitmap: Bitmap?
    ) {
        drawCardShell(canvas, rect, theme)
        val save = canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, 32f, 32f, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        // Top Header Band
        val headerH = 128f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.top + headerH,
                theme.androidPrimaryDark, theme.androidPrimaryLight,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect.left, rect.top, rect.right, rect.top + headerH, headerPaint)

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.androidAccentGold }
        canvas.drawRect(rect.left, rect.top + headerH - 8f, rect.right, rect.top + headerH, goldPaint)

        if (logoBitmap != null) {
            val logoBox = RectF(rect.left + 26f, rect.top + 22f, rect.left + 106f, rect.top + 102f)
            val whiteCircle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawCircle(logoBox.centerX(), logoBox.centerY(), 42f, whiteCircle)
            drawCircularBitmap(canvas, logoBitmap, logoBox)
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 255, 255)
            textSize = 18f
        }
        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("उच्च माध्यमिक विद्यालय, गंगौली", rect.left + 124f, rect.top + 56f, titlePaint)
        canvas.drawText("प्रखंड: सिमरी, जिला: बक्सर (बिहार) - 802130", rect.left + 124f, rect.top + 88f, subPaint)
        canvas.drawText("STAFF ID CARD", rect.right - 28f, rect.top + 56f, tagPaint)
        canvas.drawText("सत्र: 2025-27", rect.right - 28f, rect.top + 88f, tagPaint)

        // Left Photo Column
        val photoBox = RectF(rect.left + 32f, rect.top + 158f, rect.left + 232f, rect.top + 398f)
        val photoBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val photoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        canvas.drawRoundRect(photoBox, 18f, 18f, photoBg)
        if (photoBitmap != null) {
            val savePhoto = canvas.save()
            val pPath = Path().apply { addRoundRect(photoBox, 18f, 18f, Path.Direction.CW) }
            canvas.clipPath(pPath)
            val src = Rect(0, 0, photoBitmap.width, photoBitmap.height)
            canvas.drawBitmap(photoBitmap, src, photoBox, null)
            canvas.restoreToCount(savePhoto)
        } else {
            val initPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.androidPrimaryDark
                textSize = 62f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val initials = profile.fullName.trim().split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().toString() }
                .ifBlank { "ST" }
            canvas.drawText(initials, photoBox.centerX(), photoBox.centerY() + 20f, initPaint)
        }
        canvas.drawRoundRect(photoBox, 18f, 18f, photoBorder)

        // QR under photo
        drawVectorQr(
            canvas,
            RectF(photoBox.left + 44f, photoBox.bottom + 18f, photoBox.left + 156f, photoBox.bottom + 130f),
            profile.employeeCode + profile.mobileNumber,
            theme.androidPrimaryDark
        )

        // Right Details Column
        val rightX = photoBox.right + 32f
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            TextUtils.ellipsize(profile.fullName, namePaint, rect.right - rightX - 28f, TextUtils.TruncateAt.END).toString(),
            rightX,
            rect.top + 186f,
            namePaint
        )

        val pillRect = RectF(rightX, rect.top + 204f, rect.right - 32f, rect.top + 244f)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.androidPrimaryDark }
        canvas.drawRoundRect(pillRect, 14f, 14f, pillBg)
        val desigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            TextUtils.ellipsize(profile.designation, desigPaint, pillRect.width() - 28f, TextUtils.TruncateAt.END).toString(),
            pillRect.left + 16f,
            pillRect.centerY() + 7f,
            desigPaint
        )

        var y = rect.top + 286f
        val fields = listOf(
            "कर्मचारी कोड (ID)" to profile.employeeCode,
            "विभाग / विषय" to profile.department,
            "नियुक्त कक्षाएं" to profile.classesAssigned,
            "योग्यता" to profile.qualification,
            "मोबाइल नंबर" to profile.mobileNumber,
            "रक्त समूह (Blood)" to "${profile.bloodGroup}  •  वैध: ${profile.validTill}"
        )
        fields.forEach { (k, v) ->
            drawKeyValueLine(canvas, rightX, rect.right - 32f, y, k, v, theme)
            y += 42f
        }

        // Bottom Stripe
        canvas.drawRect(rect.left, rect.bottom - 18f, rect.right, rect.bottom, headerPaint)
        canvas.restoreToCount(save)
    }

    private fun drawHorizontalBackCard(
        canvas: Canvas,
        rect: RectF,
        profile: StaffCardProfile,
        theme: StaffCardTheme,
        logoBitmap: Bitmap?
    ) {
        drawCardShell(canvas, rect, theme)
        val save = canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, 32f, 32f, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        // Magnetic / Security Stripe
        val magPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.androidPrimaryDark }
        canvas.drawRect(rect.left, rect.top + 34f, rect.right, rect.top + 96f, magPaint)
        val magText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidAccentGold
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("उच्च माध्यमिक विद्यालय, गंगौली • आधिकारिक स्टाफ प्रमाणिकता", rect.centerX(), rect.top + 73f, magText)

        // Left: Instructions
        val instTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val instBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 18f
        }
        var y = rect.top + 144f
        canvas.drawText("महत्वपूर्ण निर्देश (Terms & Conditions):", rect.left + 32f, y, instTitle)
        y += 34f
        listOf(
            "1. ड्यूटी के समय यह पहचान पत्र धारण करना अनिवार्य है।",
            "2. यह कार्ड अहस्तांतरणीय (Non-Transferable) है।",
            "3. खो जाने पर तुरंत प्रधानाध्यापक कार्यालय में सूचित करें।",
            "4. विद्यालय पता: गंगौली, सिमरी, बक्सर, बिहार - 802130",
            "5. आपातकालीन संपर्क: ${profile.emergencyContact} | रक्त समूह: ${profile.bloodGroup}"
        ).forEach { line ->
            canvas.drawText(line, rect.left + 32f, y, instBody)
            y += 34f
        }

        // Right: Round Seal + Principal Sign
        drawOfficialRoundStamp(canvas, rect.right - 150f, rect.top + 230f, 68f, theme.androidPrimaryDark)
        val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रधानाध्यापक के हस्ताक्षर", rect.right - 150f, rect.top + 340f, sigPaint)

        // Bottom Barcode Footer
        val footerTop = rect.bottom - 98f
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRect(rect.left, footerTop, rect.right, rect.bottom, footerBg)
        drawVectorBarcode(canvas, RectF(rect.left + 140f, footerTop + 14f, rect.right - 140f, footerTop + 56f), profile.employeeCode, theme.androidPrimaryDark)
        val codeTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.androidPrimaryDark
            textSize = 18f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("EMP CODE: ${profile.employeeCode}  •  UDISE: ${profile.udiseCode}", rect.centerX(), footerTop + 82f, codeTxt)

        canvas.restoreToCount(save)
    }

    private fun drawKeyValueLine(
        canvas: Canvas,
        left: Float,
        right: Float,
        y: Float,
        label: String,
        value: String,
        theme: StaffCardTheme
    ) {
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(label, left, y, labelPaint)
        val maxValW = (right - left) * 0.56f
        val clipped = TextUtils.ellipsize(value, valuePaint, maxValW, TextUtils.TruncateAt.END).toString()
        canvas.drawText(clipped, right, y, valuePaint)

        val divPaint = Paint().apply { color = Color.parseColor("#E2E8F0") }
        canvas.drawLine(left, y + 10f, right, y + 10f, divPaint)
    }

    private fun drawCircularBitmap(canvas: Canvas, bitmap: Bitmap, dest: RectF) {
        val save = canvas.save()
        val path = Path().apply { addOval(dest, Path.Direction.CW) }
        canvas.clipPath(path)
        val src = Rect(0, 0, bitmap.width, bitmap.height)
        canvas.drawBitmap(bitmap, src, dest, null)
        canvas.restoreToCount(save)
    }

    private fun drawOfficialRoundStamp(canvas: Canvas, cx: Float, cy: Float, radius: Float, colorInt: Int) {
        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(cx, cy, radius, stampPaint)
        canvas.drawCircle(cx, cy, radius - 10f, stampPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("उ० मा० वि०", cx, cy - 8f, textPaint)
        canvas.drawText("गंगौली", cx, cy + 10f, textPaint)
        canvas.drawText("★ बक्सर ★", cx, cy + 28f, textPaint)
    }

    private fun drawVectorQr(canvas: Canvas, rect: RectF, seed: String, colorInt: Int) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRect(rect, bg)
        val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorInt }

        val grid = 15
        val cell = rect.width() / grid
        val hash = abs(seed.hashCode())

        fun drawFinder(gx: Int, gy: Int) {
            val fRect = RectF(rect.left + gx * cell, rect.top + gy * cell, rect.left + (gx + 5) * cell, rect.top + (gy + 5) * cell)
            canvas.drawRect(fRect, dark)
            val inner = RectF(fRect.left + cell, fRect.top + cell, fRect.right - cell, fRect.bottom - cell)
            canvas.drawRect(inner, bg)
            val core = RectF(fRect.left + 2 * cell, fRect.top + 2 * cell, fRect.right - 2 * cell, fRect.bottom - 2 * cell)
            canvas.drawRect(core, dark)
        }

        drawFinder(0, 0)
        drawFinder(grid - 5, 0)
        drawFinder(0, grid - 5)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inFinder = (r < 6 && c < 6) || (r < 6 && c >= grid - 6) || (r >= grid - 6 && c < 6)
                if (!inFinder) {
                    val bit = ((hash ushr ((r * 7 + c * 13) % 30)) xor (r * c + r + c)) and 1
                    if (bit == 1) {
                        canvas.drawRect(
                            rect.left + c * cell,
                            rect.top + r * cell,
                            rect.left + (c + 0.9f) * cell,
                            rect.top + (r + 0.9f) * cell,
                            dark
                        )
                    }
                }
            }
        }
    }

    private fun drawVectorBarcode(canvas: Canvas, rect: RectF, seed: String, colorInt: Int) {
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorInt }
        val bars = 36
        val step = rect.width() / bars
        val hash = abs(seed.hashCode())
        for (i in 0 until bars) {
            val wFactor = if ((i == 0 || i == bars - 1 || ((hash shr (i % 24)) and 1) == 1)) 0.72f else 0.36f
            if (i % 2 == 0 || ((hash shr (i % 16)) and 1) == 1) {
                canvas.drawRect(
                    rect.left + i * step,
                    rect.top,
                    rect.left + i * step + step * wFactor,
                    rect.bottom,
                    barPaint
                )
            }
        }
    }
}
