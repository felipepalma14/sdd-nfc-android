package com.felipepalma14.tap2transfer.ui.screens.receiver

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ReceiverViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<ReceiverState>(ReceiverState.Idle)
    val uiState: StateFlow<ReceiverState> = _uiState.asStateFlow()
}
