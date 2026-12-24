package com.example.speakit.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.speakit.R
import com.example.speakit.components.SaveSentenceDialog
import com.example.speakit.model.Category
import com.example.speakit.model.Language
import com.example.speakit.navigation.BottomNavbar
import com.example.speakit.ui.theme.SpeakITTheme
import com.example.speakit.viewmodel.HomeViewModel

@Composable
fun Home(viewModel: HomeViewModel = viewModel()) {
    val transcription by viewModel.transcript.collectAsState()
    val translation by viewModel.translation.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val sourceLanguage by viewModel.sourceLanguage.collectAsState()
    val targetLanguage by viewModel.targetLanguage.collectAsState()
    val isSaveDialogOpen by viewModel.isSaveDialogOpen.collectAsState()
    val categoryChoice by viewModel.categoryChoice.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val context = LocalContext.current
    val isRecording by viewModel.isRecording.collectAsState()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startRecording()
        }
    }

    HomeContent(
        transcription = transcription,
        translation = translation,
        isRecording = isRecording,
        sourceLanguage = sourceLanguage,
        uiState = uiState,
        targetLanguage = targetLanguage,
        isSavedDialogOpen = isSaveDialogOpen,
        categoryChoice = categoryChoice,
        saveState = saveState,
        onCategoryChange = {
            viewModel.changeCategory(category = it)
        },
        onSaveSentenceClick = {
          viewModel.saveSentence()
        },
        onShowDialogClick = {
          viewModel.showSaveDialog()
        },
        onCloseDialogClick = {
            if (saveState != HomeViewModel.SaveState.SAVING){
                viewModel.closeSaveDialog()
            }
        },
        onMicClick = {
            if (isRecording) {
                viewModel.stopRecording()
            } else {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    viewModel.startRecording()
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    )
}

@Composable
fun HomeContent(
    transcription: String?,
    translation: String?,
    isRecording: Boolean,
    sourceLanguage: Language?,
    targetLanguage: Language?,
    categoryChoice: Category,
    isSavedDialogOpen: Boolean,
    onCategoryChange: (Category) -> Unit,
    onSaveSentenceClick: () -> Unit,
    onCloseDialogClick: () -> Unit,
    onShowDialogClick: () -> Unit,
    onMicClick: () -> Unit,
    saveState: HomeViewModel.SaveState = HomeViewModel.SaveState.NOT_SAVED,
    uiState: HomeViewModel.HomeUiState = HomeViewModel.HomeUiState.Idle
) {
        val sentenceForms = mutableListOf(
            "Example Sentence 1",
            "Example Sentence Number 2",
            "Example Sentence Again")

        Column(modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(text = stringResource(R.string.app_name), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(text = stringResource(R.string.home_day_streak, 12), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F),
                    modifier = Modifier
                        .background(
                            color = Color(0xFFFFCDD2).copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                        .padding(horizontal = 8.dp))

            }
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                ElevatedCard(
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 6.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFf8f4f4)
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text(text = sourceLanguage?.label.orEmpty(), fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFFFCDD2).copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .padding(8.dp)
                                .size(15.dp))
                        Text(text = targetLanguage?.label.orEmpty(), fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(4.dp))
                    }

                }
            }
                ElevatedCard(
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 6.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFf8f4f4)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 15.dp)
                ) {
                    Text(text = stringResource(R.string.home_you_said),
                        modifier = Modifier
                            .padding(top = 12.dp, start = 15.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = Color.Gray.copy(alpha = 0.6f))
                    val hasTranscription = !transcription.isNullOrBlank()
                    Text(
                        text = transcription?.takeUnless { it.isBlank() }
                            ?: if (isRecording) stringResource(R.string.home_listening) else stringResource(R.string.home_prompt),
                        color = if (hasTranscription) {
                            Color.Black
                        } else {
                            Color.Black.copy(alpha = 0.6f)
                        },
                        modifier = Modifier.padding(16.dp),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (uiState is HomeViewModel.HomeUiState.Error) {
                        Text(
                            stringResource(uiState.messageRes),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        )
                    }
                }
            var expanded by remember { mutableStateOf(false) }
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFf8f4f4)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 15.dp)
                    .clickable(
                        onClick = { expanded = !expanded }
                    )

            ) {
                Column(
                    modifier = Modifier.padding(5.dp)

                ) {
                    Text(
                        text = pluralStringResource(R.plurals.home_also_try_forms, sentenceForms.size, sentenceForms.size),
                        modifier = Modifier.padding(8.dp)
                    )
                    if (expanded) {
                        sentenceForms.forEach { sentence ->
                            Text(sentence)
                        }
                    }
                }

            }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                ) {

                    if(!transcription.isNullOrBlank() &&
                        !translation.isNullOrBlank() &&
                        sourceLanguage != null &&
                        targetLanguage != null) {

                        when(saveState){
                            HomeViewModel.SaveState.SAVED -> Text(text = stringResource(R.string.home_saved))
                            else -> ElevatedButton(onClick = onShowDialogClick) {
                                        Text(text = stringResource(R.string.home_saveSentence))
                                    }
                        }

                    }else{
                        Text(text = if(isRecording) stringResource(R.string.home_listening_tap_to_stop) else stringResource(R.string.home_tap_and_say),
                            modifier = Modifier.padding(top = 20.dp) )
                    }

                    val micButtonScale by animateFloatAsState(
                        targetValue = if (isRecording) 0.9f else 1f,
                        label = "micButtonScale"
                    )
                    val micButtonElevation by animateDpAsState(
                        targetValue = if (isRecording) 0.dp else 8.dp,
                        label = "micButtonElevation"
                    )
                    val micButtonColor by animateColorAsState(
                        targetValue = if (isRecording) Color(0xFFB71C1C) else Color(0xFFdd2b0f),
                        label = "micButtonColor"
                    )
                    Button(
                        onClick = onMicClick,
                        modifier = Modifier
                            .padding(bottom = 5.dp)
                            .size(60.dp)
                            .graphicsLayer(scaleX = micButtonScale, scaleY = micButtonScale),
                        colors = ButtonDefaults.buttonColors(containerColor = micButtonColor),
                        border = BorderStroke(1.dp, Color.Red),
                        contentPadding = PaddingValues(0.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = micButtonElevation,
                            pressedElevation = 0.dp
                        )
                    ) {
                        Icon(
                            painter = if (isRecording) rememberVectorPainter(Icons.Default.Stop) else rememberVectorPainter(Icons.Default.Mic),
                            contentDescription = if (isRecording) stringResource(R.string.home_stop_recording) else stringResource(R.string.home_start_recording),
                            modifier = Modifier.size(25.dp)
                        )

                    }
                }
            if (isSavedDialogOpen &&
                !transcription.isNullOrBlank() &&
                !translation.isNullOrBlank() &&
                sourceLanguage != null &&
                targetLanguage != null) {
                SaveSentenceDialog(
                    onDismissRequest = onCloseDialogClick,
                    onSaveRequest = onSaveSentenceClick,
                    onCategoryChange = onCategoryChange,
                    spokenLanguage = sourceLanguage,
                    targetLanguage = targetLanguage,
                    confirmText = stringResource(R.string.home_saveDialog_confirm),
                    dismissText = stringResource(R.string.home_saveDialog_dismiss),
                    sentence = transcription,
                    translation = translation,
                    category = categoryChoice,
                    saveState = saveState

                )
            }
        }
}



@Preview(showBackground = true, apiLevel = 36, name = "With Nav Bar")
@Composable
private fun HomeWithNavBarPreview() {
    SpeakITTheme {
        Scaffold(
            bottomBar = { BottomNavbar(rememberNavController()) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                HomeContent(
                    transcription = null,
                    isRecording = false,
                    sourceLanguage = Language.ENGLISH,
                    targetLanguage = Language.ITALIAN,
                    onMicClick = {},
                    uiState = HomeViewModel.HomeUiState.Idle,
                    isSavedDialogOpen = false,
                    categoryChoice = Category.GENERAL,
                    translation = null,
                    onShowDialogClick = {},
                    onSaveSentenceClick = {},
                    onCloseDialogClick = {},
                    onCategoryChange = {}
                )
            }
        }
    }
}