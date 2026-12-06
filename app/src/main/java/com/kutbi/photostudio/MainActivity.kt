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
    private var beforeBitmap: Bitmap? = null
    private var afterBitmap: Bitmap? = null
    private lateinit var beforePreview: ImageView
    private lateinit var afterPreview: ImageView
    private lateinit var serviceSpinner: Spinner
    private lateinit var locationInput: EditText
    private lateinit var detailsInput: EditText
    private lateinit var captionView: TextView
    private var pickingBefore = true

    private val services = listOf(
        "Aluminium window repair",
        "uPVC window repair",
        "Sliding door repair",
        "Sliding window roller / wheel replacement",
        "Window lock replacement",
        "Broken glass replacement",
        "Mosquito mesh replacement",
        "Aluminium / uPVC installation",
        "Pigeon net installation",
        "Other service"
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
            text = "Create professional before-and-after project images"
            textSize = 15f
            setTextColor(navy)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(10))
        }
        page.addView(intro)

        val photoRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        beforePreview = photoPreview("BEFORE")
        afterPreview = photoPreview("AFTER")
        photoRow.addView(beforePreview, LinearLayout.LayoutParams(0, dp(150), 1f).apply { marginEnd = dp(6) })
        photoRow.addView(afterPreview, LinearLayout.LayoutParams(0, dp(150), 1f).apply { marginStart = dp(6) })
        page.addView(photoRow)

        val beforeButton = actionButton("Choose BEFORE photo", navy)
        beforeButton.setOnClickListener { pickingBefore = true; choosePhoto() }
        page.addView(beforeButton, matchWrap())

        val afterButton = actionButton("Choose AFTER photo", navy)
        afterButton.setOnClickListener { pickingBefore = false; choosePhoto() }
        page.addView(afterButton, matchWrap())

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
            hint = "Extra details (optional)"
            textSize = 15f
            minLines = 2
            gravity = Gravity.TOP
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.WHITE)
        }
        page.addView(detailsInput, LinearLayout.LayoutParams(-1, dp(82)).apply { topMargin = dp(10) })

        val createButton = actionButton("CREATE KUTBI BEFORE / AFTER IMAGE", gold).apply {
            setTextColor(navy)
            setOnClickListener { createGraphic() }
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
            text = "Your photos stay on your phone. Nothing is uploaded automatically."
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(4))
        }
        page.addView(saveNote)
        setContentView(scroll)
    }

    private fun photoPreview(label: String): ImageView = ImageView(this).apply {
        setBackgroundColor(Color.rgb(225, 229, 235))
        scaleType = ImageView.ScaleType.CENTER_CROP
        contentDescription = label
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

    private fun choosePhoto() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
        startActivityForResult(Intent.createChooser(intent, "Choose project photo"), if (pickingBefore) 101 else 102)
    }

    @Deprecated("Using the platform activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data?.data == null) return
        val bitmap = loadBitmap(data.data!!) ?: run {
            Toast.makeText(this, "Could not open this photo", Toast.LENGTH_SHORT).show()
            return
        }
        if (requestCode == 101) {
            beforeBitmap = bitmap
            beforePreview.setImageBitmap(bitmap)
        } else if (requestCode == 102) {
            afterBitmap = bitmap
            afterPreview.setImageBitmap(bitmap)
        }
    }

    private fun loadBitmap(uri: Uri): Bitmap? = try {
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    } catch (_: Exception) { null }

    private fun createGraphic() {
        val before = beforeBitmap
        val after = afterBitmap
        if (before == null || after == null) {
            Toast.makeText(this, "Please choose both BEFORE and AFTER photos", Toast.LENGTH_LONG).show()
            return
        }
        val location = locationInput.text.toString().trim().ifBlank { "Bengaluru" }
        val service = serviceSpinner.selectedItem.toString()
        val details = detailsInput.text.toString().trim()
        captionView.text = buildCaption(service, location, details)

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
        paint.textSize = 62f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("KUTBI", 540f, 95f, paint)
        paint.textSize = 32f
        canvas.drawText("ALUMINIUM • GLASS • HARDWARE", 540f, 155f, paint)
        paint.textSize = 29f
        canvas.drawText(service.uppercase().take(42), 540f, 198f, paint)
        drawCropped(canvas, before, 40f, 280f, 500f, 690f)
        drawCropped(canvas, after, 540f, 280f, 500f, 690f)
        paint.color = navy
        canvas.drawRoundRect(RectF(40f, 1000f, 520f, 1060f), 16f, 16f, paint)
        canvas.drawRoundRect(RectF(560f, 1000f, 1040f, 1060f), 16f, 16f, paint)
        paint.color = Color.WHITE
        paint.textSize = 30f
        canvas.drawText("BEFORE", 280f, 1040f, paint)
        canvas.drawText("AFTER", 800f, 1040f, paint)
        paint.color = navy
        paint.textSize = 34f
        canvas.drawText(location.take(42), 540f, 1145f, paint)
        paint.color = Color.DKGRAY
        paint.textSize = 24f
        canvas.drawText("Professional window & door solutions", 540f, 1200f, paint)
        paint.color = navy
        paint.textSize = 23f
        canvas.drawText("Call / WhatsApp: 9979204616", 540f, 1270f, paint)

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "Kutbi_Project_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Kutbi Photo Studio")
        }
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            Toast.makeText(this, "Could not save image", Toast.LENGTH_LONG).show()
            return
        }
        try {
            contentResolver.openOutputStream(uri)?.use { stream: OutputStream ->
                output.compress(Bitmap.CompressFormat.JPEG, 92, stream)
            }
            Toast.makeText(this, "Image saved in Pictures / Kutbi Photo Studio", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Could not save image", Toast.LENGTH_LONG).show()
        }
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
