package com.cephe.app.ui.newalert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.AlertRule
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NewAlertFormState(
    val locationName: String = "Samandıra, İstanbul",
    val eventType: String = "Yağış",
    val notifyBefore: String = "30 dk",
    val days: String = "Her gün",
    val silentHours: String = "Kapalı",
    val previewText: String = "Samandıra'da yaklaşık 30 dakika içinde yağmur başlayabilir.",
)

@HiltViewModel
class NewAlertViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _formState = MutableStateFlow(NewAlertFormState())
    val formState: StateFlow<NewAlertFormState> = _formState.asStateFlow()

    fun updateEventType(event: String) {
        val before = _formState.value.notifyBefore
        val location = _formState.value.locationName.split(",").firstOrNull() ?: "Samandıra"
        val newPreview = "$location'da yaklaşık $before içinde $event başlayabilir."
        _formState.value = _formState.value.copy(
            eventType = event,
            previewText = newPreview,
        )
    }

    fun updateNotifyBefore(before: String) {
        val event = _formState.value.eventType
        val location = _formState.value.locationName.split(",").firstOrNull() ?: "Samandıra"
        val newPreview = "$location'da yaklaşık $before içinde $event başlayabilir."
        _formState.value = _formState.value.copy(
            notifyBefore = before,
            previewText = newPreview,
        )
    }

    fun saveRule(onSaved: () -> Unit) {
        viewModelScope.launch {
            val state = _formState.value
            val newRule = AlertRule(
                id = System.currentTimeMillis().toString(),
                title = state.eventType,
                subtitle = "${state.notifyBefore} önce",
                isEnabled = true,
            )
            repository.saveAlertRule(newRule)
            onSaved()
        }
    }
}
