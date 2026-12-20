package com.dmitry.yume.presentation.screens.verification


data class VerificationViewState(
    val email: String = "",
    val sending: Boolean = false,
    val sent: Boolean = false,
    val isLoading: Boolean = false,
    val code: String = "",
    val codeError: String? = null,
    val formError: String? = null,
){
    val submitEnabled: Boolean get() =
        !isLoading && !sending && code.length == 6
}

sealed interface VerificationEvent {
    data object NavigateToHome : VerificationEvent
}
