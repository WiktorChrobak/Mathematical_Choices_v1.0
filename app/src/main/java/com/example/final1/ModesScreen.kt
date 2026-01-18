package com.example.final1

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.final1.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonColors
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.final1.ui.theme.PatrickHand
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
@Composable
fun ModesScreen(navController: NavController, viewModel: GameViewModel) {
    val context = LocalContext.current
    val config by viewModel.configState.collectAsState()
    var showCustomDialog by remember { mutableStateOf(false) }
    val lang = config.language
    var customButtonText by remember {
        mutableStateOf(GameTranslations.get(lang, "custom"))
    }
    if (config.isMusicOn) {
        LaunchedEffect(Unit) {
            SoundPlayer.playMenuMusic(context)
        }
    }else{
        SoundPlayer.stopMenuMusic()
    }

    if (showCustomDialog) {
        CustomValueDialog(
            lang = lang,
            config = config,
            onDismiss = { showCustomDialog = false },
            onConfirm = { value ->
                viewModel.setCustomLimit(value)
                customButtonText = value.toString()
                showCustomDialog = false
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Image(
            painter = painterResource(id = R.drawable.background4),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .systemBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Button(
                    onClick = { navController.popBackStack()
                        if(config.isSoundOn){
                            SoundPlayer.ButtonClickSound(context)
                        }
                              },
                    //modifier = Modifier.size(width = 60.dp, height = 60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 15.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_back_24px),
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    if(config.screenMode==ScreenMode.SINGLE_PLAYER){
                        GameTranslations.get(lang,"single_player")
                    }
                    else{
                        GameTranslations.get(lang,"two_player")
                    }
                    ,fontFamily = PatrickHand, fontSize = 40.sp,
                    //text = config.screenMode.name.replace("_", " "), fontFamily = PatrickHand, fontSize = 40.sp,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 25.dp),
                    color = Color.Black
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                //    .background(Color.LightGray.copy(alpha = 0.3f)),

                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"time"),
                    onClick = { viewModel.setMainMode(MainMode.TIME) },
                    isSelected = config.mainMode == MainMode.TIME
                )
                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"round"),
                    onClick = { viewModel.setMainMode(MainMode.ROUNDS) },
                    isSelected = config.mainMode == MainMode.ROUNDS
                )
                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"Fun"),
                    onClick = { viewModel.setMainMode(MainMode.FOR_FUN) },
                    isSelected = config.mainMode == MainMode.FOR_FUN
                )
                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"endless"),
                    onClick = { viewModel.setMainMode(MainMode.ENDLESS) },
                    isSelected = config.mainMode == MainMode.ENDLESS
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            CustomizationArea(
                config = config,
                mode = config.mainMode,lang=config.language,customButtonText=customButtonText,
                currentSelection = config.personalizationButton,
                onSelectionChanged = { newValue ->
                    if(newValue==PersonalizationValues.TIME_CUSTOM||newValue==PersonalizationValues.ROUNDS_CUSTOM){
                    showCustomDialog=true
                    }
                    else{
                        viewModel.setPersonalization(newValue)

                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
            OperationChoices(
                lang=config.language,
                config = config,
                selectedOperations = config.operations,
                onOperationToggle = { op -> viewModel.toggleOperation(op) }
            )
            Spacer(modifier = Modifier.height(40.dp))



            val isGameReady = config.mainMode != MainMode.NONE && config.operations.isNotEmpty() && (config.gameLimit > 0 || config.mainMode == MainMode.ENDLESS) && config.difficulty != Difficulty.NONE





            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly

                ) {

                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"easy"),
                    onClick = { viewModel.setDifficulty(Difficulty.EASY)},
                    isSelected = config.difficulty == Difficulty.EASY
                )
                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"medium"),
                    onClick = { viewModel.setDifficulty(Difficulty.MEDIUM)},
                    isSelected = config.difficulty == Difficulty.MEDIUM
                )
                ModeButton(
                    config = config,
                    text = GameTranslations.get(lang,"hard"),
                    onClick = { viewModel.setDifficulty(Difficulty.HARD)},
                    isSelected = config.difficulty == Difficulty.HARD
                )
            }


            Spacer(modifier = Modifier.weight(1f))
            Button(
                enabled = isGameReady,
                onClick = {
                    navController.navigate(Destinations.GAMEPLAY_SCREEN)
                    if(config.isSoundOn){
                        SoundPlayer.ButtonClickSound(context)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors =  ButtonDefaults.buttonColors(
                    containerColor =MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Text(text = GameTranslations.get(lang,"go_gameplay"),fontFamily = PatrickHand,fontSize = 30.sp)

            }
        }
    }
}


