package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.CanvasLayer
import com.example.ui.components.ShapeRenderer
import com.example.viewmodel.MediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canvasTitle by viewModel.canvasTitle.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val backgroundType by viewModel.backgroundType.collectAsState()
    val backgroundColorHex by viewModel.backgroundColorHex.collectAsState()
    val layers by viewModel.layers.collectAsState()
    val selectedLayerId by viewModel.selectedLayerId.collectAsState()

    val isGeneratingGemini by viewModel.isGeneratingGemini.collectAsState()
    val geminiResult by viewModel.geminiResult.collectAsState()
    val geminiError by viewModel.geminiError.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAiDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(EditorTab.BACKGROUND) } // "BACKGROUND", "ADD_LAYER", "EDIT_LAYER"

    val selectedLayer = layers.find { it.id == selectedLayerId }

    // Sleek Light Theme Colors
    val sleekBackground = Color(0xFFF8F9FF)
    val panelBackground = Color(0xFFF3F4F9)
    val textPrimary = Color(0xFF001D39)
    val textSecondary = Color(0xFF44474E)
    val primaryBlue = Color(0xFF005AC1)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textPrimary
                        )
                    }
                },
                title = {
                    Column {
                        BasicTitleEditor(
                            title = canvasTitle,
                            onTitleChanged = { viewModel.updateCanvasTitle(it) }
                        )
                        Text(
                            text = "Canvas format: ${aspectRatio.replace("_", ":")}",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                },
                actions = {
                    // AI Assistant Trigger
                    IconButton(
                        onClick = { showAiDialog = true },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFFD1E4FF))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = primaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Save Button
                    Button(
                        onClick = {
                            viewModel.saveCurrentDesign { id ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Creation saved to local database successfully!")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("save_design_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = sleekBackground,
                    titleContentColor = textPrimary
                )
            )
        },
        containerColor = sleekBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // WORKSPACE: Contains the scalable Artboard canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFFE0E2EC))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer container that calculates dimensions for aspect ratio matching
                ArtboardCanvas(
                    aspectRatio = aspectRatio,
                    backgroundType = backgroundType,
                    backgroundColorHex = backgroundColorHex,
                    layers = layers,
                    selectedLayerId = selectedLayerId,
                    onSelectLayer = { viewModel.selectLayer(it) },
                    onDragLayer = { id, x, y -> viewModel.updateLayerPosition(id, x, y) },
                    onDeleteLayer = { viewModel.deleteLayer(it) }
                )
            }

            // TOOLBOX PANEL: Multi-tab editor controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(panelBackground)
            ) {
                // Tab Selection Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(panelBackground)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    TabItem(
                        text = "Canvas",
                        icon = Icons.Default.Palette,
                        isSelected = activeTab == EditorTab.BACKGROUND,
                        onClick = { activeTab = EditorTab.BACKGROUND }
                    )
                    TabItem(
                        text = "Add Layer",
                        icon = Icons.Default.Add,
                        isSelected = activeTab == EditorTab.ADD_LAYER,
                        onClick = { activeTab = EditorTab.ADD_LAYER }
                    )
                    TabItem(
                        text = "Styling",
                        icon = Icons.Default.FormatSize,
                        isSelected = activeTab == EditorTab.EDIT_LAYER,
                        onClick = { activeTab = EditorTab.EDIT_LAYER },
                        enabled = selectedLayer != null
                    )
                }

                HorizontalDivider(color = Color(0xFFE0E2EC))

                // Tab Content panel with vertical scrolling for sliders
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .padding(16.dp)
                ) {
                    when (activeTab) {
                        EditorTab.BACKGROUND -> {
                            BackgroundTabContent(
                                currentFormat = aspectRatio,
                                currentBgType = backgroundType,
                                currentBgHex = backgroundColorHex,
                                onFormatChanged = { viewModel.updateAspectRatio(it) },
                                onBgTypeChanged = { viewModel.updateBackgroundType(it) },
                                onBgHexChanged = { viewModel.updateBackgroundColorHex(it) }
                            )
                        }
                        EditorTab.ADD_LAYER -> {
                            AddLayerTabContent(
                                onAddText = { viewModel.addNewTextLayer() },
                                onAddShape = { viewModel.addNewShapeLayer(it) }
                            )
                        }
                        EditorTab.EDIT_LAYER -> {
                            if (selectedLayer != null) {
                                EditLayerTabContent(
                                    layer = selectedLayer,
                                    onTextChanged = { viewModel.updateSelectedLayerText(it) },
                                    onStyleChanged = { font, size, color, alpha, align, scale ->
                                        viewModel.updateSelectedLayerStyle(font, size, color, alpha, align, scale)
                                    },
                                    onDelete = {
                                        viewModel.deleteLayer(selectedLayer.id)
                                        activeTab = EditorTab.BACKGROUND
                                    }
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Tap a layer on the canvas to edit its properties.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFA0A0C0)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI ASSISTANT DIALOG
        if (showAiDialog) {
            GeminiAssistantDialog(
                isGenerating = isGeneratingGemini,
                errorText = geminiError,
                suggestion = geminiResult,
                onDismiss = { showAiDialog = false },
                onGenerate = { topic -> viewModel.generateSermonIdeas(topic) },
                onApply = {
                    viewModel.applyGeminiSuggestion()
                    showAiDialog = false
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("AI design templates applied!")
                    }
                }
            )
        }
    }
}

enum class EditorTab {
    BACKGROUND, ADD_LAYER, EDIT_LAYER
}

@Composable
fun TabItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val tint = if (!enabled) Color(0xFFC0C2CD) else if (isSelected) Color(0xFF005AC1) else Color(0xFF44474E)
    val textStyle = if (isSelected) FontWeight.Bold else FontWeight.Medium

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            fontSize = 11.sp,
            color = tint,
            fontWeight = textStyle
        )
    }
}

