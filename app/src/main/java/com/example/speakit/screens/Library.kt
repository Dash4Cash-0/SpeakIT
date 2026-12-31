package com.example.speakit.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.speakit.R
import com.example.speakit.model.CATEGORY_ALL
import com.example.speakit.model.Category
import com.example.speakit.navigation.BottomNavbar
import com.example.speakit.network.SentenceResponse
import com.example.speakit.ui.theme.SpeakITTheme
import com.example.speakit.viewmodel.LibraryViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale.getDefault

@Composable
fun Library(
    onSentenceClick: (String) -> Unit,
    viewModel: LibraryViewModel = viewModel()
) {
    val savedSentences by viewModel.sentenceList.collectAsState()
    val chosenCategory by viewModel.categoryChoice.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.loadSentences()
    }


    LibraryContent(
        savedSentences = savedSentences,
        chosenCategory = chosenCategory,
        onChosenCategory = viewModel::setCategoryChoice,
        onSentenceClick = onSentenceClick
    )


}


@Composable
fun LibraryContent(
    savedSentences: List<SentenceResponse>,
    chosenCategory: String,
    onChosenCategory: (String) -> Unit,
    onSentenceClick: (String) -> Unit
){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = stringResource(R.string.nav_library),
            modifier = Modifier.padding(6.dp),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold)
        Text(text = pluralStringResource(R.plurals.library_saved_count, savedSentences.size, savedSentences.size),
            modifier = Modifier.padding(6.dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            LibraryCategories(
                label = stringResource(R.string.library_all),
                selected = chosenCategory == CATEGORY_ALL,
                onClick = {
                    onChosenCategory(CATEGORY_ALL)
                }
            )
            Category.entries.forEach {
                category -> LibraryCategories(
                    label = stringResource(category.displayName),
                    selected = chosenCategory == category.apiName,
                    onClick = {
                        onChosenCategory(category.apiName)
                    }
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(savedSentences) { sentenceResponse ->
                val category = Category.fromStored(sentenceResponse.category)
                SavedSentenceCard(
                    sentence = sentenceResponse.sentence,
                    translation = sentenceResponse.translation,
                    category = stringResource(category.displayName).uppercase(getDefault()),
                    dateAdded = System.currentTimeMillis(),
                    onPlay = {},
                    onClick = {
                        onSentenceClick(sentenceResponse.id)
                    }

                )

            }
        }
    }

}

@Composable
private fun LibraryCategories(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
){
        TextButton(
            onClick = onClick,
            colors = ButtonDefaults.textButtonColors(
                containerColor = if(selected) Color(0xFFEA3013) else Color.White,
                contentColor = if(selected) Color.White else Color.Gray
            ),
            elevation = if (selected) null else ButtonDefaults.buttonElevation(2.dp)
        ) {
            Text(text = label,
                fontWeight = if(selected) FontWeight.ExtraBold else FontWeight.Bold)
        }
}

@Composable
private fun SavedSentenceCard(
    sentence: String,
    translation: String,
    category: String,
    dateAdded: Long,
    onClick: () -> Unit,
    onPlay: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = sentence,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = translation,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = category,
                        fontSize = 10.sp,
                        color = Color(0xFF49040A),
                        modifier = Modifier
                            .background(Color(0xFFFFCDD2).copy(alpha = 0.5f), shape = CircleShape)
                            .padding(horizontal = 10.dp)
                    )
                    Text(
                        text = formatDateAdded(dateAdded),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
            IconButton(
                onClick = onPlay,
                modifier = Modifier.padding(top = 10.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color(0xFFFFCDD2).copy(alpha = 0.5f),
                    contentColor = Color(0xFFC62828)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.library_play)
                )
            }
        }
    }

}

@Composable
private fun formatDateAdded(millis: Long): String{
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)

    return when (date) {
        today -> stringResource(R.string.library_today)
        today.minusDays(1) -> stringResource(R.string.library_yesterday)
        else -> date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
    }
}


@Preview(showBackground = true, apiLevel = 36, name = "Library preview")
@Composable
private fun LibraryPreview(){
    SpeakITTheme{
        Scaffold(
            bottomBar = {BottomNavbar(rememberNavController())}
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)){
                LibraryContent(
                    savedSentences = emptyList(),
                    chosenCategory = CATEGORY_ALL,
                    onChosenCategory = {},
                    onSentenceClick = {}
                    )
            }
        }
    }
}