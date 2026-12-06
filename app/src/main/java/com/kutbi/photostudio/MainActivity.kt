package com.kutbi.photostudio

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.provider.MediaStore
import android.content.ContentValues
import android.view.Gravity
import android.widget.*
import android.text.InputType
import java.io.OutputStream

class MainActivity : Activity() {
    private val photoBitmaps = mutableListOf<Bitmap>()
    private lateinit var modeSpinner: Spinner
    private lateinit var serviceSpinner: Spinner
    private lateinit var locationInput: EditText
    private lateinit var detailsInput: EditText
    private lateinit var photoStatus: TextView
    private lateinit var captionView: TextView

    private val modes = listOf("Before & After", "Single Photo", "Multiple Photos", "Collage")
    private val services = listOf(
        "Aluminium window repair", "uPVC window repair", "Sliding door repair",
        "Sliding window roller / wheel replacement", "Window lock replacement",
        "Broken glass replacement", "Mosquito mesh replacement",
        "Aluminium / uPVC installation", "Pigeon net installation", "Other service"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val navy = Color.rgb(16, 35, 63)
        val gold = Color.rgb(216, 182, 106)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(24))
            setBackgroundColor(Color.rgb(246, 247, 249))
        }
        val scroll = ScrollView(this)
        scroll.addView(page)

        val header = TextView(this).apply {
            text = "KUTBI\nPHOTO STUDIO"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(24), dp(16), dp(24))
            setBackgroundColor(navy)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        page.addView(header, matchWrap())

        val intro = TextView(this).apply {
            text = "Create branded project photos for Google and Instagram"
            textSize = 15f
            setTextColor(navy)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(10))
        }
        page.addView(intro)

        page.addView(sectionLabel("CHOOSE PHOTO FORMAT", navy))
        modeSpinner = Spinner(this)
        modeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, modes)
        modeSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                clearPhotos()
                updatePhotoStatus()
            }
        }
        page.addView(modeSpinner, matchWrap())

        val chooseButton = actionButton("CHOOSE PROJECT PHOTO(S)", navy)
        chooseButton.setOnClickListener { choosePhotos() }
        page.addView(chooseButton, matchWrap())

        photoStatus = TextView(this).apply {
            text = "No photos selected"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }
        page.addView(photoStatus, matchWrap())

        page.addView(sectionLabel("PROJECT DETAILS", navy))
        serviceSpinner = Spinner(this)
        serviceSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, services)
        page.addView(serviceSpinner, matchWrap())

        locationInput = EditText(this).apply {
            hint = "Project location (e.g. Gottigere, Bengaluru)"
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.WHITE)
        }
        page.addView(locationInput, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(10) })

        detailsInput = EditText(this).apply {
            hint = "Description / extra project details (optional)"
            textSize = 15f
            minLines = 3
            gravity = Gravity.TOP
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.WHITE)
        }
        page.addView(detailsInput, LinearLayout.LayoutParams(-1, dp(92)).apply { topMargin = dp(10) })

        val createButton = actionButton("CREATE KUTBI BRANDED IMAGE(S)", gold).apply {
            setTextColor(navy)
            setOnClickListener { createGraphics() }
        }
        page.addView(createButton, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(16) })

        page.addView(sectionLabel("GOOGLE BUSINESS CAPTION", navy))
        captionView = TextView(this).apply {
            text = "Your project caption will appear here."
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.WHITE)
        }
        page.addView(captionView, matchWrap())

        val copyButton = actionButton("COPY CAPTION", navy)
        copyButton.setOnClickListener {
            val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("Kutbi caption", captionView.text))
            Toast.makeText(this, "Caption copied", Toast.LENGTH_SHORT).show()
        }
        page.addView(copyButton, matchWrap())

        val saveNote = TextView(this).apply {
            text = "Your photos stay on your phone. Nothing is uploaded or posted automatically."
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(4))
        }
        page.addView(saveNote)
        setContentView(scroll)
    }

    private fun sectionLabel(text: String, color: Int): TextView = TextView(this).apply {
        this.text = text
        textSize = 13f
        setTextColor(color)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(18), 0, dp(8))
    }

    private fun actionButton(text: String, color: Int): Button = Button(this).apply {
        this.text = text
        textSize = 13f
        setTextColor(Color.WHITE)
        setBackgroundColor(color)
        isAllCaps = false
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun clearPhotos() {
        photoBitmaps.clear()
    }

    private fun updatePhotoStatus() {
        photoStatus.text = if (photoBitmaps.isEmpty()) "No photos selected" else "${photoBitmaps.size} photo(s) selected"
    }

    private fun choosePhotos() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, modeSpinner.selectedItemPosition >= 2)
        }
        startActivityForResult(intent, 201)
    }

    @Deprecated("Using the platform activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 201 || resultCode != RESULT_OK || data == null) return
        clearPhotos()
        try {
            val clip = data.clipData
            if (clip != null) {
                for (i in 0 until clip.itemCount) {
                    loadBitmap(clip.getItemAt(i).uri)?.let { photoBitmaps.add(it) }
                }
            } else {
                data.data?.let { loadBitmap(it)?.let { bitmap -> photoBitmaps.add(bitmap) } }
            }
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open selected photos", Toast.LENGTH_LONG).show()
        }
        updatePhotoStatus()
    }

    private fun loadBitmap(uri: Uri): Bitmap? = try {
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    } catch (_: Exception) { null }

    private fun createGraphics() {
        val mode = modeSpinner.selectedItemPosition
        val required = when (mode) {
            0 -> photoBitmaps.size == 2
            1 -> photoBitmaps.size == 1
            else -> photoBitmaps.isNotEmpty()
        }
        if (!required) {
            val message = if (mode == 0) "Please select exactly 2 photos: BEFORE and AFTER"
                else "Please select at least one project photo"
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            return
        }
        if (mode == 3 && photoBitmaps.size < 2) {
            Toast.makeText(this, "Choose at least 2 photos for a collage", Toast.LENGTH_LONG).show()
            return
        }

        val location = locationInput.text.toString().trim().ifBlank { "Bengaluru" }
        val service = serviceSpinner.selectedItem.toString()
        val details = detailsInput.text.toString().trim()
        captionView.text = buildCaption(service, location, details)

        var saved = 0
        when (mode) {
            0 -> if (saveImage(createBeforeAfter(service, location, photoBitmaps[0], photoBitmaps[1]))) saved++
            1 -> if (saveImage(createSingle(service, location, details, photoBitmaps[0]))) saved++
            2 -> photoBitmaps.forEachIndexed { index, bitmap ->
                if (saveImage(createSingle(service, location, details, bitmap), "Photo_${index + 1}")) saved++
            }
            3 -> if (saveImage(createCollage(service, location, details, photoBitmaps))) saved++
        }
        Toast.makeText(this, if (saved > 0) "$saved branded image(s) saved in Pictures / Kutbi Photo Studio" else "Could not save images", Toast.LENGTH_LONG).show()
    }

    private fun baseCanvas(service: String, location: String): Pair<Bitmap, Canvas> {
        val output = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val navy = Color.rgb(16, 35, 63)
        val gold = Color.rgb(216, 182, 106)
        canvas.drawColor(Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = navy
        canvas.drawRect(0f, 0f, 1080f, 230f, paint)
        paint.color = gold
        canvas.drawRect(0f, 220f, 1080f, 230f, paint)
        paint.color = Color.WHITE
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 62f
        canvas.drawText("KUTBI", 540f, 95f, paint)
        paint.textSize = 30f
        canvas.drawText("ALUMINIUM • GLASS • HARDWARE", 540f, 150f, paint)
        paint.textSize = 27f
        canvas.drawText(service.uppercase().take(44), 540f, 198f, paint)
        paint.color = navy
        paint.textSize = 32f
        canvas.drawText(location.take(48), 540f, 1190f, paint)
        paint.color = Color.DKGRAY
        paint.textSize = 24f
        canvas.drawText("Professional window & door solutions", 540f, 1240f, paint)
        paint.color = navy
        paint.textSize = 24f
        canvas.drawText("Call / WhatsApp: 9979204616", 540f, 1300f, paint)
        return Pair(output, canvas)
    }

    private fun createSingle(service: String, location: String, details: String, photo: Bitmap): Bitmap {
        val (output, canvas) = baseCanvas(service, location)
        drawCropped(canvas, photo, 40f, 270f, 1000f, 850f)
        if (details.isNotBlank()) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY; textSize = 22f; textAlign = Paint.Align.CENTER
            }
            canvas.drawText(details.take(75), 540f, 1155f, p)
        }
        return output
    }

    private fun createBeforeAfter(service: String, location: String, before: Bitmap, after: Bitmap): Bitmap {
        val (output, canvas) = baseCanvas(service, location)
        drawCropped(canvas, before, 40f, 280f, 490f, 800f)
        drawCropped(canvas, after, 550f, 280f, 490f, 800f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 30f; textAlign = Paint.Align.CENTER }
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(16, 35, 63) }
        canvas.drawRoundRect(RectF(40f, 1085f, 530f, 1140f), 14f, 14f, bg)
        canvas.drawRoundRect(RectF(550f, 1085f, 1040f, 1140f), 14f, 14f, bg)
        canvas.drawText("BEFORE", 285f, 1123f, p)
        canvas.drawText("AFTER", 795f, 1123f, p)
        return output
    }

    private fun createCollage(service: String, location: String, details: String, photos: List<Bitmap>): Bitmap {
        val (output, canvas) = baseCanvas(service, location)
        val count = photos.size.coerceAtMost(6)
        val cols = if (count <= 2) 2 else 2
        val rows = (count + cols - 1) / cols
        val gap = 14f
        val left = 40f
        val top = 270f
        val totalW = 1000f
        val totalH = 850f
        val cellW = (totalW - gap * (cols - 1)) / cols
        val cellH = (totalH - gap * (rows - 1)) / rows
        for (i in 0 until count) {
            val col = i % cols
            val row = i / cols
            val x = left + col * (cellW + gap)
            val y = top + row * (cellH + gap)
            drawCropped(canvas, photos[i], x, y, cellW, cellH)
        }
        if (details.isNotBlank()) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 22f; textAlign = Paint.Align.CENTER }
            canvas.drawText(details.take(75), 540f, 1155f, p)
        }
        return output
    }

    private fun saveImage(bitmap: Bitmap, suffix: String = ""): Boolean {
        val name = "Kutbi_Project_${System.currentTimeMillis()}_$suffix.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Kutbi Photo Studio")
        }
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            contentResolver.openOutputStream(uri)?.use { stream: OutputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
            } ?: false
        } catch (_: Exception) { false }
    }

    private fun drawCropped(canvas: Canvas, bitmap: Bitmap, x: Float, y: Float, w: Float, h: Float) {
        val srcRatio = bitmap.width.toFloat() / bitmap.height
        val dstRatio = w / h
        val src = if (srcRatio > dstRatio) {
            val cropW = (bitmap.height * dstRatio).toInt()
            val left = (bitmap.width - cropW) / 2
            Rect(left, 0, left + cropW, bitmap.height)
        } else {
            val cropH = (bitmap.width / dstRatio).toInt()
            val top = (bitmap.height - cropH) / 2
            Rect(0, top, bitmap.width, top + cropH)
        }
        canvas.drawBitmap(bitmap, src, RectF(x, y, x + w, y + h), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    private fun buildCaption(service: String, location: String, details: String): String {
        val extra = if (details.isBlank()) "" else " $details"
        return "Kutbi Aluminium Glass & Hardware successfully completed $service at $location, Bengaluru.$extra " +
            "For aluminium and uPVC window and door repair, sliding door and window solutions, roller and lock replacement, " +
            "broken glass replacement and mosquito mesh services, contact Kutbi. Call or WhatsApp 9979204616."
    }
}
