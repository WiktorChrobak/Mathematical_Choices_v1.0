package com.example.final1

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.final1.ui.theme.PatrickHand
import kotlinx.coroutines.delay
import androidx.compose.animation.core.*
import kotlinx.coroutines.launch


enum class GameStage {
    SHOWING_RULES, COUNTDOWN, ACTIVE_GAME, FINISHED
}


data class DaneRundy(
    val liczbaA: Int,
    val liczbaB: Int,
    val znak: Char,
    val wynik: Int,
    val listaOdp: List<Int>
)


@SuppressLint("UnrememberedMutableState")
@Composable
fun GameplayScreen(navController: NavController, viewModel: GameViewModel) {
    val config by viewModel.configState.collectAsState()
    var currentStage by remember { mutableStateOf(GameStage.SHOWING_RULES) }
    val context = LocalContext.current
    var runda by remember { mutableIntStateOf(1) }
    var punkty by remember { mutableIntStateOf(0) }
    var aktualnaRunda by remember { mutableStateOf<DaneRundy?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var isPaused = mutableStateOf(false)
    var isRoundActive by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        SoundPlayer.stopMenuMusic()
    }

    println(config)
    var punktyP1 by remember { mutableIntStateOf(0) }
    var punktyP2 by remember { mutableIntStateOf(0) }
    var player1hearts by remember { mutableIntStateOf(3) }
    var player2hearts by remember { mutableIntStateOf(3) }

    val scope = rememberCoroutineScope()
    var p1ClickedVal by remember { mutableStateOf<Int?>(null) }
    var p2ClickedVal by remember { mutableStateOf<Int?>(null) }
    var lastAnswerCorrect by remember { mutableStateOf<Boolean?>(null) }

    fun startRematch() {
        punktyP1 = 0
        punktyP2 = 0
        player1hearts = 3
        player2hearts = 3
        runda = 1

        isRoundActive = true
        aktualnaRunda = null

        currentStage = GameStage.COUNTDOWN
    }

    fun roundStarter() {
        val dostepneZnaki = mutableListOf<Char>()
        viewModel.checkFunModeEffect(runda)
        if (config.operations.isEmpty()) {
            dostepneZnaki.addAll(listOf('+', '-', '*', '/'))
        } else {
            config.operations.forEach { op ->
                if (op.contains('+')) dostepneZnaki.add('+')
                if (op.contains('-')) dostepneZnaki.add('-')
                if (op.contains('*')) dostepneZnaki.add('*')
                if (op.contains('/')) dostepneZnaki.add('/')
            }
        }
        if (dostepneZnaki.isEmpty()) dostepneZnaki.add('+')




        val znak = dostepneZnaki.random()
        var progresja=1
        var diffProgression:Double=0.0
        val difficultyLevel=config.difficulty

        if(difficultyLevel== Difficulty.EASY){
            diffProgression=0.5
        }else if(difficultyLevel== Difficulty.MEDIUM){
            diffProgression=1.0
        }else if(difficultyLevel== Difficulty.HARD){
            diffProgression=1.5
        }


        if(znak=='+' || znak=='-'){
            progresja=1+(runda/5*3*diffProgression).toInt()
        }else if(znak=='*'){
            progresja=1+(runda/5*2*diffProgression).toInt()
        }else if(znak=='/'){
            progresja=1+(runda/5*2*diffProgression).toInt()
        }
        println("progresja: $progresja")

        val progressiontest=1
        var liczbaA = (progresja..(5*diffProgression).toInt()+progresja).random()
        var liczbaB = (progressiontest..(5*diffProgression).toInt()+progresja).random()
        println((5*diffProgression).toInt()+progresja)
        println("--- NOWA RUNDA: $runda ---")
        println("Losowo wybrany znak: $znak")
        var tempnumber: Int
        var wynik = 0
        if (znak == '+') wynik = liczbaA + liczbaB
        else if (znak == '-') {
            if(liczbaA<liczbaB){
                tempnumber=liczbaA
                liczbaA=liczbaB
                liczbaB=tempnumber
            }
            wynik = liczbaA - liczbaB
        }
        else if (znak == '*') wynik = liczbaA * liczbaB
        else if (znak == '/') {
            liczbaA *= liczbaB
            wynik = liczbaA / liczbaB
        }

        println("Wynik: $wynik")


        val listaodp = mutableListOf<Int>()
        listaodp.add(wynik)


        for (i in 1..3) {
            val kierunek = (1..2).random()
            val odchyl = (1..4).random()
            var zly: Int

            if (kierunek == 1) {
                zly = wynik - odchyl
            } else {
                zly = wynik + odchyl
            }

            while(listaodp.contains(zly)) {
                zly += 1
            }
            listaodp.add(zly)
        }
        listaodp.shuffle()

        println("$liczbaA $znak $liczbaB = ?")
        println("Opcje: $listaodp")
        isRoundActive = true
        aktualnaRunda = DaneRundy(liczbaA, liczbaB, znak, wynik, listaodp)
    }

    LaunchedEffect(currentStage) {
        if (currentStage == GameStage.ACTIVE_GAME && aktualnaRunda == null) {
            roundStarter()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Image(
            painter = painterResource(id = R.drawable.background1),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if(config.screenMode==ScreenMode.SINGLE_PLAYER){
        Box(
            modifier = Modifier
                .fillMaxSize()
               .background(MaterialTheme.colorScheme.background)
        ){
            Button(
                onClick = { showSettingsDialog=true
                    isPaused.value=true
                    if(config.isSoundOn) {
                        SoundPlayer.ButtonClickSound(context)
                    }

                          },
                modifier = Modifier.statusBarsPadding().padding(vertical = 20.dp, horizontal = 20.dp),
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
        }}
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false; isPaused.value=false;
                    if(config.isSoundOn){
                        SoundPlayer.ButtonClickSound(context)
                    }
                   },
                containerColor = Color(0xFFFFFDF5),

                title = {
                    Text(
                        text = GameTranslations.get(config.language,"settings"),
                        fontFamily = PatrickHand,
                        fontSize = 30.sp,
                        color = Color.Black
                    )
                },


                text = {
                    Column {
                        Text(
                            text = GameTranslations.get(config.language,"GamePaused"),
                            fontFamily = PatrickHand,
                            fontSize = 20.sp
                        )
                    }
                },

                confirmButton = {
                    Button(
                        onClick = { showSettingsDialog = false
                            if(config.isSoundOn){
                                SoundPlayer.ButtonClickSound(context)
                            }

                            isPaused.value=false},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC3E6CB))
                    ) {
                        Text(GameTranslations.get(config.language,"back_game"), fontFamily = PatrickHand, color = Color.Black)
                    }
                },

                dismissButton = {
                    Button(
                        onClick = {

                            if(config.isSoundOn){
                                SoundPlayer.ButtonClickSound(context)
                            }
                            if (config.mainMode == MainMode.ENDLESS) {
                                viewModel.setCustomLimit(runda)
                                viewModel.saveGameResult(punkty)

                            }
                            showSettingsDialog = false
                            navController.navigate(Destinations.START_MENU) {
                                popUpTo(Destinations.START_MENU) { inclusive = true }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB4B4))
                    ) {
                        Text(GameTranslations.get(config.language,"back_menu"), fontFamily = PatrickHand, color = Color.Black)
                    }
                }
            )
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

            when (currentStage) {
                GameStage.SHOWING_RULES -> {
                    GameRulesDialog(
                        config = config,
                        onStartClick = { currentStage = GameStage.COUNTDOWN }
                    )
                }

                GameStage.COUNTDOWN -> {
                    CountdownView(
                        config = config,
                        onCountdownFinished = { currentStage = GameStage.ACTIVE_GAME }
                    )
                }

                GameStage.ACTIVE_GAME -> {
                    aktualnaRunda?.let { dane ->

                        fun klikniecieOdpowiedzi(wybranaOdp: Int) {
                            if (wybranaOdp == dane.wynik) {
                                println("Dobrze!")
                            if(config.isSoundOn) {
                                SoundPlayer.CorrectSound(context)
                            }
                                punkty++
                            } else {
                                println("Źle!")
                                if(config.isSoundOn){
                                    SoundPlayer.WrongSound(context)
                                }

                                if (config.isVibrationOn) {
                                    VibrationManager.wrongvibration(context)
                                }

                            }

                            var czyKoniec = false

                            if (config.mainMode == MainMode.ROUNDS || config.mainMode == MainMode.FOR_FUN) {
                                if (runda >= config.gameLimit) {
                                    czyKoniec = true
                                }
                            }

                            if (czyKoniec) {
                                currentStage = GameStage.FINISHED
                            } else {
                                runda++
                                roundStarter()
                            }
                        }

                        if(config.screenMode==ScreenMode.SINGLE_PLAYER){
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(16.dp)
                            ) {

                                if (config.mainMode == MainMode.ROUNDS || config.mainMode== MainMode.FOR_FUN) {
                                    Text("${GameTranslations.get(config.language,"round")} $runda/${config.gameLimit} ${GameTranslations.get(config.language,"score")}: $punkty", fontFamily = PatrickHand,fontSize = 40.sp)
                                    Spacer(modifier = Modifier.height(32.dp))

                                }else if (config.mainMode == MainMode.ENDLESS) {
                                Text("${GameTranslations.get(config.language,"round")} $runda  ${GameTranslations.get(config.language,"score")}: $punkty", fontFamily = PatrickHand,fontSize = 40.sp)
                                Spacer(modifier = Modifier.height(32.dp))

                            } else if (config.mainMode == MainMode.TIME) {
                                    var timeRemaining by remember { mutableIntStateOf(config.gameLimit) }

                                    LaunchedEffect(Unit) {
                                        while (timeRemaining > 0) {
                                            delay(1000L)
                                            if(!isPaused.value){
                                                timeRemaining--
                                            }

                                        }
                                        currentStage = GameStage.FINISHED
                                    }
                                    if (timeRemaining <= 5){
                                        if (config.isVibrationOn) {
                                            VibrationManager.tickvibration(context)
                                        }
                                    }

                                    Text(
                                        text = "${GameTranslations.get(config.language,"time")}: ${timeRemaining}s ${GameTranslations.get(config.language,"score")}: $punkty/${runda-1}",
                                        color = if (timeRemaining <= 5) Color.Red else Color.Black,
                                        fontSize = 35.sp, fontFamily = PatrickHand

                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }

                                Text(
                                    text = "${dane.liczbaA} ${dane.znak} ${dane.liczbaB} = ?",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 70.sp,
                                    textAlign = TextAlign.Center,
                                    fontFamily = PatrickHand,
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(48.dp))



                                Column {
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        GameButton(dane.listaOdp[0],viewModel.currentEffect) { klikniecieOdpowiedzi(dane.listaOdp[0]) }
                                        GameButton(dane.listaOdp[1],viewModel.currentEffect) { klikniecieOdpowiedzi(dane.listaOdp[1]) }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        GameButton(dane.listaOdp[2],viewModel.currentEffect) { klikniecieOdpowiedzi(dane.listaOdp[2]) }
                                        GameButton(dane.listaOdp[3],viewModel.currentEffect) { klikniecieOdpowiedzi(dane.listaOdp[3]) }
                                    }
                                }

                            }
                        } else if (config.screenMode == ScreenMode.TWO_PLAYER) {

                            fun handleTwoPlayerClick(playerIndex: Int, wybranaOdp: Int) {
                                if (!isRoundActive) return
                                isRoundActive = false

                                val isCorrect = (wybranaOdp == dane.wynik)
                                lastAnswerCorrect = isCorrect

                                if (playerIndex == 1) p1ClickedVal = wybranaOdp
                                else p2ClickedVal = wybranaOdp

                                if (isCorrect) {
                                    if(config.isSoundOn)
                                    SoundPlayer.CorrectSound(context)
                                } else {
                                    if(config.isSoundOn)
                                    SoundPlayer.WrongSound(context)
                                    if (config.isVibrationOn) {
                                        VibrationManager.wrongvibration(context)
                                    }
                                }


                                scope.launch {
                                    delay(500)

                                    if (playerIndex == 1) {
                                        if (isCorrect) punktyP1++
                                        else { player1hearts--; punktyP1-- }
                                    } else {
                                        if (isCorrect) punktyP2++
                                        else { player2hearts--; punktyP2-- }
                                    }

                                }

                                var czyKoniec = false
                                if (config.mainMode == MainMode.ROUNDS && runda >= config.gameLimit) {
                                    czyKoniec = true
                                }
                                if (config.mainMode == MainMode.FOR_FUN && runda >= config.gameLimit) {
                                    czyKoniec = true
                                }
                                if(player1hearts<=0 || player2hearts<=0){
                                    czyKoniec=true
                                }

                                if (czyKoniec) {
                                    currentStage = GameStage.FINISHED
                                } else {
                                    p1ClickedVal = null
                                    p2ClickedVal = null
                                    lastAnswerCorrect = null
                                    runda++
                                    roundStarter()
                                }
                            }

                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                            ) {
                                Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {


                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .rotate(180f)
                                    ) {
                                        TwoPlayerZone(
                                            dane = dane,
                                            punkty = punktyP2,
                                            hearts = player2hearts,
                                            rundaInfo = "$runda/${config.gameLimit}",
                                            onAnswer = { odp -> handleTwoPlayerClick(2, odp) },
                                            config = config,
                                            playerIndex = 2,
                                            currentEffect = viewModel.currentEffect,
                                            clickedVal = p2ClickedVal,
                                            isAnswerCorrect = lastAnswerCorrect
                                        )
                                    }



                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .background(Color.Black)
                                        )

                                        Button(
                                            onClick = {
                                                showSettingsDialog = true
                                                isPaused.value = true
                                                if(config.isSoundOn){
                                                    SoundPlayer.ButtonClickSound(context)
                                                }

                                            },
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
                                                contentDescription = "Settings",
                                                tint = Color.White
                                            )
                                        }
                                    }


                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    ) {
                                        TwoPlayerZone(
                                            dane = dane,
                                            punkty = punktyP1,
                                            rundaInfo = "$runda/${config.gameLimit}",
                                            onAnswer = { odp -> handleTwoPlayerClick(1, odp) },
                                            config = config,
                                            playerIndex = 1,
                                            hearts=player1hearts,
                                            currentEffect = viewModel.currentEffect,
                                            clickedVal = p1ClickedVal,
                                            isAnswerCorrect = lastAnswerCorrect
                                        )
                                    }
                                }
                            }

                        }

                    }
                }

                GameStage.FINISHED -> {
                    LaunchedEffect(Unit) {
                        viewModel.saveGameResult(punkty)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {



                        if (config.screenMode == ScreenMode.TWO_PLAYER) {

                            var player1comment=""
                            var player2comment=""
                            var p1c=Color.Black
                            var p2c=Color.Black

                            if(player1hearts==0){
                                player1comment= GameTranslations.get(config.language,"Heartsl")
                                player2comment= GameTranslations.get(config.language,"Heartsw")
                                p1c=Color.Red
                                p2c=Color(0xFF4CAF50)
                            }else if(player2hearts==0){
                                player1comment= GameTranslations.get(config.language,"Heartsw")
                                player2comment= GameTranslations.get(config.language,"Heartsl")
                                p1c=Color(0xFF4CAF50)
                                p2c=Color.Red
                            }else if(punktyP1==punktyP2){
                                player1comment= GameTranslations.get(config.language,"draw")
                                player2comment= GameTranslations.get(config.language,"draw")
                                p1c=Color.Blue
                                p2c=Color.Blue
                            }else if(punktyP1>punktyP2){
                                player1comment= GameTranslations.get(config.language,"winner")
                                player2comment= GameTranslations.get(config.language,"loser")
                                p1c=Color(0xFF4CAF50)
                                p2c=Color.Red
                            }else if(punktyP2>punktyP1){
                                player1comment= GameTranslations.get(config.language,"loser")
                                player2comment= GameTranslations.get(config.language,"winner")
                                p1c=Color.Red
                                p2c=Color(0xFF4CAF50)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                            ) {
                                Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .rotate(180f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = GameTranslations.get(config.language, "game_over"),
                                                fontFamily = PatrickHand,
                                                fontSize = 60.sp,
                                                color = Color.Black
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                modifier = Modifier.padding(start = 50.dp, end = 20.dp),
                                                text = player2comment,
                                                letterSpacing = 2.sp,
                                                fontFamily = PatrickHand,
                                                fontSize = 35.sp,
                                                lineHeight = 40.sp,
                                                color = p2c,

                                                )
                                            Spacer(modifier = Modifier.height(20.dp))
                                            Text(
                                                text = "${GameTranslations.get(config.language, "score")}: $punktyP2",
                                                fontFamily = PatrickHand,
                                                fontSize = 40.sp,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .background(Color.Black)
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    if(config.isSoundOn){
                                                        SoundPlayer.ButtonClickSound(context)
                                                    }
                                                    navController.popBackStack()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = Color.White
                                                ),
                                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 15.dp, pressedElevation = 2.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.arrow_back_24px),
                                                    contentDescription = "Back",
                                                    tint = Color.White
                                                )
                                            }


                                            Button(
                                                onClick = {
                                                    if(config.isSoundOn){
                                                        SoundPlayer.ButtonClickSound(context)
                                                    }
                                                    startRematch()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor =  MaterialTheme.colorScheme.primary,
                                                    contentColor = Color.White
                                                ),
                                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 15.dp, pressedElevation = 2.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = GameTranslations.get(config.language, "rematch"),fontFamily = PatrickHand, fontSize = 20.sp
                                                )
                                            }
                                        }
                                    }


                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally,modifier = Modifier.padding(top = 10.dp)) {
                                            Text(
                                                text = GameTranslations.get(config.language, "game_over"),
                                                fontFamily = PatrickHand,
                                                fontSize = 60.sp,
                                                color = Color.Black
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                modifier = Modifier.padding(start = 50.dp, end = 20.dp),
                                                text = player1comment,
                                                letterSpacing = 2.sp,
                                                fontFamily = PatrickHand,
                                                fontSize = 35.sp,
                                                lineHeight = 40.sp,
                                                color = p1c,

                                            )
                                            Spacer(modifier = Modifier.height(20.dp))
                                            Text(
                                                text = "${GameTranslations.get(config.language, "score")}: $punktyP1",
                                                fontFamily = PatrickHand,
                                                fontSize = 40.sp,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
                            }



                            /*
                            if(player1hearts==0){
                                Text(GameTranslations.get(config.language,"winner_p2"))
                            }else if(player2hearts==0){
                                Text(GameTranslations.get(config.language,"winner_p1")+"")
                            }else if(punktyP1==punktyP2){
                                Text(GameTranslations.get(config.language,"draw"))
                            }else if(punktyP1>punktyP2){
                                Text(GameTranslations.get(config.language,"winner_p1"))
                            }else if(punktyP2>punktyP1){
                                Text(GameTranslations.get(config.language,"winner_p2"))
                            }



                            Spacer(modifier = Modifier.height(20.dp))
                            Text("${GameTranslations.get(config.language,"player1")}:↑ $punktyP1", fontFamily = PatrickHand, fontSize = 30.sp)
                            Text("${GameTranslations.get(config.language,"player2")}: $punktyP2", fontFamily = PatrickHand, fontSize = 30.sp)
*/
                        } else {
                            Text(GameTranslations.get(config.language,"game_over"),fontFamily = PatrickHand,fontSize = 70.sp, color = Color.Black)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("${GameTranslations.get(config.language,"yourresult")}: $punkty / $runda", fontFamily = PatrickHand, fontSize = 40.sp, color = Color.Black)
                            Spacer(modifier = Modifier.height(32.dp))
                            Button(onClick = { navController.popBackStack()
                                if(config.isSoundOn){
                                    SoundPlayer.ButtonClickSound(context)
                                }
                            },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor =MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            )
                            {
                                Text(GameTranslations.get(config.language,"back_menu"),fontFamily = PatrickHand,fontSize = 30.sp)
                            }
                        }

                        println("Twój wynik: $punkty / $runda")
                        println("Tryb gry: ${config.mainMode}")
                        println("Limit rund: ${config.gameLimit}")
                        println("Wybrane działania: ${config.operations}")


                    }
                }
            }
        }
    }
}


