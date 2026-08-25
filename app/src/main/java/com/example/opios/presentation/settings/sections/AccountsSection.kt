package com.example.opios.presentation.settings.sections

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.School
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opios.R
import com.example.opios.presentation.settings.components.SettingsActionItem
import com.example.opios.presentation.settings.components.SettingsGroup

@Composable
fun AccountsSection(
    vuzConnected: Boolean,
    driveConnected: Boolean,
    moodleConnected: Boolean,
    onVuzClick: () -> Unit,          // для привязки вуза
    onDriveClick: () -> Unit,        // для привязки Drive
    onMoodleClick: () -> Unit,       // для привязки Moodle
    onUnlinkVuz: () -> Unit,         // для отвязки вуза
    onUnlinkDrive: () -> Unit,       // для отвязки Drive
    onUnlinkMoodle: () -> Unit       // для отвязки Moodle
) {
    // Состояние для диалога: какой аккаунт отвязываем (null - диалог закрыт)
    var accountToUnlink by remember { mutableStateOf<AccountType?>(null) }

    SettingsGroup(title = "Аккаунты и вход") {
        SettingsActionItem(
            label = "Аккаунт вуза (ПетрГУ)",
            actionText = if (vuzConnected) "Подключён ✓" else "Привязать",
            onClick = {
                if (vuzConnected) {
                    accountToUnlink = AccountType.VUZ
                } else {
                    onVuzClick()
                }
            },
            icon = Icons.Filled.School
        )
        SettingsActionItem(
            label = "Google Drive",
            actionText = if (driveConnected) "Подключён ✓" else "Привязать",
            onClick = {
                if (driveConnected) {
                    accountToUnlink = AccountType.DRIVE
                } else {
                    onDriveClick()
                }
            },
            icon = Icons.Filled.Cloud
        )
        SettingsActionItem(
            label = "Moodle",
            actionText = if (moodleConnected) "Подключён ✓" else "Привязать",
            onClick = {
                if (moodleConnected) {
                    accountToUnlink = AccountType.MOODLE
                } else {
                    onMoodleClick()
                }
            },
            icon = Icons.AutoMirrored.Filled.LibraryBooks
        )
    }

    // Диалог подтверждения отвязки
    if (accountToUnlink != null) {
        Dialog(
            onDismissRequest = { accountToUnlink = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { accountToUnlink = null },
                title = { androidx.compose.material3.Text("Отвязать аккаунт?") },
                text = { androidx.compose.material3.Text("Вы уверены, что хотите отвязать аккаунт? Данные, связанные с ним, будут удалены с устройства.") },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            when (accountToUnlink) {
                                AccountType.VUZ -> onUnlinkVuz()
                                AccountType.DRIVE -> onUnlinkDrive()
                                AccountType.MOODLE -> onUnlinkMoodle()
                                null -> {}
                            }
                            accountToUnlink = null
                        }
                    ) {
                        androidx.compose.material3.Text("Отвязать")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { accountToUnlink = null }
                    ) {
                        androidx.compose.material3.Text("Отмена")
                    }
                }
            )
        }
    }
}

// Перечисление типов аккаунтов для диалога
private enum class AccountType {
    VUZ, DRIVE, MOODLE
}