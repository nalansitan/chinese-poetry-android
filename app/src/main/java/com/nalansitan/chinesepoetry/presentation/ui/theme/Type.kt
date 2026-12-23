package com.nalansitan.chinesepoetry.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nalansitan.chinesepoetry.R

// Only rare Han glyphs are bundled. Android falls back to its system fonts for other text.
val PoetryFont = FontFamily(Font(R.font.rare_han))

// 古风排版样式
val PoetryTypography = Typography(
    // 大标题 - 用于诗词标题
    displayLarge = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 4.sp
    ),
    displayMedium = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 3.sp
    ),
    displaySmall = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 2.sp
    ),
    
    // 标题 - 用于作者名、分类名
    headlineLarge = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 2.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 1.sp
    ),
    
    // 正文 - 用于诗词内容
    bodyLarge = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 36.sp,
        letterSpacing = 2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 32.sp,
        letterSpacing = 1.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.sp
    ),
    
    // 标签 - 用于小标签、提示
    labelLarge = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PoetryFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

// 竖排文字样式
val VerticalTextStyle = TextStyle(
    fontFamily = PoetryFont,
    fontWeight = FontWeight.Normal,
    fontSize = 20.sp,
    lineHeight = 36.sp,
    letterSpacing = 8.sp
)
