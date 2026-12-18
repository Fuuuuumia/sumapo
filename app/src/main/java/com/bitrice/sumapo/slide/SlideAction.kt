package com.bitrice.sumapo.slide

enum class SlideAction(val label: String) {
    // ページ移動
    NEXT("次へ"),
    PREV("前へ"),
    FIRST("最初へ"),
    LAST("最後へ"),

    // ポインター
    LASER("レーザー"),

    // 画面
    BLACK_SCREEN("黒画面"),
    WHITE_SCREEN("白画面"),

    // 演出（Canva のマジックショートカット）
    BLUR("ぼかし"),
    CONFETTI("紙吹雪"),
    DRUMROLL("ドラムロール"),
    BUBBLES("泡"),
    QUIET("静かに"),
    MIC_DROP("マイクドロップ"),

}