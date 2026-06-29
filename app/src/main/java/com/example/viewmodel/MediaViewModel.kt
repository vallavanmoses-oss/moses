package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.GeminiContent
import com.example.api.GeminiPart
import com.example.api.GeminiRequest
import com.example.api.RetrofitClient
import com.example.data.AppDatabase
import com.example.data.DesignEntity
import com.example.data.DesignRepository
import com.example.model.CanvasLayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.UUID

class MediaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DesignRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DesignRepository(database.designDao())
    }

    // Saved Designs from local Room Database
    val savedDesigns: StateFlow<List<DesignEntity>> = repository.allDesigns
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Canvas Editor State
    private val _editorDesignId = MutableStateFlow<Long?>(null)
    val editorDesignId: StateFlow<Long?> = _editorDesignId.asStateFlow()

    private val _canvasTitle = MutableStateFlow("New Media Design")
    val canvasTitle: StateFlow<String> = _canvasTitle.asStateFlow()

    private val _aspectRatio = MutableStateFlow("16_9") // "16_9", "1_1", "3_4"
    val aspectRatio: StateFlow<String> = _aspectRatio.asStateFlow()

    private val _backgroundType = MutableStateFlow("GRADIENT_SERENE")
    val backgroundType: StateFlow<String> = _backgroundType.asStateFlow()

    private val _backgroundColorHex = MutableStateFlow("#1A1A24")
    val backgroundColorHex: StateFlow<String> = _backgroundColorHex.asStateFlow()

    private val _layers = MutableStateFlow<List<CanvasLayer>>(emptyList())
    val layers: StateFlow<List<CanvasLayer>> = _layers.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>(null)
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    // Gemini API State
    private val _isGeneratingGemini = MutableStateFlow(false)
    val isGeneratingGemini: StateFlow<Boolean> = _isGeneratingGemini.asStateFlow()

    private val _geminiResult = MutableStateFlow<GeminiSermonSuggestion?>(null)
    val geminiResult: StateFlow<GeminiSermonSuggestion?> = _geminiResult.asStateFlow()

    private val _geminiError = MutableStateFlow<String?>(null)
    val geminiError: StateFlow<String?> = _geminiError.asStateFlow()

    // Create a new design from scratch or template
    fun createDesign(
        title: String,
        aspectRatio: String,
        backgroundType: String,
        colorHex: String = "#1A1A24",
        initialLayers: List<CanvasLayer> = emptyList()
    ) {
        viewModelScope.launch {
            _editorDesignId.value = null
            _canvasTitle.value = title
            _aspectRatio.value = aspectRatio
            _backgroundType.value = backgroundType
            _backgroundColorHex.value = colorHex
            _layers.value = initialLayers
            _selectedLayerId.value = null
            _geminiResult.value = null
            _geminiError.value = null
        }
    }

    // Load an existing design from database
    fun loadDesign(designId: Long) {
        viewModelScope.launch {
            val design = withContext(Dispatchers.IO) {
                repository.getDesignById(designId)
            }
            if (design != null) {
                _editorDesignId.value = design.id
                _canvasTitle.value = design.title
                _aspectRatio.value = design.aspectRatio
                _backgroundType.value = design.backgroundType
                _backgroundColorHex.value = design.backgroundColorHex
                _layers.value = CanvasLayer.listFromJsonString(design.layersJson)
                _selectedLayerId.value = null
                _geminiResult.value = null
                _geminiError.value = null
            }
        }
    }

    // Save current editor state to database
    fun saveCurrentDesign(onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val entity = DesignEntity(
                id = _editorDesignId.value ?: 0,
                title = _canvasTitle.value,
                aspectRatio = _aspectRatio.value,
                backgroundType = _backgroundType.value,
                backgroundColorHex = _backgroundColorHex.value,
                layersJson = CanvasLayer.listToJsonString(_layers.value),
                updatedAt = System.currentTimeMillis()
            )
            val newId = withContext(Dispatchers.IO) {
                repository.insertDesign(entity)
            }
            _editorDesignId.value = newId
            onSaved(newId)
        }
    }

    // Delete a saved design
    fun deleteDesign(designId: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteDesignById(designId)
            }
            if (_editorDesignId.value == designId) {
                _editorDesignId.value = null
            }
        }
    }

    // Canvas Title Edit
    fun updateCanvasTitle(newTitle: String) {
        _canvasTitle.value = newTitle
    }

    // Canvas Aspect Ratio toggle
    fun updateAspectRatio(ratio: String) {
        _aspectRatio.value = ratio
    }

    // Background type edit
    fun updateBackgroundType(bgType: String) {
        _backgroundType.value = bgType
    }

    // Background solid color edit
    fun updateBackgroundColorHex(hex: String) {
        _backgroundColorHex.value = hex
    }

    // Layer Interactions: Drag & Drop
    fun updateLayerPosition(layerId: String, xPercent: Float, yPercent: Float) {
        _layers.value = _layers.value.map { layer ->
            if (layer.id == layerId) {
                layer.copy(
                    xPercent = xPercent.coerceIn(0.01f, 0.99f),
                    yPercent = yPercent.coerceIn(0.01f, 0.99f)
                )
            } else {
                layer
            }
        }
    }

    // Selection management
    fun selectLayer(layerId: String?) {
        _selectedLayerId.value = layerId
    }

    // Layer Properties Editing
    fun updateSelectedLayerText(newContent: String) {
        val currentSelected = _selectedLayerId.value ?: return
        _layers.value = _layers.value.map { layer ->
            if (layer.id == currentSelected) {
                layer.copy(content = newContent)
            } else {
                layer
            }
        }
    }

    fun updateSelectedLayerStyle(
        fontStyle: String? = null,
        fontSizeSp: Float? = null,
        colorArgb: Int? = null,
        alpha: Float? = null,
        alignment: String? = null,
        scale: Float? = null
    ) {
        val currentSelected = _selectedLayerId.value ?: return
        _layers.value = _layers.value.map { layer ->
            if (layer.id == currentSelected) {
                layer.copy(
                    fontStyle = fontStyle ?: layer.fontStyle,
                    fontSizeSp = fontSizeSp ?: layer.fontSizeSp,
                    colorArgb = colorArgb ?: layer.colorArgb,
                    alpha = alpha ?: layer.alpha,
                    alignment = alignment ?: layer.alignment,
                    scale = scale ?: layer.scale
                )
            } else {
                layer
            }
        }
    }

    // Layer CRUD
    fun addNewTextLayer(content: String = "Double tap to edit") {
        val newLayer = CanvasLayer(
            id = UUID.randomUUID().toString(),
            type = "TEXT",
            content = content,
            xPercent = 0.5f,
            yPercent = 0.5f,
            fontSizeSp = 24f,
            colorArgb = Color.White.toArgb(),
            fontStyle = "SERIF"
        )
        _layers.value = _layers.value + newLayer
        _selectedLayerId.value = newLayer.id
    }

    fun addNewShapeLayer(shapeKey: String) {
        val newLayer = CanvasLayer(
            id = UUID.randomUUID().toString(),
            type = "SHAPE",
            content = shapeKey,
            xPercent = 0.5f,
            yPercent = 0.35f,
            fontSizeSp = 40f,
            colorArgb = Color.White.toArgb(),
            alpha = 0.5f,
            scale = 1.0f
        )
        _layers.value = _layers.value + newLayer
        _selectedLayerId.value = newLayer.id
    }

    fun deleteLayer(layerId: String) {
        _layers.value = _layers.value.filter { it.id != layerId }
        if (_selectedLayerId.value == layerId) {
            _selectedLayerId.value = null
        }
    }

    // Direct REST API for Prototyping Gemini 3.5 Flash
    fun generateSermonIdeas(topic: String) {
        if (topic.isBlank()) return
        _isGeneratingGemini.value = true
        _geminiResult.value = null
        _geminiError.value = null

        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("Gemini API Key is not configured in the Secrets panel.")
                }

                val prompt = """
                    You are an inspiring, creative sermon graphic and church social media designer. 
                    Generate high-impact text ideas for a church media poster, banner, or YouTube thumbnail based on this topic/theme: "$topic".
                    
                    Respond strictly in raw JSON format. Do not wrap in markdown tags like ```json or similar. Just return raw, well-formatted JSON with these exact keys:
                    {
                      "title": "A highly punchy, inspiring 2-4 word sermon/event title (e.g. 'Unshakeable Hope')",
                      "subtitle": "A short, engaging event description or tagline (e.g. 'Finding Peace in the Storm')",
                      "bibleVerse": "A matching scripture reference (e.g. 'Romans 15:13')",
                      "scriptureText": "The actual text of that Bible verse",
                      "recommendedBg": "Specify one background type from: 'GRADIENT_SERENE', 'GRADIENT_PRAISE', 'GRADIENT_SACRED', 'GRADIENT_MODERN'"
                    }
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(
                            parts = listOf(GeminiPart(text = prompt))
                        )
                    )
                )

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.service.generateContent(apiKey, request)
                }

                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (rawText != null) {
                    // Clean codeblock markers if any
                    val cleanedJson = rawText
                        .replace("```json", "")
                        .replace("```", "")
                        .trim()

                    val json = JSONObject(cleanedJson)
                    val suggestion = GeminiSermonSuggestion(
                        title = json.optString("title", "Awakened Faith"),
                        subtitle = json.optString("subtitle", "A Journey of Hope"),
                        bibleVerse = json.optString("bibleVerse", "Hebrews 11:1"),
                        scriptureText = json.optString("scriptureText", "Now faith is the assurance of things hoped for, the conviction of things not seen."),
                        recommendedBg = json.optString("recommendedBg", "GRADIENT_SERENE")
                    )
                    _geminiResult.value = suggestion
                } else {
                    _geminiError.value = "Gemini returned an empty response. Please try again."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _geminiError.value = "Failed to connect to Gemini: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isGeneratingGemini.value = false
            }
        }
    }

    fun applyGeminiSuggestion() {
        val suggestion = _geminiResult.value ?: return
        viewModelScope.launch {
            // Update background
            _backgroundType.value = suggestion.recommendedBg

            // Replace layers or build new targeted layers
            val titleLayer = CanvasLayer(
                id = UUID.randomUUID().toString(),
                type = "TEXT",
                content = suggestion.title,
                xPercent = 0.5f,
                yPercent = 0.38f,
                fontSizeSp = 36f,
                colorArgb = Color.White.toArgb(),
                fontStyle = "SERIF",
                alignment = "CENTER"
            )

            val subtitleLayer = CanvasLayer(
                id = UUID.randomUUID().toString(),
                type = "TEXT",
                content = suggestion.subtitle,
                xPercent = 0.5f,
                yPercent = 0.52f,
                fontSizeSp = 18f,
                colorArgb = Color(0xFFE2E2E2).toArgb(),
                fontStyle = "SANS_SERIF",
                alignment = "CENTER"
            )

            val verseTextLayer = CanvasLayer(
                id = UUID.randomUUID().toString(),
                type = "TEXT",
                content = "\"${suggestion.scriptureText}\"",
                xPercent = 0.5f,
                yPercent = 0.72f,
                fontSizeSp = 13f,
                colorArgb = Color(0xFFC0C0C0).toArgb(),
                fontStyle = "MONOSPACE",
                alignment = "CENTER"
            )

            val verseRefLayer = CanvasLayer(
                id = UUID.randomUUID().toString(),
                type = "TEXT",
                content = suggestion.bibleVerse,
                xPercent = 0.5f,
                yPercent = 0.84f,
                fontSizeSp = 12f,
                colorArgb = Color(0xFFFFD700).toArgb(), // gold color
                fontStyle = "SANS_SERIF",
                alignment = "CENTER"
            )

            // Let's add an optional cross icon
            val crossLayer = CanvasLayer(
                id = UUID.randomUUID().toString(),
                type = "SHAPE",
                content = "CROSS",
                xPercent = 0.5f,
                yPercent = 0.18f,
                fontSizeSp = 40f,
                colorArgb = Color(0x66FFFFFF).toArgb(), // semi-transparent white
                alpha = 0.4f
            )

            _layers.value = listOf(crossLayer, titleLayer, subtitleLayer, verseTextLayer, verseRefLayer)
            _selectedLayerId.value = titleLayer.id
            _geminiResult.value = null // reset result once applied
        }
    }

    // Helper to get list of default seed templates
    fun getTemplates(): List<TemplateItem> {
        return listOf(
            TemplateItem(
                name = "Sunday Service Sermon",
                aspectRatio = "16_9",
                bgType = "GRADIENT_SERENE",
                description = "Warm sunrise aesthetic, ideal for YouTube Sermons",
                layers = listOf(
                    CanvasLayer(
                        id = "t1_c",
                        type = "SHAPE",
                        content = "CROSS",
                        xPercent = 0.5f,
                        yPercent = 0.18f,
                        fontSizeSp = 40f,
                        colorArgb = Color(0x66FFFFFF).toArgb(),
                        alpha = 0.4f
                    ),
                    CanvasLayer(
                        id = "t1_1",
                        type = "TEXT",
                        content = "WELCOME TO CHURCH",
                        xPercent = 0.5f,
                        yPercent = 0.32f,
                        fontSizeSp = 14f,
                        colorArgb = Color(0xFFFFD700).toArgb(),
                        fontStyle = "SANS_SERIF"
                    ),
                    CanvasLayer(
                        id = "t1_2",
                        type = "TEXT",
                        content = "Unshakeable Grace",
                        xPercent = 0.5f,
                        yPercent = 0.48f,
                        fontSizeSp = 36f,
                        colorArgb = Color.White.toArgb(),
                        fontStyle = "SERIF"
                    ),
                    CanvasLayer(
                        id = "t1_3",
                        type = "TEXT",
                        content = "SUNDAY AT 10:00 AM | PASTOR JOHN",
                        xPercent = 0.5f,
                        yPercent = 0.68f,
                        fontSizeSp = 11f,
                        colorArgb = Color(0xFFD2D2D2).toArgb(),
                        fontStyle = "SANS_SERIF"
                    )
                )
            ),
            TemplateItem(
                name = "Youth Fellowship",
                aspectRatio = "1_1",
                bgType = "GRADIENT_PRAISE",
                description = "Modern cyan & navy dark theme, ideal for Instagram",
                layers = listOf(
                    CanvasLayer(
                        id = "t2_s",
                        type = "SHAPE",
                        content = "STAR",
                        xPercent = 0.5f,
                        yPercent = 0.22f,
                        fontSizeSp = 45f,
                        colorArgb = Color(0xFF00FFFF).toArgb(),
                        alpha = 0.6f
                    ),
                    CanvasLayer(
                        id = "t2_1",
                        type = "TEXT",
                        content = "YOUTH NIGHT",
                        xPercent = 0.5f,
                        yPercent = 0.40f,
                        fontSizeSp = 15f,
                        colorArgb = Color(0xFF00FFFF).toArgb(),
                        fontStyle = "MONOSPACE"
                    ),
                    CanvasLayer(
                        id = "t2_2",
                        type = "TEXT",
                        content = "AWAKEN THE SOUL",
                        xPercent = 0.5f,
                        yPercent = 0.54f,
                        fontSizeSp = 28f,
                        colorArgb = Color.White.toArgb(),
                        fontStyle = "DISPLAY"
                    ),
                    CanvasLayer(
                        id = "t2_3",
                        type = "TEXT",
                        content = "FRIDAY AT 7:30 PM",
                        xPercent = 0.5f,
                        yPercent = 0.72f,
                        fontSizeSp = 13f,
                        colorArgb = Color(0xFFB0E0E6).toArgb(),
                        fontStyle = "SANS_SERIF"
                    )
                )
            ),
            TemplateItem(
                name = "Scripture Inspiration",
                aspectRatio = "3_4",
                bgType = "GRADIENT_SACRED",
                description = "Warm amber glow with a rustic border, ideal for posters",
                layers = listOf(
                    CanvasLayer(
                        id = "t3_b",
                        type = "SHAPE",
                        content = "BORDER_ELEGANT",
                        xPercent = 0.5f,
                        yPercent = 0.5f,
                        fontSizeSp = 240f,
                        colorArgb = Color(0x33FFD700).toArgb(),
                        alpha = 0.3f,
                        scale = 1.0f
                    ),
                    CanvasLayer(
                        id = "t3_1",
                        type = "TEXT",
                        content = "\"The Lord is my shepherd; I shall not want.\"",
                        xPercent = 0.5f,
                        yPercent = 0.45f,
                        fontSizeSp = 20f,
                        colorArgb = Color(0xFFFFFDD0).toArgb(), // cream
                        fontStyle = "SERIF"
                    ),
                    CanvasLayer(
                        id = "t3_2",
                        type = "TEXT",
                        content = "Psalm 23:1",
                        xPercent = 0.5f,
                        yPercent = 0.62f,
                        fontSizeSp = 14f,
                        colorArgb = Color(0xFFFFD700).toArgb(),
                        fontStyle = "SANS_SERIF"
                    )
                )
            ),
            TemplateItem(
                name = "Worship Concert Banner",
                aspectRatio = "16_9",
                bgType = "GRADIENT_MODERN",
                description = "Vibrant violet & indigo mesh theme, ideal for banners",
                layers = listOf(
                    CanvasLayer(
                        id = "t4_b",
                        type = "SHAPE",
                        content = "BIBLE",
                        xPercent = 0.5f,
                        yPercent = 0.2f,
                        fontSizeSp = 35f,
                        colorArgb = Color(0xAAFFFFFF).toArgb(),
                        alpha = 0.5f
                    ),
                    CanvasLayer(
                        id = "t4_1",
                        type = "TEXT",
                        content = "HEART OF WORSHIP",
                        xPercent = 0.5f,
                        yPercent = 0.40f,
                        fontSizeSp = 32f,
                        colorArgb = Color.White.toArgb(),
                        fontStyle = "DISPLAY"
                    ),
                    CanvasLayer(
                        id = "t4_2",
                        type = "TEXT",
                        content = "LIVE CONCERT & ADORATION",
                        xPercent = 0.5f,
                        yPercent = 0.58f,
                        fontSizeSp = 13f,
                        colorArgb = Color(0xFFDCD0FF).toArgb(),
                        fontStyle = "SANS_SERIF"
                    ),
                    CanvasLayer(
                        id = "t4_3",
                        type = "TEXT",
                        content = "JULY 15TH | ADMISSION FREE",
                        xPercent = 0.5f,
                        yPercent = 0.75f,
                        fontSizeSp = 12f,
                        colorArgb = Color.White.toArgb(),
                        fontStyle = "MONOSPACE"
                    )
                )
            )
        )
    }
}

data class GeminiSermonSuggestion(
    val title: String,
    val subtitle: String,
    val bibleVerse: String,
    val scriptureText: String,
    val recommendedBg: String
)

data class TemplateItem(
    val name: String,
    val aspectRatio: String,
    val bgType: String,
    val description: String,
    val layers: List<CanvasLayer>
)
