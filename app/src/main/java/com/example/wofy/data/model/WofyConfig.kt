package com.example.wofy.data.model

import java.time.LocalDate

data class WofyConfig(
    val birthDate: LocalDate = LocalDate.of(2000, 1, 1),
    val gridStyle: GridStyle = GridStyle.WEEKS_OF_LIFE,
    val colorTheme: ColorTheme = ColorTheme.DEFAULT,
    val textOverlay: TextOverlay = TextOverlay(),
    val lifeExpectancy: Int = 80,
    val setLockScreen: Boolean = true,
    val setHomeScreen: Boolean = false
)
