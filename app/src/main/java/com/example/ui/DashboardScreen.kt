package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoSizeSelectActual
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DesignEntity
import com.example.model.CanvasLayer
import com.example.ui.components.ShapeRenderer
import com.example.viewmodel.MediaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MediaViewModel,
    onNavigateToEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedDesigns by viewModel.savedDesigns.collectAsState()
    val templates = viewModel.getTemplates()

    // Sleek Light Theme Vibe
    val sleekBackground = Color(0xFFF8F9FF)
    val cardBackground = Color(0xFFFFFFFF)
    val textPrimary = Color(0xFF001D39)
    val textSecondary = Color(0xFF44474E)
    val primaryBlue = Color(0xFF005AC1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(primaryBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "E",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                        Column {
                            Text(
                                text = "Ecclesia Studio",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "Church Media Designer",
                                fontSize = 11.sp,
                                color = textSecondary,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Hero Welcome Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(textPrimary)
                        .padding(20.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "AI ASSISTED TEMPLATES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFD700),
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = "Graceful Sermon Media\nMade Simple",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Serif,
                            lineHeight = 28.sp
                        )
                        Text(
                            text = "Design social posts, YouTube sermon thumbnails, and beautiful printable vertical church posters in minutes with easy templates.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.createDesign(
                                        title = "YouTube Thumbnail",
                                        aspectRatio = "16_9",
                                        backgroundType = "GRADIENT_SERENE",
                                        initialLayers = listOf(
                                            CanvasLayer(
                                                id = "init_text",
                                                type = "TEXT",
                                                content = "Sermon Title Here",
                                                xPercent = 0.5f,
                                                yPercent = 0.45f,
                                                fontSizeSp = 34f
                                            )
                                        )
                                    )
                                    onNavigateToEditor()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD1E4FF),
                                    contentColor = textPrimary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("create_blank_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Blank Artboard", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Quick Canvas Types Setup
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Quick Formats",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        fontFamily = FontFamily.SansSerif
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FormatCard(
                            title = "YouTube Thumbnail",
                            ratioText = "16:9 Banner",
                            icon = Icons.Default.SmartDisplay,
                            color = Color(0xFFB3261E),
                            bgColor = Color(0xFFF2B8B5).copy(alpha = 0.3f),
                            textColor = Color(0xFF410E0B),
                            subTextColor = Color(0xFF410E0B).copy(alpha = 0.7f),
                            modifier = Modifier.weight(1f)
                        ) {
                            viewModel.createDesign("New Sermon Thumbnail", "16_9", "GRADIENT_SERENE")
                            onNavigateToEditor()
                        }
                        FormatCard(
                            title = "Social Square",
                            ratioText = "1:1 Instagram",
                            icon = Icons.Default.PostAdd,
                            color = Color(0xFF6750A4),
                            bgColor = Color(0xFFEADDFF),
                            textColor = Color(0xFF21005D),
                            subTextColor = Color(0xFF21005D).copy(alpha = 0.7f),
                            modifier = Modifier.weight(1f)
                        ) {
                            viewModel.createDesign("New Social Post", "1_1", "GRADIENT_PRAISE")
                            onNavigateToEditor()
                        }
                        FormatCard(
                            title = "Church Poster",
                            ratioText = "3:4 Flyer",
                            icon = Icons.Default.PhotoSizeSelectActual,
                            color = Color(0xFF005AC1),
                            bgColor = Color(0xFFD1E4FF),
                            textColor = textPrimary,
                            subTextColor = textPrimary.copy(alpha = 0.7f),
                            modifier = Modifier.weight(1f)
                        ) {
                            viewModel.createDesign("New Church Flyer", "3_4", "GRADIENT_SACRED")
                            onNavigateToEditor()
                        }
                    }
                }
            }

            // Beautiful Seeds Templates Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Inspirational Templates",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "Drag & Drop Ready",
                            fontSize = 12.sp,
                            color = primaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(templates) { template ->
                            Card(
                                modifier = Modifier
                                    .width(240.dp)
                                    .clickable {
                                        viewModel.createDesign(
                                            title = template.name,
                                            aspectRatio = template.aspectRatio,
                                            backgroundType = template.bgType,
                                            initialLayers = template.layers
                                        )
                                        onNavigateToEditor()
                                    },
                                colors = CardDefaults.cardColors(containerColor = cardBackground),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column {
                                    // Mini template visual background representer
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .background(getGradientBrush(template.bgType, Color.DarkGray)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Render mini shapes inside
                                        template.layers.find { it.type == "SHAPE" }?.let { shape ->
                                            ShapeRenderer(
                                                shapeKey = shape.content,
                                                color = Color(shape.colorArgb),
                                                alpha = shape.alpha,
                                                scale = 0.5f,
                                                modifier = Modifier.size(60.dp)
                                            )
                                        }

                                        // Render a tiny text badge
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(8.dp)
                                        ) {
                                            Text(
                                                text = template.name.uppercase(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White.copy(alpha = 0.8f),
                                                letterSpacing = 1.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = "TAP TO USE",
                                                fontSize = 8.sp,
                                                color = Color(0xFFFFD700),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    // Template Info
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = template.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = template.description,
                                            fontSize = 11.sp,
                                            color = textSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 14.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFD1E4FF), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = template.aspectRatio.replace("_", ":"),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = primaryBlue
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Saved Designs Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Saved Creations",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            fontFamily = FontFamily.SansSerif
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${savedDesigns.size} total",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }

                    if (savedDesigns.isEmpty()) {
                        // Onboarding Empty State
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBackground, RoundedCornerShape(24.dp))
                                .border(width = 1.dp, color = Color(0xFFE0E2EC), shape = RoundedCornerShape(24.dp))
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = textSecondary.copy(alpha = 0.3f),
                                    modifier = Modifier.size(54.dp)
                                )
                                Text(
                                    text = "No saved designs yet",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                                Text(
                                    text = "Start by choosing an inspirational template or create a blank custom canvas layout above.",
                                    fontSize = 12.sp,
                                    color = textSecondary,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.width(260.dp)
                                )
                            }
                        }
                    } else {
                        // List Saved Creations
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            savedDesigns.forEach { design ->
                                SavedDesignRowItem(
                                    design = design,
                                    onEdit = {
                                        viewModel.loadDesign(design.id)
                                        onNavigateToEditor()
                                    },
                                    onDelete = {
                                        viewModel.deleteDesign(design.id)
                                    },
                                    cardBackground = cardBackground
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FormatCard(
    title: String,
    ratioText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    bgColor: Color,
    textColor: Color,
    subTextColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(95.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = ratioText,
                    fontSize = 9.sp,
                    color = subTextColor
                )
            }
        }
    }
}

@Composable
fun SavedDesignRowItem(
    design: DesignEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    cardBackground: Color
) {
    val dateString = try {
        val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        sdf.format(Date(design.updatedAt))
    } catch (e: Exception) {
        ""
    }

    val parsedLayers = CanvasLayer.listFromJsonString(design.layersJson)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .border(width = 1.dp, color = Color(0xFFE0E2EC), shape = RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Miniature representation of Design Canvas Background
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(getGradientBrush(design.backgroundType, parseColor(design.backgroundColorHex))),
                contentAlignment = Alignment.Center
            ) {
                // Render a tiny miniature of the first layer if it's a shape
                parsedLayers.find { it.type == "SHAPE" }?.let { shape ->
                    ShapeRenderer(
                        shapeKey = shape.content,
                        color = Color(shape.colorArgb),
                        alpha = shape.alpha,
                        scale = 0.4f,
                        modifier = Modifier.size(35.dp)
                    )
                }

                // Render tiny aspect ratio text
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = design.aspectRatio.replace("_", ":"),
                        fontSize = 7.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = design.title.ifBlank { "Untitled Design" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF001D39),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dateString,
                    fontSize = 11.sp,
                    color = Color(0xFF44474E)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFFEADDFF), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${parsedLayers.size} layers",
                        fontSize = 9.sp,
                        color = Color(0xFF21005D),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Quick actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Design",
                        tint = Color(0xFF005AC1),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Design",
                        tint = Color(0xFFB3261E),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Global gradient helpers
fun getGradientBrush(type: String, solidFallbackColor: Color): Brush {
    return when (type) {
        "GRADIENT_SERENE" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF2E1C2B), // Sunset twilight
                Color(0xFF6E3E3E), // Deep clay
                Color(0xFFC87053), // Terracotta Sunrise
                Color(0xFFF0B66E)  // Amber glow
            )
        )
        "GRADIENT_PRAISE" -> Brush.radialGradient(
            colors = listOf(
                Color(0xFF005F73), // Glowing teal
                Color(0xFF0A122C)  // Rich space navy-black
            )
        )
        "GRADIENT_SACRED" -> Brush.radialGradient(
            colors = listOf(
                Color(0xFF7A4B00), // Rich amber altar light
                Color(0xFF0C0C0E)  // Obsidian darkness
            )
        )
        "GRADIENT_MODERN" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF140D3E), // Deep indigo
                Color(0xFF45196B), // Cathedral violet
                Color(0xFF120324)  // Royal midnight
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(solidFallbackColor, solidFallbackColor)
        )
    }
}

fun parseColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color(0xFF1A1A24)
    }
}
