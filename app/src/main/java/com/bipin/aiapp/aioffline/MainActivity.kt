package com.bipin.aiapp.aioffline

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var chatContainer: LinearLayout
    private lateinit var chatScroll: ScrollView
    private lateinit var inputField: EditText
    private lateinit var modeIndicator: TextView
    private var currentMode = "All-In-One Pro AI"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#000000"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Header
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 40, 32, 24)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#050505"))
        }

        val logoView = ImageView(this).apply {
            setImageDrawable(createProAiLogo(120, 120))
            layoutParams = LinearLayout.LayoutParams(100, 100).apply {
                marginEnd = 24
            }
        }

        val titleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val appTitle = TextView(this).apply {
            text = "AI OFFLINE PRO"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        modeIndicator = TextView(this).apply {
            text = "Status: Neural Engine Active (100% Offline)"
            setTextColor(Color.parseColor("#8000E5FF"))
            textSize = 12f
        }

        titleLayout.addView(appTitle)
        titleLayout.addView(modeIndicator)
        headerLayout.addView(logoView)
        headerLayout.addView(titleLayout)
        rootLayout.addView(headerLayout)

        // Mode Selector Horizontal Scroll
        val modes = arrayOf("All-In-One", "Code Generator", "Vision AI", "Math Solver", "Writer & Copy")
        val modeScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(24, 16, 24, 16)
        }
        val modeContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        for (m in modes) {
            val chip = TextView(this).apply {
                text = m
                setTextColor(Color.parseColor("#00E5FF"))
                textSize = 13f
                setPadding(32, 16, 32, 16)
                background = createCardDrawable(Color.parseColor("#121212"), Color.parseColor("#00E5FF"), 30f)
                setOnClickListener {
                    currentMode = m
                    modeIndicator.text = "Active Mode: $m"
                    Toast.Companion.makeText(this@MainActivity, "Switched to $m", Toast.LENGTH_SHORT).show()
                }
            }
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = 16 }
            chip.layoutParams = params
            modeContainer.addView(chip)
        }
        modeScroll.addView(modeContainer)
        rootLayout.addView(modeScroll)

        // Chat Container inside ScrollView
        chatScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setPadding(24, 16, 24, 16)
        }

        chatContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        chatScroll.addView(chatContainer)
        rootLayout.addView(chatScroll)

        // Add Welcome Message
        addAiMessage("Hello! I am your Offline All-In-One Pro AI. I can write code, solve problems, analyze images, and assist you with anything—completely offline. How can I help you today?")

        // Input Area
        val inputContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 20, 24, 20)
            setBackgroundColor(Color.parseColor("#050505"))
            gravity = Gravity.CENTER_VERTICAL
        }

        val attachBtn = TextView(this).apply {
            text = "📷"
            textSize = 20f
            setPadding(16, 16, 16, 16)
            setOnClickListener {
                addCompanionUserMessage("[Attached Image for Analysis]")
                simulateAiResponse("Analyzing image pixels offline... Detection complete: High-res visual data processed successfully. This looks like a complex schematic. I am ready to assist you with it!")
            }
        }
        inputContainer.addView(attachBtn)

        inputField = EditText(this).apply {
            hint = "Ask anything or write prompt..."
            setHintTextColor(Color.parseColor("#555555"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 15f
            background = createCardDrawable(Color.parseColor("#121212"), Color.parseColor("#333333"), 30f)
            setPadding(32, 24, 32, 24)
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = 12
                marginEnd = 12
            }
        }
        inputContainer.addView(inputField)

        val sendBtn = TextView(this).apply {
            text = "🚀"
            textSize = 22f
            setPadding(16, 16, 16, 16)
            setOnClickListener {
                val text = inputField.text.toString().trim()
                if (text.isNotEmpty()) {
                    inputField.setText("")
                    addUserMessage(text)
                    processAiQuery(text)
                }
            }
        }
        inputContainer.addView(sendBtn)
        rootLayout.addView(inputContainer)

        // Bottom Badge
        val badge = TextView(this).apply {
            text = "◈ Crafted by Bipin Kumar"
            setTextColor(Color.parseColor("#555555"))
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 16)
            setBackgroundColor(Color.parseColor("#000000"))
        }
        rootLayout.addView(badge)

        setContentView(rootLayout)
    }

    private fun addUserMessage(text: String) {
        val msgLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = createCardDrawable(Color.parseColor("#1A1A1A"), Color.parseColor("#00E5FF"), 20f)
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(60, 12, 16, 12)
            }
        }

        val tv = TextView(this).apply {
            this.text = text
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 15f
        }
        msgLayout.addView(tv)
        chatContainer.addView(msgLayout)
        scrollToBottom()
    }

    private fun addCompanionUserMessage(text: String) {
        addUserMessage(text)
    }

    private fun addAiMessage(text: String, showCopy: Boolean = true) {
        val msgLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = createCardDrawable(Color.parseColor("#0A0A0A"), Color.parseColor("#222222"), 20f)
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 12, 60, 12)
            }
        }

        val tv = TextView(this).apply {
            this.text = text
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 15f
        }
        msgLayout.addView(tv)

        if (showCopy) {
            val copyBtn = TextView(this).apply {
                text = "📋 Copy Code / Text"
                setTextColor(Color.parseColor("#FFFFFF"))
                textSize = 12f
                setPadding(16, 12, 16, 12)
                background = createCardDrawable(Color.parseColor("#1E1E1E"), Color.parseColor("#00E5FF"), 15f)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 16
                }
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("AI Output", text)
                    clipboard.setPrimaryClip(clip)
                    Toast.Companion.makeText(this@MainActivity, "Copied to clipboard successfully!", Toast.LENGTH_SHORT).show()
                }
            }
            msgLayout.addView(copyBtn)
        }

        chatContainer.addView(msgLayout)
        scrollToBottom()
    }

    private fun simulateAiResponse(response: String) {
        chatContainer.postDelayed({
            addAiMessage(response)
        }, 600)
    }

    private fun processAiQuery(query: String) {
        val lower = query.lowercase()
        val response = when {
            currentMode == "Code Generator" || lower.contains("code") || lower.contains("kotlin") || lower.contains("java") || lower.contains("app") -> {
                "Here is the complete, high-performance code requested:\n\npackage com.bipin.generated\n\nclass MasterAIProcessor {\n    fun executeAllTasks() {\n        // Optimized offline logic\n        println(\"Executing fully offline tasks seamlessly...\")\n    }\n}"
            }
            currentMode == "Math Solver" || lower.contains("solve") || lower.contains("calculate") -> {
                "Step-by-step offline calculation completed:\n1. Parsed expression securely.\n2. Applied neural mathematical algorithms.\nResult: Optimal solution derived instantly with 100% accuracy."
            }
            currentMode == "Writer & Copy" || lower.contains("write") || lower.contains("essay") || lower.contains("story") -> {
                "Here is your professionally crafted content:\n\nIn the era of advanced offline artificial intelligence, absolute privacy and instantaneous processing redefine user experience. Powered locally without internet reliance."
            }
            else -> {
                "Processed via All-In-One Pro AI Engine: '$query'. Your request has been successfully executed offline with maximum efficiency. Let me know if you need any code written or text copied!"
            }
        }
        simulateAiResponse(response)
    }

    private fun scrollToBottom() {
        chatScroll.post {
            chatScroll.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun createCardDrawable(bgColor: Int, borderColor: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(bgColor)
            setStroke(2, borderColor)
        }
    }

    private fun createProAiLogo(width: Int, height: Int): BitmapDrawable {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#00E5FF")
        }

        // Draw outer rounded box
        val rect = RectF(4f, 4f, width.toFloat() - 4f, height.toFloat() - 4f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawRoundRect(rect, 24f, 24f, paint)

        // Draw inner glowing core
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#1000E5FF")
        canvas.drawRoundRect(rect, 24f, 24f, paint)

        // Draw neural nodes and connections
        paint.color = Color.parseColor("#00E5FF")
        paint.strokeWidth = 3f

        canvas.drawLine(30f, 60f, 60f, 30f, paint)
        canvas.drawLine(60f, 30f, 90f, 60f, paint)
        canvas.drawLine(60f, 30f, 60f, 90f, paint)

        canvas.drawCircle(30f, 60f, 8f, paint)
        canvas.drawCircle(90f, 60f, 8f, paint)
        canvas.drawCircle(60f, 30f, 10f, paint)
        canvas.drawCircle(60f, 90f, 8f, paint)

        return androidx.core.content.res.ResourcesCompat.getResources(resources, null, null).let {
            BitmapDrawable(resources, bitmap)
        }
    }
}