@Composable
fun GameButton(wartosc: Int, currentEffect: FunEffect, onClick: () -> Unit) {
    val context = LocalContext.current
    val isMirrored = currentEffect == FunEffect.MIRROR
    val isBlurred = currentEffect == FunEffect.BLUR
    val isMoving = currentEffect == FunEffect.MOVING
    val isCrazyFont = currentEffect == FunEffect.CRAZY_FONT
    val isUpsidedown = currentEffect == FunEffect.UPSIDEDOWN
    val infiniteTransition = rememberInfiniteTransition(label = "moving_button")


    val offsetX by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX"
    )

    val offsetY by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    val finalX = if (isMoving) offsetX.dp else 0.dp
    val finalY = if (isMoving) offsetY.dp else 0.dp
    var test=140.dp
    if (isMoving) {
        test=80.dp
    }


    val durationFont = remember { (800..1500).random() }
    val delayFont = remember { (0..1000).random() }

    val animatedSize by infiniteTransition.animateFloat(
        initialValue = 20f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationFont, easing = FastOutSlowInEasing, delayMillis = delayFont),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fontSize"
    )

    val finalFontSize = if (isCrazyFont) animatedSize.sp else 50.sp

    Button(
        onClick ={onClick()},

        modifier = Modifier.defaultMinSize(minWidth = test, minHeight = 80.dp)
            .graphicsLayer {
            if (isMoving) {
                translationX = offsetX.dp.toPx()
                translationY = offsetY.dp.toPx()
            }},
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        )
    ) {
        Text(text = "$wartosc", fontSize = finalFontSize, fontFamily = PatrickHand,
        modifier = Modifier.graphicsLayer {
            if (isMirrored) {
                scaleX = -1f
            }
            if (isUpsidedown) {
                scaleY = -1f
            }
        }
            .then(
                if (isBlurred) Modifier.blur(radius = 7.dp) else Modifier
            )

        )
    }
}


