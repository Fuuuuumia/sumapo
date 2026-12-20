package com.bitrice.sumapo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

internal val Context.presenterSettings by preferencesDataStore(
    name = "presenter_settings",
    produceMigrations = { context ->
        listOf(
            SharedPreferencesMigration(context, "presenter"),
            SharedPreferencesMigration(context, "trackpad"),
        )
    },
)

internal data class PresenterSettings(
    val profile: String? = null,
    val padMode: Boolean = false,
    val pointerPosition: String? = null,
    val hidePointer: Boolean = true,
    val sensitivity: Float = 1f,
    val natural: Boolean = true,
    val haptics: Boolean = true,
    // ポインター召喚ボタンでスマホを振ったときのカーソルの速度（倍率）
    val pointerSpeed: Float = 1f,
    val keyColor: String? = null,
)

internal class SettingsStore(private val store: DataStore<Preferences>) {
    private val profile = stringPreferencesKey("selected_profile")
    // 保存済みの設定を引き継ぐため，キーの文字列は変えない
    private val padMode = booleanPreferencesKey("cursor_mode")
    private val pointer = stringPreferencesKey("pointerPosition")
    private val hide = booleanPreferencesKey("hidePointerInCursorMode")
    private val sensitivity = floatPreferencesKey("sensitivity")
    private val natural = booleanPreferencesKey("natural")
    private val haptics = booleanPreferencesKey("haptics")
    // 以前 "trackpad" の SharedPreferences に保存していたのと同じキー名（移行で引き継がれる）
    private val pointerSpeed = floatPreferencesKey("pointerSpeed")
    private val keyColor = stringPreferencesKey("keyColor")

    suspend fun read(): PresenterSettings {
        val data = store.data.first()
        return PresenterSettings(
            profile = data[profile],
            padMode = data[padMode] ?: false,
            pointerPosition = data[pointer],
            hidePointer = data[hide] ?: true,
            sensitivity = data[sensitivity] ?: 1f,
            natural = data[natural] ?: true,
            haptics = data[haptics] ?: true,
            pointerSpeed = data[pointerSpeed] ?: 1f,
            keyColor = data[keyColor],
        )
    }

    suspend fun save(settings: PresenterSettings) {
        store.edit { data ->
            settings.profile?.let { data[profile] = it }
            data[padMode] = settings.padMode
            settings.pointerPosition?.let { data[pointer] = it }
            data[hide] = settings.hidePointer
            data[sensitivity] = settings.sensitivity
            data[natural] = settings.natural
            data[haptics] = settings.haptics
            data[pointerSpeed] = settings.pointerSpeed
            settings.keyColor?.let { data[keyColor] = it }
        }
    }
}
