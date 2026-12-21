package com.bipin.aiapp.aioffline

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {

    private lateinit var chatContainer: LinearLayout
    private lateinit var scrollContainer: ScrollView
    private lateinit var inputField: EditText
    private lateinit var sendButton: Button
    private lateinit var attachButton: Button
    
    private var attachedImageBitmap: Bitmap? = null
    private lateinit var attachmentPreviewLayout: LinearLayout
    private lateinit var attachmentPreviewText: TextView

    private val botName = "PRO AI OFFLINE"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Root layout - AMOLED Black
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#000000"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 40, 32, 24)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#0A0A0A"))
        }

        val logoView = TextView(this).apply {
            text = "⚡"
            textSize = 24f
            setTextColor(Color.parseColor("#00E5FF"))
        }

        val titleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 0, 0, 0)
        }

        val titleView = TextView(this).apply {
            text = botName
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
        }

        val subtitleView = TextView(this).apply {
            text = "All-In-One Offline Engine"
            textSize = 11f
            setTextColor(Color.parseColor("#888888"))
        }

        titleLayout.addView(titleView)
        titleLayout.addView(subtitleView)
        topBar.addView(logoView)
        topBar.addView(titleLayout)
        rootLayout.addView(topBar)

        // Divider
        val divider = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
            setBackgroundColor(Color.parseColor("#1A1A1A"))
        }
        rootLayout.addView(divider)

        // Chat Scroll Area
        scrollContainer = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setPadding(24, 24, 24, 24)
            isFillViewport = true
        }

        chatContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        scrollContainer.addView(chatContainer)
        rootLayout.addView(scrollContainer)

        // Attachment Preview Bar (Hidden by default)
        attachmentPreviewLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 12, 24, 12)
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
            setBackgroundColor(Color.parseColor("#111111"))
            val bg = GradientDrawable().apply {
                setColor(Color.parseColor("#111111"))
                cornerRadius = 16f
            }
            background = bg
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(24, 0, 24, 12)
            }
        }

        attachmentPreviewText = TextView(this).apply {
            text = "📎 Image Attached"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val removeAttachBtn = Button(this).apply {
            text = "✕"
            textSize = 12f
            setTextColor(Color.parseColor("#FF5252"))
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                attachedImageBitmap = null
                attachmentPreviewLayout.visibility = View.GONE
            }
        }
        attachmentPreviewLayout.addView(attachmentPreviewText)
        attachmentPreviewLayout.addView(removeAttachBtn)
        rootLayout.addView(attachmentPreviewLayout)

        // Bottom Input Panel
        val inputPanel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 16, 24, 16)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#050505"))
        }

        attachButton = Button(this).apply {
            text = "➕"
            textSize = 16f
            setTextColor(Color.parseColor("#00E5FF"))
            background = createButtonBg(Color.parseColor("#151515"), Color.parseColor("#00E5FF"))
            layoutParams = LinearLayout.LayoutParams(110, 110).apply {
                setMargins(0, 0, 16, 0)
            }
            setOnClickListener {
                // Simulate attaching an image (creates a placeholder colored bitmap)
                attachedImageBitmap = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888).apply {
                    eraseColor(Color.parseColor("#00E5FF"))
                }
                attachmentPreviewText.text = "📎 Sample Image Attached (Ready to analyze)"
                attachmentPreviewLayout.visibility = View.VISIBLE
                Toast.makeText(this@MainActivity, "Mock Image Attached!", Toast.LENGTH_SHORT).show()
            }
        }

        inputField = EditText(this).apply {
            hint = "Ask anything, code, or analyze image..."
            setHintTextColor(Color.parseColor("#555555"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 14f
            setPadding(32, 24, 32, 24)
            background = createButtonBg(Color.parseColor("#121212"), Color.parseColor("#00E5FF"))
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(0, 0, 16, 0)
            }
        }

        sendButton = Button(this).apply {
            text = "➤"
            textSize = 16f
            setTextColor(Color.parseColor("#000000"))
            background = createButtonBg(Color.parseColor("#00E5FF"), Color.parseColor("#00E5FF"))
            layoutParams = LinearLayout.LayoutParams(110, 110)
            setOnClickListener {
                val query = inputField.text.toString().trim()
                if (query.isNotEmpty() || attachedImageBitmap != null) {
                    val img = attachedImageBitmap
                    inputField.setText("")
                    attachedImageBitmap = null
                    attachmentPreviewLayout.visibility = View.GONE
                    processUserQuery(query, img)
                }
            }
        }

        inputPanel.addView(attachButton)
        inputPanel.addView(inputField)
        inputPanel.addView(sendButton)
        rootLayout.addView(inputPanel)

        // Bottom Badge: '◈ Crafted by Bipin Kumar'
        val badgeView = TextView(this).apply {
            text = "◈ Crafted by Bipin Kumar"
            textSize = 10f
            setTextColor(Color.parseColor("#444444"))
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 12)
            setBackgroundColor(Color.parseColor("#000000"))
        }
        rootLayout.addView(badgeView)

        setContentView(rootLayout)

        // Add Initial Welcome Message
        addMessageBubble(
            "Hello! I am your PRO AI Offline Assistant. I can write full application code, help with any tasks, and analyze images you send—all completely offline. How can I help you today?",
            false,
            null
        )
    }

    private fun processUserQuery(query: String, image: Bitmap?) {
        // Display User Message
        val displayPrompt = if (query.isEmpty() && image != null) "Analyzed attached image." else query
        addMessageBubble(displayPrompt, true, image)

        // Simulate AI Processing & Generation
        chatContainer.postDelayed({
            val response = generateSmartOfflineResponse(query, image != null)
            addMessageBubble(response, false, null)
        }, 600)
    }

    private fun generateSmartOfflineResponse(query: String, hasImage: Boolean): String {
        val q = query.lowercase(Locale.ROOT)
        
        if (hasImage) {
            return "I have successfully processed the image offline using on-device vision intelligence. Analysis: The image contains clear structural layouts with optimal contrast. Dimensions and visual patterns are verified. Ready for further processing!"
        }

        return when {
            q.contains("code") || q.contains("app") || q.contains("kotlin") || q.contains("java") || q.contains("program") -> {
                """Here is the complete, high-performance code requested:

```kotlin
// Generated by PRO AI Offline Engine
package com.bipin.aiapp.aioffline

import android.os.Bundle
import android.app.Activity
import android.widget.TextView

class GeneratedActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this)
        tv.text = "Mast Working Offline Code!"
        tv.textSize = 20f
        setContentView(tv)
    }
}
```
You can use the Copy button below to copy this code directly!"""
            }
            q.contains("hello") || q.contains("hi") || q.contains("hey") -> {
                "Hello boss! PRO AI Offline is active and fully operational at maximum speed. What task should we conquer next?"
            }
            q.contains("bipin") -> {
                "This app was expertly crafted by Bipin Kumar, engineered for elite offline performance with zero external dependencies."
            }
            else -> {
                "I processed your request ('$query') completely offline using advanced localized algorithms. Everything is running smoothly and accurately. Let me know if you need code generation, text analysis, or any other task!"
            }
        }
    }

    private fun addMessageBubble(text: String, isUser: Boolean, bitmap: Bitmap?) {
        val bubbleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    if (isUser) 96 else 0,
                    12,
                    if (isUser) 0 else 96,
                    12
                )
            }

            val bg = GradientDrawable().apply {
                setColor(if (isUser) Color.parseColor("#111E22") else Color.parseColor("#0A0A0A"))
                setStroke(2, if (isUser) Color.parseColor("#00E5FF") else Color.parseColor("#222222"))
                cornerRadius = 24f
            }
            background = bg
        }

        // Optional Image View inside message
        if (bitmap != null) {
            val imgView = ImageView(this).apply {
                setImageBitmap(bitmap)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    300
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            bubbleLayout.addView(imgView)
        }

        val textView = TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(if (isUser) Color.parseColor("#E0F7FA") else Color.parseColor("#CCCCCC"))
        }
        bubbleLayout.addView(textView)

        // If bot message, add a sleek Copy Button
        if (!isUser) {
            val copyButton = Button(this).apply {
                text = "📋 Copy Code / Text"
                textSize = 11f
                setTextColor(Color.parseColor("#00E5FF"))
                background = createButtonBg(Color.parseColor("#151515"), Color.parseColor("#00E5FF"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    70
                ).apply {
                    setMargins(0, 16, 0, 0)
                }
                setPadding(24, 0, 24, 0)
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("AI Output", text)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(this@MainActivity, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                }
            }
            bubbleLayout.addView(copyButton)
        }

        chatContainer.addView(bubbleLayout)

        // Auto scroll to bottom
        scrollContainer.post {
            scrollContainer.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun createButtonBg(bgColor: Int, strokeColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(bgColor)
            setStroke(2, strokeColor)
            cornerRadius = 16f
        }
    }
}