package com.bitrice.sumapo.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferencesSerializer
import java.io.File
import okio.FileSystem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PresenterStorageTest {
    @get:Rule val folder = TemporaryFolder()

    private suspend fun openStores(block: suspend (SettingsStore, MemoRepository) -> Unit) {
        val job = Job()
        val scope = CoroutineScope(Dispatchers.IO + job)
        // Windows の File.renameTo は既存ファイルを置換できないため、Okio の atomicMove を使う。
        fun store(name: String) = PreferenceDataStoreFactory.create(
            storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
                File(folder.root, "$name.preferences_pb").toOkioPath()
            },
            scope = scope,
        )
        try {
            block(SettingsStore(store("settings")), MemoRepository(store("memo")))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun settingsAndMemoSurviveReopeningFiles() = runBlocking {
        val settings = PresenterSettings("CANVA", true, "LEFT", false, 1.5f, false, false)
        val memo = SavedMemo("# 挨拶\nこんにちは\n# 本題\n- 発表", 1)
        openStores { preferences, repository ->
            assertEquals(PresenterSettings(), preferences.read())
            assertEquals(SavedMemo(), repository.read())
            preferences.save(settings)
            repository.save(memo)
        }
        openStores { preferences, repository ->
            assertEquals(settings, preferences.read())
            assertEquals(memo, repository.read())
            repository.save(SavedMemo())
        }
        openStores { preferences, repository ->
            assertEquals(settings, preferences.read())
            assertEquals(SavedMemo(), repository.read())
        }
    }
}
