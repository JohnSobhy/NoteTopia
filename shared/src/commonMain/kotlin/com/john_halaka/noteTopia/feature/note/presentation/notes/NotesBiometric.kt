package com.john_halaka.noteTopia.feature.note.presentation.notes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.john_halaka.noteTopia.core.presentation.ObserveAsEvents
import com.john_halaka.noteTopia.core.presentation.resolveAsString
import com.john_halaka.noteTopia.feature.lock.BiometricResult
import com.john_halaka.noteTopia.feature.lock.LaunchBiometricEnrollment
import com.john_halaka.noteTopia.feature.lock.rememberBiometricPromptManager
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.lock_note
import notetopia.shared.generated.resources.please_authenticate_to_lock_the_note
import notetopia.shared.generated.resources.please_authenticate_to_unlock_the_note
import notetopia.shared.generated.resources.unlock_note
import org.jetbrains.compose.resources.stringResource

/**
 * Subscribes to [NotesViewModel.events] and the biometric manager's result flow, and routes them to
 * the right side-effect. Owns the pending-request + enrollment-trigger state. Used by all four
 * notes-list Roots (Notes, Favorites, Locked, Deleted) so they all behave identically for biometric
 * + snackbar + navigation.
 *
 * Locking *and* unlocking both require biometric authorization. Locking additionally fires the
 * enrollment prompt when biometric isn't set up — otherwise the user could lock a note they could
 * never recover.
 */
@Composable
fun WireNotesEventsAndBiometric(
    viewModel: NotesViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateToNoteDetail: (noteId: Int, noteColor: Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val biometricManager = rememberBiometricPromptManager()
    var pendingRequest by remember { mutableStateOf<Pair<Note, BiometricIntent>?>(null) }
    var triggerEnrollment by remember { mutableStateOf(false) }

    val unlockTitle = stringResource(Res.string.unlock_note)
    val unlockDescription = stringResource(Res.string.please_authenticate_to_unlock_the_note)
    val lockTitle = stringResource(Res.string.lock_note)
    val lockDescription = stringResource(Res.string.please_authenticate_to_lock_the_note)

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is NotesEvent.ShowSnackbar -> {
                scope.launch { snackbarHostState.showSnackbar(event.message.resolveAsString()) }
            }
            is NotesEvent.NavigateToNoteDetail ->
                onNavigateToNoteDetail(event.noteId, event.noteColor)
            is NotesEvent.RequestBiometric -> {
                pendingRequest = event.note to event.intent
                val isLock = event.intent == BiometricIntent.LockNote
                biometricManager.showBiometricPrompt(
                    title = if (isLock) lockTitle else unlockTitle,
                    description = if (isLock) lockDescription else unlockDescription,
                )
            }
        }
    }

    ObserveAsEvents(biometricManager.promptResults) { result ->
        when (result) {
            BiometricResult.AuthenticationSuccess -> {
                pendingRequest?.let { (note, intent) ->
                    viewModel.onAction(NotesAction.OnBiometricSuccess(note, intent))
                }
                pendingRequest = null
                triggerEnrollment = false
            }
            BiometricResult.AuthenticationNotSet -> triggerEnrollment = true
            is BiometricResult.AuthenticationError,
            BiometricResult.AuthenticationFailed,
            BiometricResult.HardwareUnavailable,
            BiometricResult.FeatureUnavailable -> {
                pendingRequest = null
            }
        }
    }

    LaunchBiometricEnrollment(enroll = triggerEnrollment)
}
