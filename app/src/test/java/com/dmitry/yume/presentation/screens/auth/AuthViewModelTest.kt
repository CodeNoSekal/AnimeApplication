package com.dmitry.yume.presentation.screens.auth

import com.dmitry.yume.domain.models.SessionState
import com.dmitry.yume.domain.repository.DocumentVersions
import com.dmitry.yume.domain.repository.AuthRepository
import com.dmitry.yume.domain.repository.AuthResult
import com.dmitry.yume.domain.repository.OperationResult
import com.dmitry.yume.domain.repository.SessionRefreshResult
import com.dmitry.yume.domain.usecase.LoginUseCase
import com.dmitry.yume.domain.usecase.RegisterUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `registration route opens registration and keeps manual switching available`() {
        val repo = FakeAuthRepository { _, _ -> error("unused") }
        val vm = AuthViewModel(LoginUseCase(repo), RegisterUseCase(repo),
            androidx.lifecycle.SavedStateHandle(mapOf("register" to true)))
        assertEquals(AuthMode.Register, vm.state.value.mode)
        vm.toggleMode()
        assertEquals(AuthMode.Login, vm.state.value.mode)
    }

    @Test
    fun `rapid double submit starts one login request`() = runTest(dispatcher) {
        val finishLogin = CompletableDeferred<AuthResult>()
        val loginCalls = AtomicInteger()
        val repository = FakeAuthRepository(
            login = { _, _ ->
                loginCalls.incrementAndGet()
                finishLogin.await()
            }
        )
        val viewModel = AuthViewModel(
            login = LoginUseCase(repository),
            register = RegisterUseCase(repository),
            savedStateHandle = androidx.lifecycle.SavedStateHandle()
        )
        viewModel.onEmailChange("user@example.com")
        viewModel.onPasswordChange("password")

        viewModel.submit()
        viewModel.submit()
        runCurrent()

        assertEquals(1, loginCalls.get())
        assertEquals(true, viewModel.state.value.isLoading)

        finishLogin.complete(AuthResult.Success)
        runCurrent()
    }

    @Test fun registrationRequiresEveryConfirmation() = runTest(dispatcher) {
        val repo = FakeAuthRepository { _, _ -> error("unused") }
        val vm = AuthViewModel(LoginUseCase(repo), RegisterUseCase(repo),
            androidx.lifecycle.SavedStateHandle(mapOf("register" to true)))
        runCurrent()
        vm.onEmailChange("test@example.org")
        vm.onDisplayNameChange("Мира")
        vm.onPasswordChange("test-only")
        for (item in Confirmation.entries) {
            assertEquals(false, vm.state.value.submitEnabled)
            vm.submit()
            runCurrent()
            assertEquals(0, repo.registrations)
            vm.toggleConfirmation(item)
        }
        assertEquals(true, vm.state.value.submitEnabled)
        vm.submit()
        runCurrent()
        assertEquals(1, repo.registrations)
        vm.loadDocuments()
        runCurrent()
        assertEquals(false, vm.state.value.submitEnabled)
    }

    @Test fun codeIsSentOnEntryAndResentOnlyWhenRequested() = runTest(dispatcher) {
        val repo = FakeAuthRepository { _, _ -> error("unused") }
        val model = com.dmitry.yume.presentation.screens.verification.VerificationViewModel(repo)
        assertEquals(true, model.state.value.sending)
        runCurrent()
        assertEquals(1, repo.codeRequests)
        assertEquals(true, model.state.value.sent)
        model.requestCode()
        model.requestCode()
        runCurrent()
        assertEquals(2, repo.codeRequests)
        model.onCodeChange("12 34")
        assertEquals(false, model.state.value.submitEnabled)
        model.onCodeChange("123 456")
        model.submit()
        runCurrent()
        assertEquals("123456", repo.submittedCode)
    }

    private class FakeAuthRepository(
        private val login: suspend (String, String) -> AuthResult
    ) : AuthRepository {
        override val sessionState = MutableStateFlow<SessionState>(SessionState.Guest)

        override suspend fun registrationDocuments() =
            com.dmitry.yume.domain.repository.ProfileDataResult.Success(DocumentVersions("terms-1", "privacy-1", "consent-1"))
        var registrations = 0
        override suspend fun register(
            email: String,
            password: String,
            displayName: String, versions: DocumentVersions, ageConfirmed: Boolean
        ): AuthResult {
            check(ageConfirmed)
            registrations++
            return AuthResult.EmailNotVerified
        }

        override suspend fun login(email: String, password: String): AuthResult =
            login.invoke(email, password)

        var codeRequests = 0
        var submittedCode: String? = null
        override suspend fun sendCode(): OperationResult {
            codeRequests++
            return OperationResult.Success
        }
        override suspend fun verifyEmail(code: String): AuthResult {
            submittedCode = code
            return AuthResult.Success
        }
        override suspend fun logout(): OperationResult = error("not used")
        override suspend fun logoutAll(): OperationResult = error("not used")
        override suspend fun validateSession() = Unit
        override suspend fun refreshCurrentUser(): SessionRefreshResult = error("not used")
        override suspend fun updateProfile(username: String, displayName: String): OperationResult = error("not used")
        override suspend fun checkUsername(username: String): com.dmitry.yume.domain.repository.ProfileDataResult<Boolean> = error("not used")
        override suspend fun suggestUsername(displayName: String): com.dmitry.yume.domain.repository.ProfileDataResult<String> = error("not used")
        override suspend fun changePassword(currentPassword: String, newPassword: String): OperationResult = error("not used")
        override suspend fun changeEmail(newEmail: String, password: String): OperationResult = error("not used")
        override suspend fun uploadAvatar(bytes: ByteArray, mimeType: String): OperationResult = error("not used")
        override suspend fun removeAvatar(): OperationResult = error("not used")
    }
}
