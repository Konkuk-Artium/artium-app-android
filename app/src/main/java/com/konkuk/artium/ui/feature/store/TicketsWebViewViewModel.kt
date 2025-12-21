package com.konkuk.artium.ui.feature.store

import com.konkuk.artium.data.di.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TicketsWebViewViewModel @Inject constructor(
    val tokenManager: TokenManager,

    ) : androidx.lifecycle.ViewModel() {
}