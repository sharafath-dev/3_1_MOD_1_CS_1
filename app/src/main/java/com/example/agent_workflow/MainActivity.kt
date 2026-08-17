package com.example.agent_workflow

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {

    // ============================================================
    // PUT YOUR GEMINI API KEY HERE
    // ============================================================

    private val GEMINI_API_KEY = ""

    // Gemini model
    private val GEMINI_MODEL = "gemini-3.6-flash"

    private lateinit var input: EditText
    private lateinit var sendButton: Button

    private lateinit var statusText: TextView
    private lateinit var intentText: TextView
    private lateinit var commandText: TextView
    private lateinit var targetText: TextView
    private lateinit var resultText: TextView

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createUI()
    }

    // ============================================================
    // UI
    // ============================================================

    private fun createUI() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(8, 10, 20))
        }

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(25))
        }

        // --------------------------------------------------------
        // TOP AI HEADER
        // --------------------------------------------------------

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(22), dp(20), dp(22))

            background = gradient(
                intArrayOf(
                    Color.rgb(55, 30, 130),
                    Color.rgb(105, 35, 170),
                    Color.rgb(35, 75, 150)
                ),
                28f
            )
        }

        val orb = TextView(this).apply {
            text = "✦"
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)

            background = gradient(
                intArrayOf(
                    Color.rgb(120, 75, 255),
                    Color.rgb(220, 75, 230)
                ),
                100f
            )
        }

        header.addView(
            orb,
            LinearLayout.LayoutParams(
                dp(80),
                dp(80)
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        val title = TextView(this).apply {
            text = "NEXUS AI"
            textSize = 28f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
            setPadding(0, dp(10), 0, 0)
        }

        header.addView(title)

        val online = TextView(this).apply {
            text = "●  ONLINE  •  GEMINI POWERED"
            textSize = 11f
            setTextColor(Color.rgb(150, 255, 210))
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, 0)
        }

        header.addView(online)

        content.addView(header)

        addSpace(content, 18)

        // --------------------------------------------------------
        // USER INPUT TITLE
        // --------------------------------------------------------

        val inputTitle = TextView(this).apply {
            text = "COMMAND"
            textSize = 12f
            setTextColor(Color.rgb(150, 145, 175))
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.15f
        }

        content.addView(inputTitle)

        addSpace(content, 7)

        // --------------------------------------------------------
        // INPUT BOX
        // --------------------------------------------------------

        input = EditText(this).apply {
            hint = "Tell me what you want..."
            textSize = 17f
            gravity = Gravity.TOP
            minHeight = dp(120)

            setPadding(
                dp(16),
                dp(15),
                dp(16),
                dp(15)
            )

            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(115, 112, 135))

            background = gradientStroke(
                Color.rgb(18, 21, 38),
                Color.rgb(80, 70, 125),
                1,
                20f
            )
        }

        content.addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(120)
            )
        )

        addSpace(content, 12)

        // --------------------------------------------------------
        // QUICK COMMANDS
        // --------------------------------------------------------

        val quickTitle = TextView(this).apply {
            text = "TRY SOMETHING"
            textSize = 10f
            setTextColor(Color.rgb(120, 115, 145))
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.12f
        }

        content.addView(quickTitle)

        addSpace(content, 7)

        val quickRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addQuickButton(
            quickRow,
            "Google"
        )

        addQuickButton(
            quickRow,
            "YouTube"
        )

        addQuickButton(
            quickRow,
            "Search"
        )

        content.addView(quickRow)

        addSpace(content, 14)

        // --------------------------------------------------------
        // SEND BUTTON
        // --------------------------------------------------------

        sendButton = Button(this).apply {
            text = "✦  ASK NEXUS"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            isAllCaps = false

            background = gradient(
                intArrayOf(
                    Color.rgb(105, 60, 235),
                    Color.rgb(205, 65, 220)
                ),
                25f
            )
        }

        content.addView(
            sendButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        addSpace(content, 22)

        // --------------------------------------------------------
        // AI PROCESSING
        // --------------------------------------------------------

        val processTitle = TextView(this).apply {
            text = "AI PROCESS"
            textSize = 12f
            setTextColor(Color.rgb(150, 145, 175))
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.15f
        }

        content.addView(processTitle)

        addSpace(content, 8)

        val processCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(17),
                dp(17),
                dp(17),
                dp(17)
            )

            background = gradientStroke(
                Color.rgb(15, 17, 30),
                Color.rgb(55, 50, 80),
                1,
                22f
            )
        }

        // STATUS

        statusText = createInfoText(
            "●  Waiting for your command",
            16f,
            Color.rgb(170, 165, 195)
        )

        processCard.addView(statusText)

        addSpace(processCard, 15)

        // INTENT

        processCard.addView(
            createLabel("INTENT")
        )

        intentText = createInfoText(
            "—",
            17f,
            Color.WHITE
        )

        processCard.addView(intentText)

        addSpace(processCard, 12)

        // COMMAND

        processCard.addView(
            createLabel("COMMAND")
        )

        commandText = createInfoText(
            "—",
            17f,
            Color.rgb(185, 150, 255)
        )

        processCard.addView(commandText)

        addSpace(processCard, 12)

        // TARGET

        processCard.addView(
            createLabel("TARGET")
        )

        targetText = createInfoText(
            "—",
            15f,
            Color.rgb(145, 220, 255)
        )

        processCard.addView(targetText)

        addSpace(processCard, 15)

        // RESULT

        resultText = createInfoText(
            "Ready",
            15f,
            Color.rgb(145, 255, 200)
        )

        resultText.setPadding(
            dp(12),
            dp(12),
            dp(12),
            dp(12)
        )

        resultText.background = gradientStroke(
            Color.rgb(12, 30, 25),
            Color.rgb(45, 100, 80),
            1,
            15f
        )

        processCard.addView(resultText)

        content.addView(processCard)

        scrollView.addView(content)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        // --------------------------------------------------------
        // BUTTON
        // --------------------------------------------------------

        sendButton.setOnClickListener {

            val text = input.text.toString().trim()

            if (text.isEmpty()) {
                input.error = "Tell me what you want"
                return@setOnClickListener
            }

            askGemini(text)
        }
    }

    // ============================================================
    // QUICK BUTTON
    // ============================================================

    private fun addQuickButton(
        parent: LinearLayout,
        text: String
    ) {

        val button = Button(this).apply {
            this.text = text
            textSize = 11f
            setTextColor(Color.rgb(205, 195, 240))
            isAllCaps = false

            background = gradientStroke(
                Color.rgb(18, 20, 34),
                Color.rgb(65, 60, 90),
                1,
                18f
            )

            setOnClickListener {

                input.setText(
                    when (text) {
                        "Google" -> "Take me to Google"
                        "YouTube" -> "Open YouTube"
                        else -> "Search for Android tutorials"
                    }
                )

                input.setSelection(
                    input.text.length
                )
            }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                0,
                dp(43),
                1f
            ).apply {
                leftMargin = dp(3)
                rightMargin = dp(3)
            }
        )
    }

    // ============================================================
    // GEMINI
    // ============================================================

    private fun askGemini(userInput: String) {

        if (
            GEMINI_API_KEY ==
            "PASTE_YOUR_GEMINI_API_KEY_HERE"
        ) {

            resultText.text =
                "⚠  Add your Gemini API key inside MainActivity.kt first."

            return
        }

        setProcessingState()

        executor.execute {

            try {

                val aiResult =
                    callGemini(userInput)

                runOnUiThread {

                    showAIResult(aiResult)
                }

            } catch (e: Exception) {

                runOnUiThread {

                    statusText.text =
                        "●  ERROR"

                    resultText.text =
                        "✕  ${e.message ?: "Gemini request failed"}"

                    resultText.setTextColor(
                        Color.rgb(255, 130, 150)
                    )

                    sendButton.isEnabled = true
                    sendButton.text = "✦  ASK NEXUS"
                }
            }
        }
    }

    // ============================================================
    // GEMINI API REQUEST
    // ============================================================

    private fun callGemini(
        userInput: String
    ): JSONObject {

        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"
        )

        val connection =
            url.openConnection() as HttpURLConnection

        connection.requestMethod = "POST"

        connection.connectTimeout = 30000
        connection.readTimeout = 60000

        connection.doOutput = true

        connection.setRequestProperty(
            "Content-Type",
            "application/json"
        )

        connection.setRequestProperty(
            "x-goog-api-key",
            GEMINI_API_KEY
        )

        val systemPrompt = """
            You are the command interpreter for an Android AI assistant.

            Understand the user's natural language and choose exactly ONE
            supported command.

            SUPPORTED COMMANDS:

            OPEN_URL
            SEARCH_WEB
            GET_TIME
            CALCULATE
            SHOW_MESSAGE

            Rules:

            1. If the user wants to open a website, use OPEN_URL.
            2. If the user wants to search the internet, use SEARCH_WEB.
            3. If the user asks for current time, use GET_TIME.
            4. If the user asks for a mathematical calculation, use CALCULATE.
            5. If the request is conversational or cannot perform an action,
               use SHOW_MESSAGE.
            6. Never invent Android/Kotlin commands.
            7. Never return Markdown.
            8. Return ONLY valid JSON.

            JSON format:

            {
              "intent": "short human readable intent",
              "command": "OPEN_URL | SEARCH_WEB | GET_TIME | CALCULATE | SHOW_MESSAGE",
              "target": "website URL, search query, calculation or empty string",
              "message": "short explanation for the user"
            }

            Examples:

            User:
            Take me to Google

            JSON:
            {
              "intent": "Open website",
              "command": "OPEN_URL",
              "target": "https://www.google.com",
              "message": "Opening Google"
            }

            User:
            Search Android Studio tutorials

            JSON:
            {
              "intent": "Web search",
              "command": "SEARCH_WEB",
              "target": "Android Studio tutorials",
              "message": "Searching for Android Studio tutorials"
            }

            User:
            What is 25 + 30?

            JSON:
            {
              "intent": "Calculate expression",
              "command": "CALCULATE",
              "target": "25 + 30",
              "message": "Calculating the answer"
            }

            USER REQUEST:
            $userInput
        """.trimIndent()

        val request = JSONObject()

        val contents = JSONArray()

        val content = JSONObject()

        val parts = JSONArray()

        parts.put(
            JSONObject().apply {
                put(
                    "text",
                    systemPrompt
                )
            }
        )

        content.put(
            "parts",
            parts
        )

        contents.put(content)

        request.put(
            "contents",
            contents
        )

        // Structured JSON response

        val generationConfig = JSONObject()

        generationConfig.put(
            "responseMimeType",
            "application/json"
        )

        val schema = JSONObject()

        schema.put(
            "type",
            "OBJECT"
        )

        val properties = JSONObject()

        properties.put(
            "intent",
            JSONObject().apply {
                put("type", "STRING")
            }
        )

        properties.put(
            "command",
            JSONObject().apply {
                put("type", "STRING")
                put(
                    "enum",
                    JSONArray().apply {
                        put("OPEN_URL")
                        put("SEARCH_WEB")
                        put("GET_TIME")
                        put("CALCULATE")
                        put("SHOW_MESSAGE")
                    }
                )
            }
        )

        properties.put(
            "target",
            JSONObject().apply {
                put("type", "STRING")
            }
        )

        properties.put(
            "message",
            JSONObject().apply {
                put("type", "STRING")
            }
        )

        schema.put(
            "properties",
            properties
        )

        schema.put(
            "required",
            JSONArray().apply {
                put("intent")
                put("command")
                put("target")
                put("message")
            }
        )

        generationConfig.put(
            "responseSchema",
            schema
        )

        request.put(
            "generationConfig",
            generationConfig
        )

        connection.outputStream.use { output ->

            output.write(
                request.toString()
                    .toByteArray(Charsets.UTF_8)
            )
        }

        val responseCode =
            connection.responseCode

        val stream =
            if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

        val response =
            stream.bufferedReader().use {
                it.readText()
            }

        connection.disconnect()

        if (responseCode !in 200..299) {

            throw Exception(
                "Gemini API $responseCode\n$response"
            )
        }

        val root =
            JSONObject(response)

        val candidates =
            root.getJSONArray("candidates")

        val firstCandidate =
            candidates.getJSONObject(0)

        val responseContent =
            firstCandidate
                .getJSONObject("content")

        val responseParts =
            responseContent
                .getJSONArray("parts")

        val jsonText =
            responseParts
                .getJSONObject(0)
                .getString("text")

        return JSONObject(jsonText)
    }

    // ============================================================
    // PROCESS AI RESULT
    // ============================================================

    private fun showAIResult(
        ai: JSONObject
    ) {

        val intent =
            ai.optString(
                "intent",
                "Unknown intent"
            )

        val command =
            ai.optString(
                "command",
                "SHOW_MESSAGE"
            )

        val target =
            ai.optString(
                "target",
                ""
            )

        val message =
            ai.optString(
                "message",
                "Done"
            )

        statusText.text =
            "●  AI DECISION READY"

        statusText.setTextColor(
            Color.rgb(150, 255, 210)
        )

        intentText.text =
            intent

        commandText.text =
            command

        targetText.text =
            if (target.isEmpty()) {
                "No target"
            } else {
                target
            }

        resultText.text =
            "⚡  $message"

        resultText.setTextColor(
            Color.rgb(145, 255, 200)
        )

        sendButton.isEnabled = true
        sendButton.text = "✦  ASK NEXUS"

        animateCard()

        // Execute action

        executeAction(
            command,
            target,
            message
        )
    }

    // ============================================================
    // EXECUTE SAFE ACTION
    // ============================================================

    private fun executeAction(
        command: String,
        target: String,
        message: String
    ) {

        when (command) {

            "OPEN_URL" -> {

                if (isSafeUrl(target)) {

                    try {

                        val browserIntent =
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(target)
                            )

                        startActivity(browserIntent)

                        resultText.text =
                            "✓  $message"

                    } catch (e: Exception) {

                        resultText.text =
                            "✕  Could not open website"
                    }

                } else {

                    resultText.text =
                        "✕  Unsafe or invalid URL"
                }
            }

            "SEARCH_WEB" -> {

                val searchUrl =
                    "https://www.google.com/search?q=" +
                            Uri.encode(target)

                try {

                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(searchUrl)
                        )
                    )

                    resultText.text =
                        "✓  Searching for \"$target\""

                } catch (e: Exception) {

                    resultText.text =
                        "✕  Could not open search"
                }
            }

            "GET_TIME" -> {

                val time =
                    SimpleDateFormat(
                        "hh:mm:ss a",
                        Locale.getDefault()
                    ).format(Date())

                resultText.text =
                    "✓  Current time: $time"
            }

            "CALCULATE" -> {

                val answer =
                    calculate(target)

                if (answer != null) {

                    resultText.text =
                        "✓  $target = $answer"

                } else {

                    resultText.text =
                        "✕  I couldn't calculate that expression"
                }
            }

            "SHOW_MESSAGE" -> {

                resultText.text =
                    "✓  $message"
            }

            else -> {

                resultText.text =
                    "✕  Unsupported command"
            }
        }
    }

    // ============================================================
    // URL SECURITY
    // ============================================================

    private fun isSafeUrl(
        url: String
    ): Boolean {

        return try {

            val uri = Uri.parse(url)

            val scheme =
                uri.scheme?.lowercase()

            scheme == "https" &&
                    !uri.host.isNullOrEmpty()

        } catch (e: Exception) {

            false
        }
    }

    // ============================================================
    // CALCULATOR
    // ============================================================

    private fun calculate(
        expression: String
    ): Double? {

        return try {

            val clean =
                expression
                    .replace(" ", "")

            when {

                clean.contains("+") -> {

                    val parts =
                        clean.split("+")

                    parts[0].toDouble() +
                            parts[1].toDouble()
                }

                clean.contains("-") -> {

                    val parts =
                        clean.split("-")

                    parts[0].toDouble() -
                            parts[1].toDouble()
                }

                clean.contains("*") -> {

                    val parts =
                        clean.split("*")

                    parts[0].toDouble() *
                            parts[1].toDouble()
                }

                clean.contains("/") -> {

                    val parts =
                        clean.split("/")

                    parts[0].toDouble() /
                            parts[1].toDouble()
                }

                else -> null
            }

        } catch (e: Exception) {

            null
        }
    }

    // ============================================================
    // PROCESSING STATE
    // ============================================================

    private fun setProcessingState() {

        sendButton.isEnabled = false
        sendButton.text = "✦  THINKING..."

        statusText.text =
            "●  GEMINI IS UNDERSTANDING..."

        statusText.setTextColor(
            Color.rgb(200, 160, 255)
        )

        intentText.text =
            "Analyzing your request..."

        commandText.text =
            "Waiting for AI decision..."

        targetText.text =
            "—"

        resultText.text =
            "✦  AI is deciding what action to perform..."

        resultText.setTextColor(
            Color.rgb(200, 170, 255)
        )

        animateCard()
    }

    // ============================================================
    // ANIMATION
    // ============================================================

    private fun animateCard() {

        val animation =
            AlphaAnimation(
                0.55f,
                1.0f
            )

        animation.duration = 450

        resultText.startAnimation(animation)
    }

    // ============================================================
    // UI HELPERS
    // ============================================================

    private fun createLabel(
        text: String
    ): TextView {

        return TextView(this).apply {
            this.text = text
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(
                Color.rgb(110, 105, 135)
            )
            letterSpacing = 0.14f
        }
    }

    private fun createInfoText(
        text: String,
        size: Float,
        color: Int
    ): TextView {

        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            setTypeface(null, Typeface.BOLD)
        }
    }

    private fun gradient(
        colors: IntArray,
        radius: Float
    ): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            colors
        ).apply {
            cornerRadius = radius
        }
    }

    private fun gradientStroke(
        fill: Int,
        stroke: Int,
        width: Int,
        radius: Float
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(fill)
            setStroke(width, stroke)
            cornerRadius = radius
        }
    }

    private fun addSpace(
        parent: LinearLayout,
        height: Int
    ) {

        parent.addView(
            View(this),
            LinearLayout.LayoutParams(
                1,
                dp(height)
            )
        )
    }

    private fun dp(
        value: Int
    ): Int {

        return (
                value *
                        resources.displayMetrics.density
                ).toInt()
    }

    override fun onDestroy() {

        executor.shutdown()

        super.onDestroy()
    }
}