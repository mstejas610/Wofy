package com.example.wofy.data.model

data class TextOverlay(
    val showDaysLived: Boolean = false,
    val showDaysRemaining: Boolean = false,
    val showPercentage: Boolean = false,
    val position: TextPosition = TextPosition.BOTTOM_CENTER
)

enum class TextPosition {
    TOP_LEFT,
    TOP_CENTER,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_CENTER,
    BOTTOM_RIGHT
}
