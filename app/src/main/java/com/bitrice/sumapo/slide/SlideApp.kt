package com.bitrice.sumapo.slide

import com.bitrice.sumapo.hid.KeyCode
import com.bitrice.sumapo.hid.KeyModifier
import com.bitrice.sumapo.hid.KeyStroke

enum class SlideApp(val label: String, val shortcuts: Map<SlideAction, Shortcut>) {
    POWERPOINT("PowerPoint", mapOf(
        SlideAction.NEXT to Shortcut(KeyStroke(KeyCode.PAGE_DOWN)),
        SlideAction.PREV to Shortcut(KeyStroke(KeyCode.PAGE_UP)),
        SlideAction.FIRST to Shortcut(KeyStroke(KeyCode.HOME)),
        SlideAction.LAST to Shortcut(KeyStroke(KeyCode.END)),
        SlideAction.LASER to Shortcut(
            on = KeyStroke(KeyCode.L, KeyModifier.CTRL),
            off = KeyStroke(KeyCode.A, KeyModifier.CTRL),
        ),
        SlideAction.POINTER_MODE to Shortcut(KeyStroke(KeyCode.L, KeyModifier.CTRL)),
        SlideAction.CURSOR_MODE to Shortcut(KeyStroke(KeyCode.A, KeyModifier.CTRL)),
        SlideAction.BLACK_SCREEN to Shortcut(KeyStroke(KeyCode.B)),
        SlideAction.WHITE_SCREEN to Shortcut(KeyStroke(KeyCode.W)),
    )),

    GOOGLE_SLIDES("Google Slides", mapOf(
        SlideAction.NEXT to Shortcut(KeyStroke(KeyCode.PAGE_DOWN)),
        SlideAction.PREV to Shortcut(KeyStroke(KeyCode.PAGE_UP)),
        SlideAction.FIRST to Shortcut(KeyStroke(KeyCode.HOME)),
        SlideAction.LAST to Shortcut(KeyStroke(KeyCode.END)),
        SlideAction.LASER to Shortcut(
            on = KeyStroke(KeyCode.L),
            off = KeyStroke(KeyCode.L),
        ),
        SlideAction.POINTER_MODE to Shortcut(KeyStroke(KeyCode.L)),
        // TODO: Google Slides の L はトグル。カーソルにするの扱いは要検討
        SlideAction.CURSOR_MODE to Shortcut(KeyStroke(KeyCode.L)),
        SlideAction.BLACK_SCREEN to Shortcut(KeyStroke(KeyCode.B)),
        SlideAction.WHITE_SCREEN to Shortcut(KeyStroke(KeyCode.W)),
    )),

    CANVA("Canva", mapOf(
        SlideAction.NEXT to Shortcut(KeyStroke(KeyCode.PAGE_DOWN)),
        SlideAction.PREV to Shortcut(KeyStroke(KeyCode.PAGE_UP)),
        SlideAction.TIMER_1 to Shortcut(KeyStroke(KeyCode.NUM_1)),
        SlideAction.TIMER_2 to Shortcut(KeyStroke(KeyCode.NUM_2)),
        SlideAction.TIMER_3 to Shortcut(KeyStroke(KeyCode.NUM_3)),
        SlideAction.TIMER_4 to Shortcut(KeyStroke(KeyCode.NUM_4)),
        SlideAction.TIMER_5 to Shortcut(KeyStroke(KeyCode.NUM_5)),
        SlideAction.TIMER_6 to Shortcut(KeyStroke(KeyCode.NUM_6)),
        SlideAction.TIMER_7 to Shortcut(KeyStroke(KeyCode.NUM_7)),
        SlideAction.TIMER_8 to Shortcut(KeyStroke(KeyCode.NUM_8)),
        SlideAction.TIMER_9 to Shortcut(KeyStroke(KeyCode.NUM_9)),
        SlideAction.BLUR to Shortcut(KeyStroke(KeyCode.B)),
        SlideAction.CONFETTI to Shortcut(KeyStroke(KeyCode.C)),
        SlideAction.DRUMROLL to Shortcut(KeyStroke(KeyCode.D)),
        SlideAction.BUBBLES to Shortcut(KeyStroke(KeyCode.O)),
        SlideAction.QUIET to Shortcut(KeyStroke(KeyCode.Q)),
        SlideAction.CURTAIN_CALL to Shortcut(KeyStroke(KeyCode.U)),
        SlideAction.MIC_DROP to Shortcut(KeyStroke(KeyCode.M)),
    )),

    DESKTOP("desktop", emptyMap()),
}