@Composable
fun GameRulesDialog(config: GameConfig, onStartClick: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(GameTranslations.get(config.language,"rules"),fontFamily = PatrickHand,fontSize = 40.sp)
                Spacer(modifier = Modifier.height(16.dp))
                var difflvl=""
                if(config.difficulty== Difficulty.EASY){
                    difflvl=GameTranslations.get(config.language,"easy")
                }else if(config.difficulty== Difficulty.MEDIUM){
                    difflvl=GameTranslations.get(config.language,"medium")
                }else if(config.difficulty== Difficulty.HARD){
                    difflvl=GameTranslations.get(config.language,"hard")
                }

               // Text("${GameTranslations.get(config.language,"R1")}${config.difficulty}",fontFamily = PatrickHand,fontSize = 20.sp)
                if(config.mainMode== MainMode.TIME){
                    Text("${GameTranslations.get(config.language,"R1")}${difflvl}${GameTranslations.get(config.language,"R2")}${config.gameLimit}${GameTranslations.get(config.language,"seconds")}",fontFamily = PatrickHand,fontSize = 20.sp)

                }else if(config.mainMode== MainMode.ROUNDS) {
                    Text("${GameTranslations.get(config.language,"R1")}${config.difficulty}${GameTranslations.get(config.language,"R2")}${config.gameLimit} ${GameTranslations.get(config.language,"rounds")}",fontFamily = PatrickHand,fontSize = 20.sp)

                }else if(config.mainMode== MainMode.FOR_FUN){
                    Text("${GameTranslations.get(config.language,"R1")}${config.difficulty}\n${GameTranslations.get(config.language,"R3")}",fontFamily = PatrickHand,fontSize = 20.sp)
                }else if (config.mainMode == MainMode.ENDLESS) {
                    Text("${GameTranslations.get(config.language,"R1")}${config.difficulty}${GameTranslations.get(config.language,"R2")}${config.mainMode} ${GameTranslations.get(config.language,"rounds")}",fontFamily = PatrickHand,fontSize = 20.sp)
                }




                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = onStartClick, modifier = Modifier.fillMaxWidth(),
                        colors =ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                ) {
                    Text("START", fontFamily = PatrickHand,fontSize = 30.sp)
                }
            }
        }
    }
}

