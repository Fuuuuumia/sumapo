package com.bitrice.sumapo.ui.theme

import androidx.compose.ui.graphics.Color

// 発表者画面・編集画面の配色（HTML モックの値）
object SumapoColors {
    // 画面の背景
    val Background = Color(0xFF15171C)

    // パネル（画面／タイマー／演出）の背景
    val Panel = Color(0xFF26282F)

    // 強調色（選択中のタブ・項目，ページ番号）。「カラー」で選んだ色
    val Accent: Color get() = currentKeyColor.color

    // キーカラーの上に置く文字・アイコンの色（どのキーカラーも明るいので黒にする）
    val OnAccent = Color(0xFF14161B)

    // 接続中の表示，編集モードの枠
    val Green = Color(0xFF30D158)

    // ポインター表示中
    val Red = Color(0xFFFF453A)
    val RedBorder = Color(0x99FFA096)

    // 接続処理中
    val Orange = Color(0xFFFF9F0A)

    // 未接続
    val Gray = Color(0xFF8E8E93)

    // 文字
    val TextPrimary = Color(0xFFF2F2F7)
    val TextSecondary = Color(0x99EBEBF5)
    val TextTertiary = Color(0x80EBEBF5)

    // ガラス風の部品
    val GlassFill = Color(0x4D000000)
    val GlassBorder = Color(0x33FFFFFF)
    val GlassHighlight = Color(0x59FFFFFF)

    // メニュー
    val MenuFill = Color(0xDB1E1E22)
    val MenuBorder = Color(0x2EFFFFFF)

    // 白の重ね塗り（ボタンの下地，区切り線など）
    val White04 = Color(0x0AFFFFFF)
    val White10 = Color(0x1AFFFFFF)
    val White12 = Color(0x1FFFFFFF)
    val White16 = Color(0x29FFFFFF)
    val White18 = Color(0x2EFFFFFF)
    val White25 = Color(0x40FFFFFF)

    // 画面全体を暗くする幕
    val Scrim = Color(0x66000000)
}
