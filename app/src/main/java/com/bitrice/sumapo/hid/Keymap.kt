package com.bitrice.sumapo.hid

// キーボードのキー番号（HID Usage Tables「Keyboard/Keypad Page (0x07)」の Usage ID）
// ディスクリプタで宣言した範囲（0x00〜0x65）のキーをすべて定義
object KeyCode {
    // 0x00〜0x03 はエラー表示などに予約されている．押していない状態は 0x00
    const val NONE = 0x00

    // 英字
    const val A = 0x04
    const val B = 0x05
    const val C = 0x06
    const val D = 0x07
    const val E = 0x08
    const val F = 0x09
    const val G = 0x0A
    const val H = 0x0B
    const val I = 0x0C
    const val J = 0x0D
    const val K = 0x0E
    const val L = 0x0F
    const val M = 0x10
    const val N = 0x11
    const val O = 0x12
    const val P = 0x13
    const val Q = 0x14
    const val R = 0x15
    const val S = 0x16
    const val T = 0x17
    const val U = 0x18
    const val V = 0x19
    const val W = 0x1A
    const val X = 0x1B
    const val Y = 0x1C
    const val Z = 0x1D

    // 数字（キーボード上段）
    const val NUM_1 = 0x1E
    const val NUM_2 = 0x1F
    const val NUM_3 = 0x20
    const val NUM_4 = 0x21
    const val NUM_5 = 0x22
    const val NUM_6 = 0x23
    const val NUM_7 = 0x24
    const val NUM_8 = 0x25
    const val NUM_9 = 0x26
    const val NUM_0 = 0x27

    // 制御キー
    const val ENTER = 0x28
    const val ESCAPE = 0x29
    const val BACKSPACE = 0x2A
    const val TAB = 0x2B
    const val SPACE = 0x2C

    // ファンクションキー
    const val F1 = 0x3A
    const val F2 = 0x3B
    const val F3 = 0x3C
    const val F4 = 0x3D
    const val F5 = 0x3E
    const val F6 = 0x3F
    const val F7 = 0x40
    const val F8 = 0x41
    const val F9 = 0x42
    const val F10 = 0x43
    const val F11 = 0x44
    const val F12 = 0x45

    // 編集・移動キー
    const val PRINT_SCREEN = 0x46
    const val SCROLL_LOCK = 0x47
    const val PAUSE = 0x48
    const val INSERT = 0x49
    const val HOME = 0x4A
    const val PAGE_UP = 0x4B
    const val DELETE = 0x4C
    const val END = 0x4D
    const val PAGE_DOWN = 0x4E
    const val RIGHT = 0x4F
    const val LEFT = 0x50
    const val DOWN = 0x51
    const val UP = 0x52

    // テンキー
    const val NUM_LOCK = 0x53
    const val KP_SLASH = 0x54
    const val KP_ASTERISK = 0x55
    const val KP_MINUS = 0x56
    const val KP_PLUS = 0x57
    const val KP_ENTER = 0x58
    const val KP_1 = 0x59
    const val KP_2 = 0x5A
    const val KP_3 = 0x5B
    const val KP_4 = 0x5C
    const val KP_5 = 0x5D
    const val KP_6 = 0x5E
    const val KP_7 = 0x5F
    const val KP_8 = 0x60
    const val KP_9 = 0x61
    const val KP_0 = 0x62
    const val KP_PERIOD = 0x63

    // その他
    const val NON_US_BACKSLASH = 0x64
    const val APPLICATION = 0x65
}

// 修飾キー
object KeyModifier {
    const val NONE = 0x00
    const val CTRL = 0x01
    const val SHIFT = 0x02
    const val ALT = 0x04
    const val GUI = 0x08
    const val RIGHT_CTRL = 0x10
    const val RIGHT_SHIFT = 0x20
    const val RIGHT_ALT = 0x40
    const val RIGHT_GUI = 0x80
}