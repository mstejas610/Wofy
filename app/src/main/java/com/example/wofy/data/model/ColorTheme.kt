package com.example.wofy.data.model

import android.graphics.Color

data class ColorTheme(
    val id: String,
    val name: String,
    val backgroundColor: Int,
    val filledColor: Int,
    val emptyColor: Int,
    val gridLineColor: Int,
    val textColor: Int
) {
    companion object {
        val DEFAULT = ColorTheme(
            id = "default_dark",
            name = "Default Dark",
            backgroundColor = Color.BLACK,
            filledColor = Color.WHITE,
            emptyColor = Color.DKGRAY,
            gridLineColor = Color.DKGRAY,
            textColor = Color.WHITE
        )
    }
}