@Composable
fun CountdownView(onCountdownFinished: () -> Unit, config: GameConfig) {
    var count by remember { mutableIntStateOf(3) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if(config.isSoundOn){
            SoundPlayer.CountDownSound(context)
        }

        while (count > 0) {
            if (config.isVibrationOn) {
                VibrationManager.tickvibration(context)
            }
            delay(1000L)
            count--

        }
        if (config.isVibrationOn) {
            VibrationManager.govibration(context)
        }
        delay(1000L)
        onCountdownFinished()
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(if (count > 0) "$count" else "GO!", fontFamily = PatrickHand, fontSize = 100.sp, color = Color.Black)
    }
}

@Composable
fun TwoPlayerZone(
    dane: DaneRundy,
    punkty: Int,
    rundaInfo: String,
    onAnswer: (Int) -> Unit,
    config: GameConfig,
    playerIndex: Int,
    hearts: Int,
    currentEffect: FunEffect,
    clickedVal: Int?,
    isAnswerCorrect: Boolean?
) {
    @Composable
    fun getButtonColor(valBtn: Int): Color {
        if (clickedVal == valBtn) {
            return if (isAnswerCorrect == true) Color(0xFF4CAF50)
            else Color.Red
        }
        return MaterialTheme.colorScheme.primary
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, start = 20.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${GameTranslations.get(config.language, "score")}: $punkty",
                fontFamily = PatrickHand,
                fontSize = 24.sp,
                color = Color.Black
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .padding(start = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..hearts) {
                    Icon(
                        painter = painterResource(id = R.drawable.favorite_24px),
                        contentDescription = "Heart",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }

            Text(
                "${GameTranslations.get(config.language,"round")}: $rundaInfo",
                fontFamily = PatrickHand,
                fontSize = 24.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "${dane.liczbaA} ${dane.znak} ${dane.liczbaB} = ?",
            fontFamily = PatrickHand,
            fontSize = 50.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.weight(1f))

        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (dane.listaOdp.size > 1) {
                    GameButton(dane.listaOdp[0],currentEffect) { onAnswer(dane.listaOdp[0]) }
                    GameButton(dane.listaOdp[1],currentEffect) { onAnswer(dane.listaOdp[1]) }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (dane.listaOdp.size > 3) {
                    GameButton(dane.listaOdp[2],currentEffect) { onAnswer(dane.listaOdp[2]) }
                    GameButton(dane.listaOdp[3],currentEffect) { onAnswer(dane.listaOdp[3]) }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

    }
}