@Composable
fun BasicTitleEditor(
    title: String,
    onTitleChanged: (String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var tempTitle by remember { mutableStateOf(title) }

    if (isEditing) {
        OutlinedTextField(
            value = tempTitle,
            onValueChange = { tempTitle = it },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF8B5FBF),
                unfocusedBorderColor = Color(0xFF404055)
            ),
            modifier = Modifier
                .width(180.dp)
                .height(48.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            trailingIcon = {
                IconButton(onClick = {
                    onTitleChanged(tempTitle)
                    isEditing = false
                }) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = "Save Title", tint = Color.Green, modifier = Modifier.size(16.dp))
                }
            }
        )
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { isEditing = true }
        ) {
            Text(
                text = title.ifBlank { "Untitled Media" },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF001D39),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit title",
                tint = Color(0xFF44474E),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun ArtboardCanvas(
    aspectRatio: String,
    backgroundType: String,
    backgroundColorHex: String,
    layers: List<CanvasLayer>,
    selectedLayerId: String?,
    onSelectLayer: (String?) -> Unit,
    onDragLayer: (String, Float, Float) -> Unit,
    onDeleteLayer: (String) -> Unit
) {
    val ratio = when (aspectRatio) {
        "16_9" -> 16f / 9f
        "1_1" -> 1f / 1f
        "3_4" -> 3f / 4f
        else -> 16f / 9f
    }

    Card(
        modifier = Modifier
            .aspectRatio(ratio)
            .fillMaxHeight(0.85f)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onSelectLayer(null) }, // Tap background to deselect
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(getGradientBrush(backgroundType, parseColor(backgroundColorHex)))
                .testTag("artboard_box")
        ) {
            val canvasWidth = constraints.maxWidth
            val canvasHeight = constraints.maxHeight

            // Convert pixels to density dp
            val density = LocalDensity.current

            // Render all layers
            layers.forEach { layer ->
                val isSelected = layer.id == selectedLayerId

                // Calculate local positions based on percentage coordinates
                val localX = (layer.xPercent * canvasWidth)
                val localY = (layer.yPercent * canvasHeight)

                val xOffsetDp = with(density) { localX.toDp() }
                val yOffsetDp = with(density) { localY.toDp() }

                Box(
                    modifier = Modifier
                        .offset(x = xOffsetDp, y = yOffsetDp)
                        .pointerInput(layer.id) {
                            detectDragGestures(
                                onDragStart = { onSelectLayer(layer.id) },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val newX = ((layer.xPercent * canvasWidth) + dragAmount.x) / canvasWidth
                                    val newY = ((layer.yPercent * canvasHeight) + dragAmount.y) / canvasHeight
                                    onDragLayer(layer.id, newX, newY)
                                }
                            )
                        }
                        .clickable { onSelectLayer(layer.id) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = (-50).percentOffset(), y = (-50).percentOffset()) // Center the layer on coordinates!
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = Color(0xFF00E5FF),
                                        shape = RoundedCornerShape(4.dp)
                                    ).padding(6.dp)
                                } else Modifier
                            )
                    ) {
                        // Render Element depending on Type
                        if (layer.type == "TEXT") {
                            Text(
                                text = layer.content,
                                fontSize = layer.fontSizeSp.sp,
                                color = Color(layer.colorArgb).copy(alpha = layer.alpha),
                                fontFamily = getFontFamily(layer.fontStyle),
                                fontWeight = if (layer.fontStyle == "DISPLAY") FontWeight.ExtraBold else FontWeight.Medium,
                                textAlign = when (layer.alignment) {
                                    "LEFT" -> TextAlign.Left
                                    "RIGHT" -> TextAlign.Right
                                    else -> TextAlign.Center
                                },
                                modifier = Modifier.widthIn(max = with(density) { (canvasWidth * 0.8f).toDp() })
                            )
                        } else {
                            // Render Shape Layer
                            ShapeRenderer(
                                shapeKey = layer.content,
                                color = Color(layer.colorArgb),
                                alpha = layer.alpha,
                                scale = layer.scale,
                                modifier = Modifier.size(with(density) { layer.fontSizeSp.toDp() * 3f })
                            )
                        }

                        // Close/Delete Badge (Only displayed when selected)
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 10.dp, y = (-10).dp)
                                    .size(20.dp)
                                    .background(Color.Red, CircleShape)
                                    .clickable { onDeleteLayer(layer.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Percent offset centering helper
fun Int.percentOffset(): Dp = this.dp

fun getFontFamily(fontKey: String): FontFamily {
    return when (fontKey) {
        "SERIF" -> FontFamily.Serif
        "MONOSPACE" -> FontFamily.Monospace
        "SANS_SERIF" -> FontFamily.SansSerif
        "DISPLAY" -> FontFamily.Serif // Pair display with beautiful serif heavy headings
        else -> FontFamily.Default
    }
}

// Tab Content: BACKGROUNDS & CANVASES
@Composable
fun BackgroundTabContent(
    currentFormat: String,
    currentBgType: String,
    currentBgHex: String,
    onFormatChanged: (String) -> Unit,
    onBgTypeChanged: (String) -> Unit,
    onBgHexChanged: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Formats Selectors
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Canvas Format", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA0A0C0))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormatToggleChip(text = "16:9 YT Thumbnail", isSelected = currentFormat == "16_9") { onFormatChanged("16_9") }
                FormatToggleChip(text = "1:1 Social Post", isSelected = currentFormat == "1_1") { onFormatChanged("1_1") }
                FormatToggleChip(text = "3:4 Church Poster", isSelected = currentFormat == "3_4") { onFormatChanged("3_4") }
            }
        }

        // Background Preset Selectors
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Gradient Styles", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA0A0C0))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { BgStyleChip(name = "Serene", isSelected = currentBgType == "GRADIENT_SERENE") { onBgTypeChanged("GRADIENT_SERENE") } }
                item { BgStyleChip(name = "Praise", isSelected = currentBgType == "GRADIENT_PRAISE") { onBgTypeChanged("GRADIENT_PRAISE") } }
                item { BgStyleChip(name = "Sacred Altar", isSelected = currentBgType == "GRADIENT_SACRED") { onBgTypeChanged("GRADIENT_SACRED") } }
                item { BgStyleChip(name = "Modern Vibe", isSelected = currentBgType == "GRADIENT_MODERN") { onBgTypeChanged("GRADIENT_MODERN") } }
                item { BgStyleChip(name = "Solid Color", isSelected = currentBgType == "SOLID") { onBgTypeChanged("SOLID") } }
            }
        }

        // Solid Color Selectors (Only shown if SOLID selected)
        if (currentBgType == "SOLID") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select Color:", fontSize = 11.sp, color = Color(0xFFA0A0C0))
                val palette = listOf("#121215", "#1B2430", "#3E065F", "#8B0000", "#556B2F", "#FFFFFF")
                palette.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(hex)))
                            .border(
                                width = if (currentBgHex == hex) 2.dp else 0.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                            .clickable { onBgHexChanged(hex) }
                    )
                }
            }
        }
    }
}

