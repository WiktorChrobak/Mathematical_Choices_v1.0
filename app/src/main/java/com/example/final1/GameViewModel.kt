package com.example.final1

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    private val _configState = MutableStateFlow(GameConfig())
    val configState = _configState.asStateFlow()

    val historyList = repository.getAllHistory()

    init {
        viewModelScope.launch {
            repository.getConfig().collect { savedConfig ->
                if (savedConfig != null) {
                    _configState.update { current ->
                        current.copy(
                            isMusicOn = savedConfig.isMusicOn,
                            isSoundOn = savedConfig.isSoundOn,
                            isVibrationOn = savedConfig.isVibrationOn,
                            language = savedConfig.language,
                            currentTheme = try {
                                CustomTheme.valueOf(savedConfig.theme)
                            } catch (e: Exception) {
                                CustomTheme.BLUE
                            }
                        )
                    }
                } else {
                    saveConfigToDb(_configState.value)
                }
            }
        }
    }

    fun setScreenMode(mode: ScreenMode) {
        _configState.update { currentState ->
            currentState.copy(screenMode = mode)
        }
    }

    fun toggleOperation(operation: String) {
        _configState.update { currentState ->
            val currentList = currentState.operations.toMutableList()
            if (currentList.contains(operation)) {
                currentList.remove(operation)
            } else {
                currentList.add(operation)
            }
            currentState.copy(operations = currentList)
        }
    }

    fun setTheme(newThemeName: String) {
        val themeEnum = try {
            CustomTheme.valueOf(newThemeName.uppercase())
        } catch (e: Exception) {
            CustomTheme.BLUE
        }

        val newState = _configState.value.copy(currentTheme = themeEnum)
        _configState.value = newState
        saveConfigToDb(newState)
    }

    fun updateSettings(
        music: Boolean? = null,
        sound: Boolean? = null,
        vibration: Boolean? = null,
        theme: CustomTheme? = null,
        lang: String? = null
    ) {
        _configState.update { current ->
            val newState = current.copy(
                isMusicOn = music ?: current.isMusicOn,
                isSoundOn = sound ?: current.isSoundOn,
                isVibrationOn = vibration ?: current.isVibrationOn,
                currentTheme = theme ?: current.currentTheme,
                language = lang ?: current.language
            )
            saveConfigToDb(newState)
            newState
        }
    }

    fun setMainMode(mode: MainMode) {
        _configState.update { currentState ->
            currentState.copy(mainMode = mode)
        }
    }

    fun setDifficulty(mode: Difficulty) {
        _configState.update { currentState ->
            currentState.copy(difficulty = mode)
        }
    }

    fun setPersonalization(value: PersonalizationValues) {
        val limitNumber = when (value) {
            PersonalizationValues.TIME_30 -> 30
            PersonalizationValues.TIME_60 -> 60
            PersonalizationValues.TIME_90 -> 90
            PersonalizationValues.ROUNDS_10 -> 10
            PersonalizationValues.ROUNDS_20 -> 20
            PersonalizationValues.ROUNDS_30 -> 30
            else -> 0
        }

        _configState.update { currentState ->
            currentState.copy(
                personalizationButton = value,
                gameLimit = limitNumber
            )
        }
    }

    fun setCustomLimit(value: Int) {
        _configState.update { currentState ->
            currentState.copy(
                personalizationButton = if (currentState.mainMode == MainMode.TIME)
                    PersonalizationValues.TIME_CUSTOM
                else PersonalizationValues.ROUNDS_CUSTOM,
                gameLimit = value
            )
        }
    }

    fun saveGameResult(score: Int) {
        val currentState = _configState.value
        val operationsString = currentState.operations.joinToString(", ")

        val historyItem = GameHistoryEntity(
            score = score,
            date = System.currentTimeMillis(),
            mode = currentState.mainMode.name,
            totalLimit = currentState.gameLimit,
            operations = operationsString,
            difficulty = currentState.difficulty.name
        )

        viewModelScope.launch {
            repository.saveGameResult(historyItem)
        }
    }

    private fun saveConfigToDb(state: GameConfig) {
        viewModelScope.launch {
            val entity = GameConfigEntity(
                id = 1,
                isMusicOn = state.isMusicOn,
                isSoundOn = state.isSoundOn,
                isVibrationOn = state.isVibrationOn,
                theme = state.currentTheme.name,
                language = state.language
            )
            repository.saveConfig(entity)
        }
    }

    fun setLanguage(displayName: String) {
        val langCode = when (displayName) {
            "Polski" -> "pl"
            "Deutsch"-> "de"
            else -> "en"
        }

        updateSettings(lang = langCode)
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.clearHistory(id)
        }
    }


    var currentEffect by mutableStateOf(FunEffect.NORMAL)

    fun checkFunModeEffect(runda: Int) {
        val mode = _configState.value.mainMode

        if (mode != MainMode.FOR_FUN) {
            currentEffect = FunEffect.NORMAL
            return
        }

        if (runda == 1) {
            currentEffect = FunEffect.NORMAL
            return
        }

        if (runda % 3 == 1) {

            val allEffects = FunEffect.values()

            val possibleEffects = allEffects.filter { it != currentEffect }

            currentEffect = possibleEffects.random()
        }
    }
}