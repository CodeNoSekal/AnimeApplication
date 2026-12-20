package com.dmitry.yume.presentation.screens.auth

import com.dmitry.yume.domain.repository.DocumentVersions

enum class Confirmation { Age, TermsAndPrivacy, Consent }

enum class AuthMode { Login, Register }

data class AuthViewState(
    val mode: AuthMode = AuthMode.Login,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val isLoading: Boolean = false,
    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val documents: DocumentVersions? = null,
    val offerDocumentRefresh: Boolean = false,
    val documentsError: String? = null,
    val confirmations: Set<Confirmation> = emptySet(),
    val formError: String? = null,
) {
    val submitEnabled: Boolean get() = !isLoading && when (mode) {
        AuthMode.Login -> email.isNotBlank() && password.isNotBlank()
        AuthMode.Register -> email.isNotBlank() && password.isNotBlank() && displayName.isNotBlank() &&
            documents != null && confirmations.containsAll(Confirmation.entries)
    }
}

sealed interface AuthEvent {
    data object NavigateToHome : AuthEvent
}