@Composable
fun FormatToggleChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) Color(0xFF8B5FBF) else Color(0xFF242435),
        modifier = Modifier.height(30.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun BgStyleChip(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Color(0xFF8B5FBF) else Color(0xFF242435),
        modifier = Modifier.height(30.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// Tab Content: ADD NEW GRAPHIC LAYERS
@Composable
fun AddLayerTabContent(
    onAddText: () -> Unit,
    onAddShape: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Tap to add elements to current Design Artboard", fontSize = 11.sp, color = Color(0xFFA0A0C0))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Add Text layer button
            Card(
                onClick = onAddText,
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF242435)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.TextFields, contentDescription = null, tint = Color(0xFF8B5FBF))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Add Text Box", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Quick shapes
            listOf(
                Triple("CROSS", "Cross Icon", Icons.Default.Add), // Placeholder
                Triple("STAR", "Star Bethlehem", Icons.Default.Lightbulb),
                Triple("BIBLE", "Holy Bible", Icons.Default.ContentCopy),
                Triple("BORDER_ELEGANT", "Flyer Frame", Icons.Default.Add)
            ).forEach { (key, title, icon) ->
                Card(
                    onClick = { onAddShape(key) },
                    modifier = Modifier
                        .weight(1f)
                        .height(65.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF242435)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Mini render of the actual shape! This is incredibly intuitive!
                            ShapeRenderer(
                                shapeKey = key,
                                color = Color.White,
                                alpha = 0.8f,
                                scale = 0.8f,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(key.replace("_", " "), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// Tab Content: EDIT & STYLES ACTIVE SELECTED LAYER
@Composable
fun EditLayerTabContent(
    layer: CanvasLayer,
    onTextChanged: (String) -> Unit,
    onStyleChanged: (String?, Float?, Int?, Float?, String?, Float?) -> Unit,
    onDelete: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Layer Control: ${layer.type}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF005AC1)
            )

            // Delete layer button
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFFFDE8E8)),
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFB3261E),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // 1. If Text Layer, display textbox input
        if (layer.type == "TEXT") {
            OutlinedTextField(
                value = layer.content,
                onValueChange = onTextChanged,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF001D39),
                    unfocusedTextColor = Color(0xFF001D39),
                    focusedBorderColor = Color(0xFF005AC1),
                    unfocusedBorderColor = Color(0xFFE0E2EC),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                modifier = Modifier.fillMaxWidth()
            )

            // Font Selector
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Font Family", fontSize = 10.sp, color = Color(0xFF44474E))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SERIF", "SANS_SERIF", "MONOSPACE", "DISPLAY").forEach { font ->
                        Surface(
                            onClick = { onStyleChanged(font, null, null, null, null, null) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (layer.fontStyle == font) Color(0xFF005AC1) else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E2EC)),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(
                                    text = font.replace("_", " "),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (layer.fontStyle == font) Color.White else Color(0xFF001D39)
                                )
                            }
                        }
                    }
                }
            }

            // Size / Font size Sp Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Font Size: ${layer.fontSizeSp.toInt()} sp", fontSize = 10.sp, color = Color(0xFF44474E))
                }
                Slider(
                    value = layer.fontSizeSp,
                    onValueChange = { onStyleChanged(null, it, null, null, null, null) },
                    valueRange = 10f..70f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF005AC1),
                        activeTrackColor = Color(0xFF005AC1),
                        inactiveTrackColor = Color(0xFFE0E2EC)
                    )
                )
            }

            // Alignment options
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Text Alignment", fontSize = 10.sp, color = Color(0xFF44474E))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LEFT", "CENTER", "RIGHT").forEach { align ->
                        Surface(
                            onClick = { onStyleChanged(null, null, null, null, align, null) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (layer.alignment == align) Color(0xFF005AC1) else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E2EC)),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(
                                    text = align,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (layer.alignment == align) Color.White else Color(0xFF001D39)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // 2. Shape Layer custom controls
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Vector Icon Scale: ${"%.1f".format(layer.scale)}x", fontSize = 10.sp, color = Color(0xFF44474E))
                Slider(
                    value = layer.scale,
                    onValueChange = { onStyleChanged(null, null, null, null, null, it) },
                    valueRange = 0.2f..3.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF005AC1),
                        activeTrackColor = Color(0xFF005AC1),
                        inactiveTrackColor = Color(0xFFE0E2EC)
                    )
                )
            }
        }

        // Shared Controls: Alpha Slider & Color Preset Picker
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Transparency / Opacity: ${(layer.alpha * 100).toInt()}%", fontSize = 10.sp, color = Color(0xFF44474E))
            Slider(
                value = layer.alpha,
                onValueChange = { onStyleChanged(null, null, null, it, null, null) },
                valueRange = 0.1f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF005AC1),
                    activeTrackColor = Color(0xFF005AC1),
                    inactiveTrackColor = Color(0xFFE0E2EC)
                )
            )
        }

        // Color Presets Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Layer Color Accent", fontSize = 10.sp, color = Color(0xFFA0A0C0))
            val colorOptions = listOf(
                Color.White,
                Color(0xFFFFD700), // Gold
                Color(0xFF00FFFF), // Cyan
                Color(0xFFFFA07A), // Salmon Rose
                Color(0xFF98FB98), // Mint
                Color(0xFFDCD0FF), // Lavender
                Color(0xFF1E1E2C)  // Dark contrast
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colorOptions.forEach { color ->
                    val isSelectedColor = layer.colorArgb == color.toArgb()
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelectedColor) 2.dp else 0.dp,
                                color = if (color == Color.White) Color.Black else Color.White,
                                shape = CircleShape
                            )
                            .clickable { onStyleChanged(null, null, color.toArgb(), null, null, null) }
                    )
                }
            }
        }
    }
}

