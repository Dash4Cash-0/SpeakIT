package com.example.speakit.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.speakit.R
import com.example.speakit.components.ChangeLanguageDialog
import com.example.speakit.components.FormScreen
import com.example.speakit.components.LanguageSettingRow
import com.example.speakit.components.WarningDialog
import com.example.speakit.model.Language
import com.example.speakit.navigation.BottomNavbar
import com.example.speakit.ui.theme.SpeakITTheme
import com.example.speakit.viewmodel.SettingsViewModel

private enum class LanguageDialog{Source, Target}
@Composable
fun Settings(viewModel: SettingsViewModel = viewModel(),
             onLogoutSuccess: () -> Unit) {

    val sourceLanguage by viewModel.sourceLanguage.collectAsState()
    val targetLanguage by viewModel.targetLanguage.collectAsState()
    val autoPlayTranslation by viewModel.autoPlayTranslation.collectAsState()
    val autoSaveSentence by viewModel.autoSaveSentence.collectAsState()
    val suggestForms by viewModel.suggestForms.collectAsState()
    val dailyPracticeReminder by viewModel.dailyPracticeReminder.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val uiState by viewModel.uiState.collectAsState()


    SettingsContent(
        sourceLanguage = sourceLanguage,
        targetLanguage = targetLanguage,
        autoPlayTranslation = autoPlayTranslation,
        autoSaveSentence = autoSaveSentence,
        suggestForms = suggestForms,
        dailyPracticeReminder = dailyPracticeReminder,
        onAutoPlaySwitch = viewModel::setAutoPlayTranslation,
        onAutoSaveSentenceSwitch = viewModel::setAutoSaveSentence,
        onSuggestFormsSwitch = viewModel::setSuggestForms,
        onDailyPracticeSwitch = viewModel::setDailyPracticeReminder,
        onSourceLanguageChange = viewModel::setSourceLanguage,
        onTargetLanguageChange = viewModel::setTargetLanguage,
        playbackSpeed = playbackSpeed,
        onPlaybackSpeedClick = viewModel::setPlaybackSpeed,
        onLogout = { viewModel.signOutUser(onLogoutSuccess) },
        uiState = uiState
    )

}