@Composable
fun ModeButton(text: String, onClick: () -> Unit,config: GameConfig, isSelected: Boolean, modifier: Modifier = Modifier,context: Context = LocalContext.current) {
    Button(
        onClick ={
            onClick()
            if(config.isSoundOn){
                SoundPlayer.ButtonClickSound(context)
            }
        },
        modifier = Modifier.padding(2.dp).height(50.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 5.dp,
            pressedElevation = 2.dp
        ),
        colors = if (isSelected) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        }
    ) {
        AutoResizedText(text = text, style = TextStyle( fontFamily = PatrickHand, fontSize = 30.sp))
    }
}
val TextShadowColor = Color.Gray.copy(alpha = 0.5f)
@Composable
fun CustomizationArea(
    mode: MainMode,lang:String,customButtonText:String,
    currentSelection: PersonalizationValues,
    config: GameConfig,
    onSelectionChanged: (PersonalizationValues) -> Unit
) {
    when (mode) {
        MainMode.TIME -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Text(GameTranslations.get(lang,"time_limit"), fontFamily = PatrickHand,fontSize = 35.sp,color = Color.Black,style = TextStyle(
                    shadow = Shadow(
                        color = TextShadowColor,
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                    )
                ))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ModeButton("30", { onSelectionChanged(PersonalizationValues.TIME_30) },config = config, currentSelection == PersonalizationValues.TIME_30)
                    ModeButton("60", { onSelectionChanged(PersonalizationValues.TIME_60) },config = config, currentSelection == PersonalizationValues.TIME_60)
                    ModeButton("90", { onSelectionChanged(PersonalizationValues.TIME_90) },config = config, currentSelection == PersonalizationValues.TIME_90)
                    ModeButton(text = customButtonText, { onSelectionChanged(PersonalizationValues.TIME_CUSTOM) },config = config, currentSelection == PersonalizationValues.TIME_CUSTOM)
                }
            }
        }
        MainMode.ROUNDS -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(GameTranslations.get(lang,"round_limit"), fontFamily = PatrickHand,fontSize = 35.sp,color = Color.Black)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ModeButton("10", { onSelectionChanged(PersonalizationValues.ROUNDS_10) },config = config, currentSelection == PersonalizationValues.ROUNDS_10)
                    ModeButton("20", { onSelectionChanged(PersonalizationValues.ROUNDS_20) },config = config, currentSelection == PersonalizationValues.ROUNDS_20)
                    ModeButton("30", { onSelectionChanged(PersonalizationValues.ROUNDS_30) },config = config, currentSelection == PersonalizationValues.ROUNDS_30)
                    ModeButton(GameTranslations.get(lang,"custom"), { onSelectionChanged(PersonalizationValues.ROUNDS_CUSTOM) },config = config, currentSelection == PersonalizationValues.ROUNDS_CUSTOM)
                }
            }
        }
        MainMode.FOR_FUN -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(GameTranslations.get(lang,"round_limit"), fontFamily = PatrickHand,fontSize = 35.sp,color = Color.Black)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ModeButton("10", { onSelectionChanged(PersonalizationValues.ROUNDS_10) },config = config, currentSelection == PersonalizationValues.ROUNDS_10)
                    ModeButton("20", { onSelectionChanged(PersonalizationValues.ROUNDS_20) },config = config, currentSelection == PersonalizationValues.ROUNDS_20)
                    ModeButton("30", { onSelectionChanged(PersonalizationValues.ROUNDS_30) },config = config, currentSelection == PersonalizationValues.ROUNDS_30)
                    ModeButton(GameTranslations.get(lang,"custom"), { onSelectionChanged(PersonalizationValues.ROUNDS_CUSTOM) },config = config, currentSelection == PersonalizationValues.ROUNDS_CUSTOM)
                }
            }        }
        MainMode.ENDLESS -> {
            Text(text = "ENDLESS MODE ACTIVATED", fontFamily = PatrickHand,fontSize = 30.sp,color = Color.Black)
        }
        else -> { }
    }
}

