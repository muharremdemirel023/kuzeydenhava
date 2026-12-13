package com.cephe.app.ui.settings

import com.cephe.app.domain.model.UserPreferences

data class SettingsUiState(
    val userPreferences: UserPreferences = UserPreferences(),
    val isLoading: Boolean = false,
)
