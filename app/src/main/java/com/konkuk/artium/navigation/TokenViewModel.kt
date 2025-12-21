package com.konkuk.artium.navigation

import androidx.lifecycle.ViewModel
import com.konkuk.artium.data.di.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TokenViewModel @Inject constructor(
    val tokenManager: TokenManager
) : ViewModel()