@Composable
fun OperationChoices(
    selectedOperations: List<String>,lang:String,
    config: GameConfig,
    onOperationToggle: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = GameTranslations.get(lang,"select_operation"),fontFamily = PatrickHand,fontSize = 35.sp,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(vertical = 8.dp),
            color = Color.Black
        )

        val operationList = listOf("+ ${GameTranslations.get(lang,"add")}", "- ${GameTranslations.get(lang,"sub")}", "* ${GameTranslations.get(lang,"mult")}", "/ ${GameTranslations.get(lang,"div")}")

        for (operation in operationList) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isChecked = selectedOperations.contains(operation)

                Text(
                    text = operation, fontFamily = PatrickHand,fontSize = 32.sp,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.width(200.dp),
                    color = Color.Black
                )

                Checkbox(
                    checked = isChecked,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary
                    ),
                    onCheckedChange = {
                        onOperationToggle(operation)
                        if (config.isSoundOn){
                            SoundPlayer.CheckBoxSound(context)
                        }

                    }
                )
            }
        }
    }
}
@Composable
fun CustomValueDialog(
    lang: String,
    onDismiss: () -> Unit,
    config: GameConfig,
    onConfirm: (Int) -> Unit
) {
    val options = remember { (5..300 step 5).toList() }

    val initialIndex = options.indexOf(60).coerceAtLeast(0)
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = initialIndex) { options.size }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFFFFAD5),
        title = {
            Text(
                text = GameTranslations.get(lang, "custom"),
                fontFamily = PatrickHand,
                fontSize = 30.sp,
                color = Color.Black
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = GameTranslations.get(lang, "select_value_msg"),
                    fontFamily = PatrickHand,
                    fontSize = 18.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .height(150.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Divider(modifier = Modifier.offset(y = (-25).dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    Divider(modifier = Modifier.offset(y = 25.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))

                    VerticalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(vertical = 50.dp),
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val pageOffset = (
                                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                ).absoluteValue

                        val scale = lerp(
                            start = 1.0f,
                            stop = 0.6f,
                            fraction = pageOffset.coerceIn(0f, 1f)
                        )
                        val alpha = lerp(
                            start = 1.0f,
                            stop = 0.3f,
                            fraction = pageOffset.coerceIn(0f, 1f)
                        )

                        Text(
                            text = options[page].toString(),
                            fontFamily = PatrickHand,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    this.alpha = alpha
                                }
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                onClick = {
                    onConfirm(options[pagerState.currentPage])
                    if (config.isSoundOn) {
                        SoundPlayer.ButtonClickSound(context)
                    }
                }
            ) {
                Text("OK", fontFamily = PatrickHand, fontSize = 20.sp)
            }
        },
        dismissButton = {
            Button(
                onClick = {
                    onDismiss()
                    if(config.isSoundOn){
                    SoundPlayer.ButtonClickSound(context)
                    }
                          },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(GameTranslations.get(lang, "cancel"), fontFamily = PatrickHand, fontSize = 20.sp)
            }
        }
    )
}



@Composable
fun AutoResizedText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = style.color
) {
    var textSize by remember { mutableStateOf(style.fontSize) }

    Text(
        text = text,
        color = color,
        modifier = modifier,
        softWrap = false,
        maxLines = 1,
        style = style.copy(fontSize = textSize),
        onTextLayout = { result ->
            if (result.didOverflowWidth) {
                textSize = textSize * 0.9
            }
        }
    )
}