@Composable
fun SettingsContent(
    sourceLanguage: Language?,
    targetLanguage: Language?,
    autoPlayTranslation: Boolean,
    autoSaveSentence: Boolean,
    suggestForms: Boolean,
    dailyPracticeReminder: Boolean,
    onAutoPlaySwitch: (Boolean) -> Unit,
    onAutoSaveSentenceSwitch: (Boolean) -> Unit,
    onSuggestFormsSwitch: (Boolean) -> Unit,
    onDailyPracticeSwitch: (Boolean) -> Unit,
    onSourceLanguageChange: (Language) -> Unit,
    onTargetLanguageChange: (Language) -> Unit,
    playbackSpeed: Float,
    onPlaybackSpeedClick: (Float) -> Unit,
    onLogout: () -> Unit,
    uiState: SettingsViewModel.SettingsUiState

){
    FormScreen {
        val isLoading = uiState is SettingsViewModel.SettingsUiState.Loading
        var openDialog by remember { mutableStateOf<LanguageDialog?>(null) }
        var showLogoutDialog by remember { mutableStateOf(false) }

            Text(
                text = stringResource(R.string.nav_settings),
                modifier = Modifier.padding(6.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                )
            ) {

                LanguageSettingRow(
                    label = stringResource(R.string.settings_speaking),
                    language = sourceLanguage,
                    onChangeClick = { openDialog = LanguageDialog.Source }
                )
                LanguageSettingRow(
                    label = stringResource(R.string.settings_learning),
                    language = targetLanguage,
                    onChangeClick = { openDialog = LanguageDialog.Target }
                )
                when (openDialog) {
                    LanguageDialog.Source -> ChangeLanguageDialog(
                        title = stringResource(R.string.settings_change_spoken_language),
                        onDismiss = { openDialog = null },
                        onSelect = { lang ->
                            onSourceLanguageChange(lang)
                            openDialog = null
                        }
                    )

                    LanguageDialog.Target -> ChangeLanguageDialog(
                        title = stringResource(R.string.settings_change_learning_language),
                        onDismiss = { openDialog = null },
                        onSelect = { lang ->
                            onTargetLanguageChange(lang)
                            openDialog = null
                        }
                    )

                    null -> Unit
                }

            }
            ElevatedCard(
                modifier = Modifier.padding(top = 10.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                )
            ) {
                Text(
                    text = stringResource(R.string.settings_playback_speed),
                    modifier = Modifier
                        .padding(top = 12.dp, start = 15.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(0.5f, 0.7f, 1f, 1.3f).forEach { speed ->
                        SpeedButtons(
                            label = "${speed}x",
                            selected = speed == playbackSpeed,
                            onClick = { onPlaybackSpeedClick(speed) }
                        )
                    }
                }
            }

            ElevatedCard(
                modifier = Modifier.padding(top = 10.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                )
            ) {
                SettingsSwitches(
                    stringResource(R.string.settings_auto_play_translation),
                    autoPlayTranslation,
                    onAutoPlaySwitch
                )
                SettingsSwitches(
                    stringResource(R.string.settings_save_every_sentence),
                    autoSaveSentence,
                    onAutoSaveSentenceSwitch
                )
                SettingsSwitches(
                    stringResource(R.string.settings_suggest_related_forms),
                    suggestForms,
                    onSuggestFormsSwitch
                )
                SettingsSwitches(
                    stringResource(R.string.settings_daily_practice_reminder),
                    dailyPracticeReminder,
                    onDailyPracticeSwitch
                )

            }
            Spacer(modifier = Modifier.weight(1.004f))
            when(uiState){
                is SettingsViewModel.SettingsUiState.Error -> Text(
                    text = stringResource(uiState.messageRes),
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                else -> {}
            }
            ElevatedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp
                ),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC62828),
                    contentColor = Color.White
                ),
                onClick = {
                    showLogoutDialog = true
                },
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading){
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current
                        )
                    }else{
                        Text(
                            text = stringResource(R.string.settings_logout),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null
                        )
                    }
                }
            }
            if (showLogoutDialog) {
                WarningDialog(
                    icon = Icons.Default.Warning,
                    dialogTitle = stringResource(R.string.settings_logout_dialog_title),
                    dialogText = stringResource(R.string.settings_logout_dialog_text),
                    confirmText = stringResource(R.string.settings_logout_dialog_confirm),
                    dismissText = stringResource(R.string.settings_logout_dialog_dismiss),
                    onConfirmation = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    onDismissRequest = { showLogoutDialog = false }
                )
            }
        }
    }

@Composable
private fun SpeedButtons(
    label: String,
    selected: Boolean,
    onClick: () -> Unit){
    TextButton(
        modifier = Modifier.padding(vertical = 8.dp),
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            containerColor = if(selected) Color(0xFFFFCDD2).copy(alpha = 0.5f) else Color.Transparent,
            contentColor = if(selected) Color.Red else Color.Unspecified
        )
    ) {
        Text(text = label,
            fontWeight = if(selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun SettingsSwitches(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit){
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(10.dp)
    ) {
        Text(text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
        Switch(
            checked = checked,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Color.Red,
                uncheckedTrackColor = Color.Gray,
                uncheckedThumbColor = Color.White
            ),
            onCheckedChange = null
        )
    }
}

@Preview(showBackground = true, apiLevel = 36, name = "Settings preview")
@Composable
fun SettingsPreview(){
    SpeakITTheme{
        Scaffold(
            bottomBar = {BottomNavbar(rememberNavController())}
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)){
                SettingsContent(
                    sourceLanguage = Language.ENGLISH,
                    targetLanguage = Language.ITALIAN,
                    autoPlayTranslation = true,
                    autoSaveSentence = false,
                    suggestForms = false,
                    dailyPracticeReminder = true,
                    onSourceLanguageChange = {},
                    onTargetLanguageChange = {},
                    playbackSpeed = 1f,
                    onPlaybackSpeedClick = {},
                    onAutoPlaySwitch = {},
                    onAutoSaveSentenceSwitch = {},
                    onSuggestFormsSwitch = {},
                    onDailyPracticeSwitch = {},
                    onLogout = {},
                    uiState = SettingsViewModel.SettingsUiState.Idle
                )
            }
        }
    }
}
