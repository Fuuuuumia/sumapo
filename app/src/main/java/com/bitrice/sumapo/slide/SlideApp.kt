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
        SlideAction.BLACK_SCREEN to Shortcut(KeyStroke(KeyCode.B)),
        SlideAction.WHITE_SCREEN to Shortcut(KeyStroke(KeyCode.W)),
    )),

    CANVA("Canva", mapOf(
        SlideAction.NEXT to Shortcut(KeyStroke(KeyCode.PAGE_DOWN)),
        SlideAction.PREV to Shortcut(KeyStroke(KeyCode.PAGE_UP)),
        SlideAction.BLUR to Shortcut(KeyStroke(KeyCode.B)),
        SlideAction.CONFETTI to Shortcut(KeyStroke(KeyCode.C)),
        SlideAction.DRUMROLL to Shortcut(KeyStroke(KeyCode.D)),
        SlideAction.BUBBLES to Shortcut(KeyStroke(KeyCode.O)),
        SlideAction.QUIET to Shortcut(KeyStroke(KeyCode.Q)),
        SlideAction.MIC_DROP to Shortcut(KeyStroke(KeyCode.M)),
    )),
}