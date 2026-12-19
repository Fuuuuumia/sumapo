package com.bitrice.sumapo.slide

enum class SlideAction(val label: String) {
    // ページ移動
    NEXT("次へ"),
    PREV("前へ"),
    FIRST("最初のスライド"),
    LAST("最後のスライド"),

    // ポインター
    LASER("レーザー"),
    POINTER_MODE("ポインターにする"),
    CURSOR_MODE("カーソルにする"),

    // 画面
    BLACK_SCREEN("画面を黒くする"),
    WHITE_SCREEN("画面を白くする"),
    BLUR("ぼかし"),
    CURTAIN_CALL("カーテンコール"),

    // タイマー（Canva 標準のタイマー）
    TIMER_1("1 分"),
    TIMER_2("2 分"),
    TIMER_3("3 分"),
    TIMER_4("4 分"),
    TIMER_5("5 分"),
    TIMER_6("6 分"),
    TIMER_7("7 分"),
    TIMER_8("8 分"),
    TIMER_9("9 分"),

    // 演出（Canva のマジックショートカット）
    CONFETTI("紙吹雪"),
    DRUMROLL("ドラムロール"),
    BUBBLES("バブル"),
    QUIET("クワイエット"),
    MIC_DROP("マイクドロップ"),

}