package com.example.speakit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.speakit.model.Category
import com.example.speakit.model.Language
import com.example.speakit.ui.theme.SpeakITTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle

@Composable
fun SaveSentenceDialog(
    onDismissRequest: () -> Unit,
    onSaveRequest: () -> Unit,
    onCategoryChange: (Category) -> Unit,
    spokenLanguage: Language,
    targetLanguage: Language,
    confirmText: String,
    dismissText: String,
    sentence: String,
    translation: String,
    category: Category
) {
    Dialog(onDismissRequest = {onDismissRequest()}) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column (
                modifier = Modifier.padding(8.dp)
            ) {
                Text(text = "Save Sentence?",
                    fontSize = 20.sp)

                Text(text = "You said this in ${spokenLanguage.label}")
                Text(text = sentence)
                Text(text = "Translated into ${targetLanguage.label}")
                Text(text = translation)

                var expanded by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ){
                    Button(
                        onClick = {expanded = !expanded}
                    ) {
                        Text(text = "Category: ${stringResource(category.displayName)}")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {expanded = false}
                    ) {
                        Category.entries.forEach {
                            category -> DropdownMenuItem(
                                text = {Text(text = stringResource(category.displayName))},
                                onClick = {onCategoryChange(category); expanded = false}
                            )
                        }
                    }
                }




                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ElevatedButton(
                        onClick = onSaveRequest,
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 8.dp
                        )
                    ) {
                        Text(text = confirmText)
                    }

                    ElevatedButton(
                        onClick = onDismissRequest,
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 8.dp
                        )
                    ) {
                        Text(text = dismissText)
                    }
                }

            }
        }
    }

}



@Preview(showBackground = true)
@Composable
private fun DialogExample(){
    SpeakITTheme{
        SaveSentenceDialog(
            onDismissRequest = {},
            onSaveRequest = {},
            onCategoryChange = {},
            confirmText = "Save",
            dismissText = "Cancel",
            sentence = "This is just a test sentence",
            translation = "Det här är bara en test mening",
            spokenLanguage = Language.ENGLISH,
            targetLanguage = Language.ITALIAN,
            category = Category.GENERAL
        )
    }
}