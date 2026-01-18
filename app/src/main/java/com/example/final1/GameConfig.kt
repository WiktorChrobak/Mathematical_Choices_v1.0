package com.example.final1


enum class ScreenMode {
    SINGLE_PLAYER, TWO_PLAYER, LEARNING_MODE, NONE
}

enum class MainMode {
    TIME, ROUNDS, FOR_FUN, ENDLESS, NONE
}

enum class PersonalizationValues {
    TIME_30, TIME_60, TIME_90, TIME_CUSTOM,NONE,
    ROUNDS_10, ROUNDS_20, ROUNDS_30, ROUNDS_CUSTOM,
}
// -----------------------------------------------------------
enum class Difficulty {
    EASY, MEDIUM, HARD,NONE
}

enum class CustomTheme {
    BLUE, GREEN, PINK
}
enum class Language{
    ENGLISH, POLISH, GERMAN, NONE
}

enum class FunEffect {
    NORMAL,
    MIRROR,
    BLUR,
    MOVING,
    CRAZY_FONT,
    UPSIDEDOWN
}
data class GameConfig(
    val screenMode: ScreenMode = ScreenMode.NONE,
    val mainMode: MainMode = MainMode.NONE,
    val personalization: PersonalizationValues = PersonalizationValues.NONE,
    val personalizationButton: PersonalizationValues = PersonalizationValues.NONE,
    val gameLimit: Int = 0,
    val operations: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.NONE,
    val isMusicOn: Boolean = true,
    val isSoundOn: Boolean = true,
    val isVibrationOn: Boolean = true,
    val currentTheme: CustomTheme = CustomTheme.BLUE,
    val language: String = "en",
)