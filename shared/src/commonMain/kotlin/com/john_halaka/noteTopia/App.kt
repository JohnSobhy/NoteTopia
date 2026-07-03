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

@Composable
fun App() {
    val db: NoteDatabase = koinInject()

    // Force Room to actually open the legacy DB file on first composition. App Inspector only
    // sees an open DB, so without this the inspector shows "db is closed" even though the file
    // exists on disk. Errors (e.g. schema mismatch) surface as the snapshot's `error` field.
    val snapshot by produceState<DbSnapshot?>(initialValue = null, db) {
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
            DbSnapshot(
                activeNotes = 0,
                deletedNotes = 0,
                favouriteNotes = 0,
                lockedNotes = 0,
                todos = 0,
                noteColors = 0,
                error = "${t::class.simpleName}: ${t.message}",
            )
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        ) {
            Text("NoteTopia — DB Debug", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            val s = snapshot
            when {
                s == null -> Text("Opening database…")
                s.error != null -> Text("ERROR opening DB:\n${s.error}", color = MaterialTheme.colorScheme.error)
                else -> {
                    Text("Legacy DB opened in place ✓", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Text("Active notes:   ${s.activeNotes}")
                    Text("Deleted notes:  ${s.deletedNotes}")
                    Text("Favourite notes: ${s.favouriteNotes}")
                    Text("Locked notes:   ${s.lockedNotes}")
                    Text("Todos:          ${s.todos}")
                    Text("Note colors:    ${s.noteColors}")
                }
            }
        }
    }
}
