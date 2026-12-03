package com.example.speakit.components

import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.speakit.R
import com.example.speakit.model.Language

@Composable
fun LanguageSettingRow(
    label: String,
    language: Language?,
    onChangeClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Text(text = "$label  ${language?.label.orEmpty()}",
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(10.dp))
        TextButton(colors = ButtonDefaults.textButtonColors(
            containerColor = Color(0xFFFFCDD2).copy(alpha = 0.5f),
            contentColor =  Color.Red
        ),
            onClick = onChangeClick ) { Text(stringResource(R.string.settings_change)) }
    }

}
@Composable
fun ChangeLanguageDialog(
    title: String,
    onDismiss: () -> Unit,
    onSelect:(Language) -> Unit
){
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp). verticalScroll(rememberScrollState())) {
                Text(text = title, fontWeight = FontWeight.Bold)
                Language.entries.forEach { lang ->
                    TextButton(onClick = {onSelect(lang); onDismiss()}) { Text(lang.label) }
                }
            }
        }
    }

}