package com.dmitry.yume.domain.repository

import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow


sealed interface AuthResult {
    data object Success : AuthResult
    data object EmailNotVerified  : AuthResult
    data class Error(
        val message: String,
        val reason: AuthErrorReason = AuthErrorReason.Unknown
    ) : AuthResult
}

sealed interface SessionRefreshResult {
    data object SessionChanged : SessionRefreshResult
    data class Success(val user: User) : SessionRefreshResult
    data class Error(val error: AppError) : SessionRefreshResult
}

sealed interface ProfileDataResult<out T> {
    data class Success<T>(val data: T) : ProfileDataResult<T>
    data class Error(val message: String) : ProfileDataResult<Nothing>
}

enum class AuthErrorReason {
    InvalidCredentials,
    EmailAlreadyUsed,
    IncorrectCode,
    Validation,
    Network,
    Server,
    Unknown,
}

data class DocumentVersions(
    val terms: String,
    val privacy: String,
    val consent: String,
    val termsUrl: String = "https://yumeanime.space/legal/$terms/",
    val privacyUrl: String = "https://yumeanime.space/legal/$privacy/",
    val consentUrl: String = "https://yumeanime.space/legal/$consent/",
)

interface AuthRepository {
    suspend fun registrationDocuments(): ProfileDataResult<DocumentVersions>
    suspend fun register(email: String, password: String, displayName: String, versions: DocumentVersions, ageConfirmed: Boolean) : AuthResult
    suspend fun login(email: String, password: String) : AuthResult
    suspend fun sendCode(): OperationResult
    suspend fun verifyEmail(code: String): AuthResult
    suspend fun logout(): OperationResult
    suspend fun logoutAll(): OperationResult
    suspend fun validateSession()
    val sessionState: StateFlow<SessionState>
    suspend fun refreshCurrentUser(): SessionRefreshResult
    suspend fun updateProfile(username: String, displayName: String): OperationResult
    suspend fun checkUsername(username: String): ProfileDataResult<Boolean>
    suspend fun suggestUsername(displayName: String): ProfileDataResult<String>
    suspend fun changePassword(currentPassword: String, newPassword: String): OperationResult
    suspend fun changeEmail(newEmail: String, password: String): OperationResult
    suspend fun uploadAvatar(bytes: ByteArray, mimeType: String): OperationResult
    suspend fun removeAvatar(): OperationResult
}
