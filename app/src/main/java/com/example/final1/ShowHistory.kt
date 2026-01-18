package com.example.final1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.final1.ui.theme.PatrickHand
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ShowHistory(navController: NavController, viewModel: GameViewModel) {
    val config by viewModel.configState.collectAsState()
    val historyList by viewModel.historyList.collectAsState(initial = emptyList())
val lang = viewModel.configState.collectAsState().value.language
    val context = LocalContext.current
    Surface(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.background4),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Button(
                    onClick = {
                        navController.popBackStack()
                        if (config.isSoundOn){
                            SoundPlayer.ButtonClickSound(context)
                        }
                        },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 2.dp
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_back_24px),
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = GameTranslations.get(lang,"history"),
                    fontFamily = PatrickHand,
                    fontSize = 32.sp
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(historyList) { historyItem ->
                    HistoryItemCard(
                        score = historyItem.score,
                        mode = historyItem.mode,
                        lang=lang,
                        timestamp = historyItem.date,
                        totalLimit = historyItem.totalLimit,
                        operations = historyItem.operations,
                        id = historyItem.id,
                        difficulty = historyItem.difficulty,
                        onDeleteClick = {
                            viewModel.deleteHistoryItem(historyItem.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(score: Int, mode: String,lang:String, timestamp: Long,totalLimit:Int,operations:String,id:Int,difficulty:String,onDeleteClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSecondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$id",
                fontFamily = PatrickHand,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )


            Column() {
                Text(
                    text = GameTranslations.get(lang, "date"),
                    fontFamily = PatrickHand,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = convertMillisToDate(timestamp),
                    fontFamily = PatrickHand,
                    fontSize = 16.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = GameTranslations.get(lang, "symbols"),
                    fontFamily = PatrickHand,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(operations.filter { it in "+-*/" })} ",
                    fontFamily = PatrickHand,
                    fontSize = 14.sp,
                    letterSpacing = 10.sp,
                    fontWeight = FontWeight.Bold
                )

            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = GameTranslations.get(lang, "mode"),
                    fontFamily = PatrickHand,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$mode $difficulty",
                    fontFamily = PatrickHand,
                    fontSize = 14.sp
                )

            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = GameTranslations.get(lang, "score"),
                    fontFamily = PatrickHand,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (mode == "TIME") "$score in ${totalLimit}s" else "$score/$totalLimit",
                    fontFamily = PatrickHand,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

            }


           // println("operacje tutaj tuatj: ${operations.filter { it in "+-*/"}}")
        }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(16.dp).align(Alignment.TopEnd).padding(top = 5.dp, end = 5.dp),

                ) {
                Icon(
                    painter = painterResource(id = R.drawable.close_24px),
                    contentDescription = "Delete",
                    tint = Color(0xFFFFFFFF)
                )
            }
        }
    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd.MM.yy", Locale.getDefault())
    return formatter.format(Date(millis))
}

