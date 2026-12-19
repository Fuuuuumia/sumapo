package com.bitrice.sumapo.slide

import com.bitrice.sumapo.hid.KeyCode
import com.bitrice.sumapo.hid.KeyModifier
import com.bitrice.sumapo.hid.KeyStroke

enum class SlideApp(val label: String, val shortcuts: Map<SlideAction, KeyStroke>) {
    POWERPOINT("PowerPoint", mapOf(
        SlideAction.NEXT to KeyStroke(KeyCode.PAGE_DOWN),
        SlideAction.PREV to KeyStroke(KeyCode.PAGE_UP),
        SlideAction.FIRST to KeyStroke(KeyCode.HOME),
        SlideAction.LAST to KeyStroke(KeyCode.END),
        SlideAction.POINTER_MODE to KeyStroke(KeyCode.L, KeyModifier.CTRL),
        SlideAction.CURSOR_MODE to KeyStroke(KeyCode.A, KeyModifier.CTRL),
        SlideAction.BLACK_SCREEN to KeyStroke(KeyCode.B),
        SlideAction.WHITE_SCREEN to KeyStroke(KeyCode.W),
    )),

    GOOGLE_SLIDES("Google Slides", mapOf(
        SlideAction.NEXT to KeyStroke(KeyCode.PAGE_DOWN),
        SlideAction.PREV to KeyStroke(KeyCode.PAGE_UP),
        SlideAction.FIRST to KeyStroke(KeyCode.HOME),
        SlideAction.LAST to KeyStroke(KeyCode.END),
        SlideAction.POINTER_MODE to KeyStroke(KeyCode.L),
        // TODO: Google Slides の L はトグル。カーソルにするの扱いは要検討
        SlideAction.CURSOR_MODE to KeyStroke(KeyCode.L),
        SlideAction.BLACK_SCREEN to KeyStroke(KeyCode.B),
        SlideAction.WHITE_SCREEN to KeyStroke(KeyCode.W),
    )),

    CANVA("Canva", mapOf(
        SlideAction.NEXT to KeyStroke(KeyCode.PAGE_DOWN),
        SlideAction.PREV to KeyStroke(KeyCode.PAGE_UP),
        SlideAction.TIMER_1 to KeyStroke(KeyCode.NUM_1),
        SlideAction.TIMER_2 to KeyStroke(KeyCode.NUM_2),
        SlideAction.TIMER_3 to KeyStroke(KeyCode.NUM_3),
        SlideAction.TIMER_4 to KeyStroke(KeyCode.NUM_4),
        SlideAction.TIMER_5 to KeyStroke(KeyCode.NUM_5),
        SlideAction.TIMER_6 to KeyStroke(KeyCode.NUM_6),
        SlideAction.TIMER_7 to KeyStroke(KeyCode.NUM_7),
        SlideAction.TIMER_8 to KeyStroke(KeyCode.NUM_8),
        SlideAction.TIMER_9 to KeyStroke(KeyCode.NUM_9),
        SlideAction.BLUR to KeyStroke(KeyCode.B),
        SlideAction.CONFETTI to KeyStroke(KeyCode.C),
        SlideAction.DRUMROLL to KeyStroke(KeyCode.D),
        SlideAction.BUBBLES to KeyStroke(KeyCode.O),
        SlideAction.QUIET to KeyStroke(KeyCode.Q),
        SlideAction.CURTAIN_CALL to KeyStroke(KeyCode.U),
        SlideAction.MIC_DROP to KeyStroke(KeyCode.M),
    )),

    DESKTOP("desktop", emptyMap()),
}