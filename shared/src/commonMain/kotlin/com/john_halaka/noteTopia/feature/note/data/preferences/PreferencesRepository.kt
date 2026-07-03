package com.john_halaka.noteTopia.feature.note.data.preferences

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.core.DataStore
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.OrderType
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Reactive user preferences for note display. Replaces the legacy synchronous
 * `PreferencesManager` (which was EncryptedSharedPreferences-backed, instantiated per-screen,
 * and only read on `LaunchedEffect`). The new contract is async, Flow-based, and a Koin
 * singleton — callers no longer `remember { PreferencesManager(context) }`.
 *
 * Key names match the legacy `MyPrefs` strings so the Android migration
 * (`SharedPreferencesMigration` in `:androidApp`/`:shared` androidMain) maps fields 1:1.
 */
interface PreferencesRepository {
    val noteOrder: Flow<NoteOrder>
    val viewType: Flow<ViewType>

    suspend fun setNoteOrder(order: NoteOrder)
    suspend fun setViewType(type: ViewType)
}

internal class DefaultPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    override val noteOrder: Flow<NoteOrder> = dataStore.data
        .map { prefs ->
            val orderStr = prefs[NOTE_ORDER_KEY] ?: "Date"
            val orderTypeStr = prefs[ORDER_TYPE_KEY] ?: "Descending"
            NoteOrder.fromString(orderStr, OrderType.fromString(orderTypeStr))
        }
        .distinctUntilChanged()

    override val viewType: Flow<ViewType> = dataStore.data
        .map { prefs -> ViewType.fromString(prefs[VIEW_TYPE_KEY]) }
        .distinctUntilChanged()

    override suspend fun setNoteOrder(order: NoteOrder) {
        dataStore.edit { prefs ->
            prefs[NOTE_ORDER_KEY] = order.toString()
            prefs[ORDER_TYPE_KEY] = order.orderType.toString()
        }
    }

    override suspend fun setViewType(type: ViewType) {
        dataStore.edit { prefs ->
            prefs[VIEW_TYPE_KEY] = type.name
        }
    }
}

internal val NOTE_ORDER_KEY = stringPreferencesKey("note_order")
internal val ORDER_TYPE_KEY = stringPreferencesKey("order_type")
internal val VIEW_TYPE_KEY = stringPreferencesKey("viewPreference")
