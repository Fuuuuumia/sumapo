package com.bitrice.sumapo.data

import android.content.Context

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Context に「settings」という名前の DataStore をつくる
private val Context.dataStore by preferencesDataStore(name = "settings")

class AutoConnectStore(private val context: Context) {
    private val key = stringPreferencesKey("auto_connect_address")

    //保存されているアドレスを取得
    val address: Flow<String?> = context.dataStore.data.map{
        it[key]
    }

    //保存する(suspendでActivityを停止せずにRW)
    suspend fun set(address: String?){
        context.dataStore.edit{
            if(address == null) {
                it.remove(key)
            } else {
                it[key] = address
            }
        }
    }

}