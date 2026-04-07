package jp.developer.bbee.preferencesdatastoredemo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import jp.developer.bbee.preferencesdatastoredemo.data.UserPreferences
import jp.developer.bbee.preferencesdatastoredemo.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application)

    val uiState: StateFlow<UserPreferences> = repository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(),
        )

    fun incrementCounter() {
        viewModelScope.launch { repository.incrementCounter() }
    }

    fun decrementCounter() {
        viewModelScope.launch { repository.decrementCounter() }
    }

    fun setUsername(name: String) {
        viewModelScope.launch { repository.setUsername(name) }
    }

    fun toggleDarkMode() {
        viewModelScope.launch { repository.toggleDarkMode() }
    }
}