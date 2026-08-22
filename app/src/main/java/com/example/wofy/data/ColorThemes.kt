package com.example.wofy.data

import android.graphics.Color
import com.example.wofy.data.model.ColorTheme

object ColorThemes {

    val DEFAULT_DARK = ColorTheme(
        id = "default_dark",
        name = "Default Dark",
        backgroundColor = Color.BLACK,
        filledColor = Color.WHITE,
        emptyColor = Color.DKGRAY,
        gridLineColor = Color.DKGRAY,
        textColor = Color.WHITE
    )

    val OLED_PURE = ColorTheme(
        id = "oled_pure",
        name = "OLED Pure",
        backgroundColor = Color.BLACK,
        filledColor = Color.parseColor("#00FF00"),
        emptyColor = Color.parseColor("#1A1A1A"),
        gridLineColor = Color.parseColor("#0D0D0D"),
        textColor = Color.parseColor("#00FF00")
    )

    val WARM_SEPIA = ColorTheme(
        id = "warm_sepia",
        name = "Warm Sepia",
        backgroundColor = Color.parseColor("#2C2416"),
        filledColor = Color.parseColor("#E8D5B7"),
        emptyColor = Color.parseColor("#5C4A32"),
        gridLineColor = Color.parseColor("#4A3C28"),
        textColor = Color.parseColor("#E8D5B7")
    )

    val COOL_BLUE = ColorTheme(
        id = "cool_blue",
        name = "Cool Blue",
        backgroundColor = Color.parseColor("#0A1628"),
        filledColor = Color.parseColor("#64B5F6"),
        emptyColor = Color.parseColor("#1E3A5F"),
        gridLineColor = Color.parseColor("#152238"),
        textColor = Color.parseColor("#90CAF9")
    )

    val FOREST_GREEN = ColorTheme(
        id = "forest_green",
        name = "Forest Green",
        backgroundColor = Color.parseColor("#0D1F0D"),
        filledColor = Color.parseColor("#81C784"),
        emptyColor = Color.parseColor("#2E4A2E"),
        gridLineColor = Color.parseColor("#1B3D1B"),
        textColor = Color.parseColor("#A5D6A7")
    )

    val SUNSET_ORANGE = ColorTheme(
        id = "sunset_orange",
        name = "Sunset Orange",
        backgroundColor = Color.parseColor("#1A0F0A"),
        filledColor = Color.parseColor("#FFB74D"),
        emptyColor = Color.parseColor("#4A2814"),
        gridLineColor = Color.parseColor("#331C0D"),
        textColor = Color.parseColor("#FFCC80")
    )

    val ALL_THEMES = listOf(
        DEFAULT_DARK,
        OLED_PURE,
        WARM_SEPIA,
        COOL_BLUE,
        FOREST_GREEN,
        SUNSET_ORANGE
    )

    fun getById(id: String): ColorTheme {
        return ALL_THEMES.find { it.id == id } ?: DEFAULT_DARK
    }
}
