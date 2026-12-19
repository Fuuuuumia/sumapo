package com.bitrice.sumapo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

internal val Context.presenterMemo by preferencesDataStore(name = "presenter_memo")

internal data class SavedMemo(val text: String = "", val page: Int = 0)

// 本文と表示ページを必ず同じ世代で読み書きする。
internal class MemoRepository(private val store: DataStore<Preferences>) {
    private val text = stringPreferencesKey("markdown")
    private val page = intPreferencesKey("page")

    suspend fun read(): SavedMemo {
        val data = store.data.first()
        return SavedMemo(data[text].orEmpty(), data[page] ?: 0)
    }

    suspend fun save(memo: SavedMemo) {
        store.edit {
            it[text] = memo.text
            it[page] = memo.page
        }
    }
}
