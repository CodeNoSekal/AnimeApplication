package com.dmitry.yume.domain.usecase

import com.dmitry.yume.domain.repository.DocumentVersions
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.AuthResult
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend fun documents() = repository.registrationDocuments()

    suspend operator fun invoke(
        email: String, password: String, displayName: String,
        versions: DocumentVersions, ageConfirmed: Boolean
    ): AuthResult {
        if (!ageConfirmed) return AuthResult.Error("Подтвердите, что вам исполнилось 18 лет")
        return repository.register(email.trim(), password, displayName.trim(), versions, ageConfirmed)
    }
}