// AI SERMON GRAPHIC ASSISTANT DIALOG COMPONENT
@Composable
fun GeminiAssistantDialog(
    isGenerating: Boolean,
    errorText: String?,
    suggestion: com.example.viewmodel.GeminiSermonSuggestion?,
    onDismiss: () -> Unit,
    onGenerate: (String) -> Unit,
    onApply: () -> Unit
) {
    var topicInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(width = 1.dp, color = Color(0xFFE0E2EC), shape = RoundedCornerShape(24.dp)),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF005AC1)
                        )
                        Text(
                            text = "AI Sermon Assistant",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001D39),
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF001D39))
                    }
                }

                HorizontalDivider(color = Color(0xFFE0E2EC))

                // Input
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Sermon Topic or Scripture Vibe",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF44474E)
                    )
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        placeholder = { Text("e.g. Easter Hope, Youth Faith, Overcoming Fear...", fontSize = 13.sp, color = Color(0xFF94979E)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF001D39),
                            unfocusedTextColor = Color(0xFF001D39),
                            focusedBorderColor = Color(0xFF005AC1),
                            unfocusedBorderColor = Color(0xFFE0E2EC),
                            focusedContainerColor = Color(0xFFF8F9FF),
                            unfocusedContainerColor = Color(0xFFF8F9FF)
                        ),
                        singleLine = true
                    )
                }

                // Generate Button
                Button(
                    onClick = { onGenerate(topicInput) },
                    modifier = Modifier.fillMaxWidth().testTag("ai_generate_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF005AC1),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isGenerating && topicInput.isNotBlank()
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Gathering scriptures...", fontSize = 13.sp)
                    } else {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Layout Content", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Loading Spinner / Error text
                if (errorText != null) {
                    Text(
                        text = errorText,
                        color = Color(0xFFB3261E),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Results Preview
                if (suggestion != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F9)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E2EC)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "GEMINI SUGGESTIONS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF005AC1),
                                letterSpacing = 1.sp
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Suggested Title", fontSize = 10.sp, color = Color(0xFF44474E))
                                Text(suggestion.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001D39), fontFamily = FontFamily.SansSerif)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Suggested Subtitle", fontSize = 10.sp, color = Color(0xFF44474E))
                                Text(suggestion.subtitle, fontSize = 13.sp, color = Color(0xFF001D39))
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Scripture Verse", fontSize = 10.sp, color = Color(0xFF44474E))
                                Text("\"${suggestion.scriptureText}\"", fontSize = 12.sp, fontStyle = FontStyle.Italic, color = Color(0xFF001D39))
                                Text("- ${suggestion.bibleVerse}", fontSize = 11.sp, color = Color(0xFF005AC1), fontWeight = FontWeight.Bold)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Recommended Theme:", fontSize = 11.sp, color = Color(0xFF44474E))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFD1E4FF), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = suggestion.recommendedBg.replace("GRADIENT_", ""),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF005AC1)
                                    )
                                }
                            }
                        }
                    }

                    // Apply Button
                    Button(
                        onClick = onApply,
                        modifier = Modifier.fillMaxWidth().testTag("ai_apply_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF388E3C),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Apply suggestions to canvas", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
