package com.example.final1

import android.media.Image
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.final1.ui.theme.PatrickHand
import com.example.final1.ui.theme.getThemeColors

@Composable
fun StartMenuScreen(navController: NavController, viewModel: GameViewModel) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    val config by viewModel.configState.collectAsState()
    val themeColors = getThemeColors(config.currentTheme)
    val lang = config.language
    val context = LocalContext.current
    if (config.isMusicOn) {
        LaunchedEffect(Unit) {
            SoundPlayer.playMenuMusic(context)
        }
    }else{
        SoundPlayer.stopMenuMusic()
    }


    Surface(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = R.drawable.background4),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(themeColors.boxColor)
        ) {
            Row() {
                Button(
                    onClick = {
                        showSettingsDialog = true
                        if(config.isSoundOn){
                            SoundPlayer.ButtonClickSound(context)
                        }
                              },
                    modifier = Modifier.statusBarsPadding()
                        .padding(vertical = 45.dp, horizontal = 45.dp),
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
                        painter = painterResource(id = R.drawable.settings_24px),
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        navController.navigate(Destinations.SHOW_HISTORY)
                        if(config.isSoundOn){
                            SoundPlayer.ButtonClickSound(context)
                        }
                              },
                    modifier = Modifier.statusBarsPadding()
                        .padding(vertical = 45.dp, horizontal = 45.dp),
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
                        painter = painterResource(id = R.drawable.history_24px),
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                if (showSettingsDialog) {
                    AlertDialog(
                        onDismissRequest = { showSettingsDialog = false },
                        containerColor = Color(0xFFFFFAD5),

                        title = {
                            Text(
                                text = GameTranslations.get(lang, "settings"),
                                fontFamily = PatrickHand,
                                fontSize = 30.sp,
                                color = Color.Black
                            )

                        },


                        text = {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text =  GameTranslations.get(lang, "music"),
                                        fontFamily = PatrickHand,
                                        fontSize = 25.sp
                                    )
                                    Checkbox(
                                        checked = config.isMusicOn,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary
                                        ),
                                        onCheckedChange = { isChecked ->
                                            viewModel.updateSettings(music = isChecked)
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text =  GameTranslations.get(lang, "sound_effects"),
                                        fontFamily = PatrickHand,
                                        fontSize = 25.sp
                                    )
                                    Checkbox(
                                        checked = config.isSoundOn,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary
                                        ),
                                        onCheckedChange = { isChecked ->
                                            viewModel.updateSettings(sound = isChecked)
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text =  GameTranslations.get(lang, "vibration"),
                                        fontFamily = PatrickHand,
                                        fontSize = 25.sp
                                    )
                                    Checkbox(
                                        checked = config.isVibrationOn,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary
                                        ),
                                        onCheckedChange = { isChecked ->
                                            viewModel.updateSettings(vibration = isChecked)
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text =  GameTranslations.get(lang, "theme"),
                                        fontFamily = PatrickHand,
                                        fontSize = 25.sp
                                    )
                                    Spacer(modifier = Modifier.width(15.dp))
                                    Spacer(modifier = Modifier.height(30.dp))
                                    DropDownMenuFunc(
                                        options = CustomTheme.values().map { it.name },
                                        config = config,
                                        selectedOption = config.currentTheme.name,

                                        onOptionSelected = { newThemeString ->
                                            viewModel.setTheme(newThemeString)
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text =  GameTranslations.get(lang, "language"),
                                        fontFamily = PatrickHand,
                                        fontSize = 25.sp
                                    )

                                    Spacer(modifier = Modifier.width(15.dp))

                                    DropDownMenuFunc(
                                        options = listOf("English", "Polski","Deutsch"),
                                        config = config,
                                        selectedOption = if(config.language=="en") "English" else if(config.language=="pl") "Polski" else "Deutsch",

                                        onOptionSelected = { newLanguageString ->
                                            viewModel.setLanguage(newLanguageString)
                                        }
                                    )
                                }





                            }
                        },

                        confirmButton = {
                            Button(
                                onClick = {
                                    showSettingsDialog = false
                                    if(config.isSoundOn){
                                        SoundPlayer.ButtonClickSound(context)
                                    }
                                          },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )


                            ) {
                                Text( GameTranslations.get(lang, "back_menu"), fontFamily = PatrickHand)
                            }
                        },


                    )
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).statusBarsPadding().systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    if(config.isSoundOn){
                        SoundPlayer.ButtonClickSound(context)
                    }
                    viewModel.setScreenMode(ScreenMode.SINGLE_PLAYER)
                    viewModel.setMainMode(MainMode.NONE)
                    navController.navigate(Destinations.MODES_SCREEN)
                },
                modifier = Modifier.size(width = 320.dp, height = 75.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 15.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(text = GameTranslations.get(lang, "single_player"), fontSize = 40.sp, fontFamily = PatrickHand)
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    if(config.isSoundOn){
                        SoundPlayer.ButtonClickSound(context)
                    }
                    viewModel.setScreenMode(ScreenMode.TWO_PLAYER)
                    viewModel.setMainMode(MainMode.NONE)
                    navController.navigate(Destinations.MODES_SCREEN)
                },
                modifier = Modifier.size(width = 320.dp, height = 75.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 15.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(text =  GameTranslations.get(lang, "two_player"), fontSize = 40.sp, fontFamily = PatrickHand)
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                enabled = false,
                onClick = {
                    if(config.isSoundOn){
                        SoundPlayer.ButtonClickSound(context)
                    }
                    viewModel.setScreenMode(ScreenMode.LEARNING_MODE)
                    viewModel.setMainMode(MainMode.NONE)
                    navController.navigate(Destinations.MODES_SCREEN)
                },
                modifier = Modifier.size(width = 320.dp, height = 75.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 15.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(text =  GameTranslations.get(lang, "learning_mode"), fontSize = 40.sp, fontFamily = PatrickHand)
            }

        }
    }
}


@Composable
fun DropDownMenuFunc(
    options: List<String>,
    selectedOption: String,
    config: GameConfig,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Box {
        Button(
            onClick = {
                expanded = true
                if(config.isSoundOn){
                    SoundPlayer.ButtonClickSound(context)
                }
                      },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(text = selectedOption, fontFamily = PatrickHand)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.primary)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option, fontFamily = PatrickHand) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}




