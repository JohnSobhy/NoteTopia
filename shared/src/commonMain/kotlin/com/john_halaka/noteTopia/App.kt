package com.john_halaka.noteTopia

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.john_halaka.noteTopia.data.database.NoteDatabase
import com.john_halaka.noteTopia.feature.note.data.preferences.PreferencesRepository
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

private data class DbSnapshot(
    val activeNotes: Int,
    val deletedNotes: Int,
    val favouriteNotes: Int,
    val lockedNotes: Int,
    val todos: Int,
    val noteColors: Int,
    val error: String? = null,
)

private data class PrefsSnapshot(
    val noteOrderLabel: String,
    val viewTypeLabel: String,
    val error: String? = null,
)

@Composable
fun App() {
    val db: NoteDatabase = koinInject()
    val prefs: PreferencesRepository = koinInject()

    // Forces Room to open the legacy DB file on first composition (App Inspector needs an open
    // connection). Schema mismatches surface as the snapshot's `error` field.
    val dbSnapshot by produceState<DbSnapshot?>(initialValue = null, db) {
        value = try {
            DbSnapshot(
                activeNotes = db.noteDao.getNotes().first().size,
                deletedNotes = db.noteDao.getDeletedNotes().first().size,
                favouriteNotes = db.noteDao.getFavouriteNotes().first().size,
                lockedNotes = db.noteDao.getLockedNotes().first().size,
                todos = db.todoDao.getAllTodos().first().size,
                noteColors = db.noteColorDao.getAll().size,
            )
        } catch (t: Throwable) {
            DbSnapshot(0, 0, 0, 0, 0, 0, error = "${t::class.simpleName}: ${t.message}")
        }
    }

    // First read of DataStore — also triggers the SharedPreferencesMigration from legacy MyPrefs
    // if it hasn't run yet. Verify the values match what the legacy app shows.
    val prefsSnapshot by produceState<PrefsSnapshot?>(initialValue = null, prefs) {
        value = try {
            val noteOrder = prefs.noteOrder.first()
            val viewType = prefs.viewType.first()
            PrefsSnapshot(
                noteOrderLabel = "${noteOrder::class.simpleName} / ${noteOrder.orderType}",
                viewTypeLabel = viewType.name,
            )
        } catch (t: Throwable) {
            PrefsSnapshot("?", "?", error = "${t::class.simpleName}: ${t.message}")
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        ) {
            Text("NoteTopia — Debug", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            Text("Room DB", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            val s = dbSnapshot
            when {
                s == null -> Text("Opening database…")
                s.error != null -> Text("ERROR: ${s.error}", color = MaterialTheme.colorScheme.error)
                else -> {
                    Text("Legacy DB opened in place ✓")
                    Text("Active notes:   ${s.activeNotes}")
                    Text("Deleted notes:  ${s.deletedNotes}")
                    Text("Favourite notes: ${s.favouriteNotes}")
                    Text("Locked notes:   ${s.lockedNotes}")
                    Text("Todos:          ${s.todos}")
                    Text("Note colors:    ${s.noteColors}")
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Preferences (DataStore)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            val p = prefsSnapshot
            when {
                p == null -> Text("Reading prefs…")
                p.error != null -> Text("ERROR: ${p.error}", color = MaterialTheme.colorScheme.error)
                else -> {
                    Text("Note order: ${p.noteOrderLabel}")
                    Text("View type:  ${p.viewTypeLabel}")
                }
            }
        }
    }
}
