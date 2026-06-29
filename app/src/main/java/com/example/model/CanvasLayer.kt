package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.json.JSONArray
import org.json.JSONObject

data class CanvasLayer(
    val id: String,
    val type: String, // "TEXT" or "SHAPE"
    val content: String, // Text text OR Shape key ("CROSS", "STAR", "BIBLE", "BORDER_CORNER", "BORDER_ELEGANT")
    val xPercent: Float, // 0.0f to 1.0f
    val yPercent: Float, // 0.0f to 1.0f
    val fontSizeSp: Float = 22f,
    val colorArgb: Int = Color.White.toArgb(),
    val fontStyle: String = "SERIF", // "SERIF", "SANS_SERIF", "DISPLAY", "MONOSPACE"
    val alpha: Float = 1.0f,
    val alignment: String = "CENTER", // "LEFT", "CENTER", "RIGHT"
    val scale: Float = 1.0f
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("type", type)
            put("content", content)
            put("xPercent", xPercent.toDouble())
            put("yPercent", yPercent.toDouble())
            put("fontSizeSp", fontSizeSp.toDouble())
            put("colorArgb", colorArgb)
            put("fontStyle", fontStyle)
            put("alpha", alpha.toDouble())
            put("alignment", alignment)
            put("scale", scale.toDouble())
        }
    }

    companion object {
        fun fromJsonObject(json: JSONObject): CanvasLayer {
            return CanvasLayer(
                id = json.getString("id"),
                type = json.getString("type"),
                content = json.getString("content"),
                xPercent = json.optDouble("xPercent", 0.5).toFloat(),
                yPercent = json.optDouble("yPercent", 0.5).toFloat(),
                fontSizeSp = json.optDouble("fontSizeSp", 22.0).toFloat(),
                colorArgb = json.optInt("colorArgb", Color.White.toArgb()),
                fontStyle = json.optString("fontStyle", "SERIF"),
                alpha = json.optDouble("alpha", 1.0).toFloat(),
                alignment = json.optString("alignment", "CENTER"),
                scale = json.optDouble("scale", 1.0).toFloat()
            )
        }

        fun listToJsonString(layers: List<CanvasLayer>): String {
            val array = JSONArray()
            layers.forEach { array.put(it.toJsonObject()) }
            return array.toString()
        }

        fun listFromJsonString(jsonString: String?): List<CanvasLayer> {
            if (jsonString.isNullOrEmpty()) return emptyList()
            val list = mutableListOf<CanvasLayer>()
            try {
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    list.add(fromJsonObject(array.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return list
        }
    }
}
