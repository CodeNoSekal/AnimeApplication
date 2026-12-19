package com.dmitry.yume.presentation.screens.profile.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.presentation.screens.profile.components.AvatarCropDialog

@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state) {
        EditProfileViewState.Closed ->
            LaunchedEffect(Unit) { onBackClick() }

        is EditProfileViewState.Editing -> {
            var uri by remember { mutableStateOf<Uri?>(null) }
            var confirm by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri = it }
            uri?.let {
                AvatarCropDialog(
                    uri = it, onDismiss = { uri = null },
                    onCropped = { bytes -> uri = null; viewModel.uploadAvatar(bytes) },
                    onError = { error -> uri = null; viewModel.reportError(error) }
                )
            }
            if (confirm) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { confirm = false },
                    title = { Text("Удалить фото профиля?") },
                    confirmButton = {
                        TextButton(onClick = { confirm = false; viewModel.removeAvatar() }) { Text("Удалить") }
                    },
                    dismissButton = { TextButton(onClick = { confirm = false }) { Text("Отмена") } }
                )
            }
            EditProfileContent(
                onChangePhoto = { picker.launch("image/*") },
                onDeletePhoto = { confirm = true },
                onBackClick = onBackClick,
                form = (state as EditProfileViewState.Editing).form,
                onDisplayNameChange = viewModel::onDisplayNameChange,
                onUsernameChange = viewModel::onUsernameChange,
                suggestUsername = viewModel::suggestUsername,
                save = viewModel::save
            )
        }
    }
}
