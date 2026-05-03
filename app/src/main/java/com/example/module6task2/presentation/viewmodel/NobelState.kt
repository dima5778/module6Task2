package com.example.module6task2.presentation.viewmodel

import com.example.module6task2.domain.model.NobelPrize

sealed interface NobelState {
    object Loading : NobelState
    data class Success(val prizes: List<NobelPrize>) : NobelState
    data class Error(val message: String) : NobelState
}