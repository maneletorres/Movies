package com.manishsputnikcorporation.movies.ui.screens.auth.login

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.manishsputnikcorporation.movies.ui.navigation.LoginScreen
import com.manishsputnikcorporation.movies.ui.navigation.MoviesHome
import com.manishsputnikcorporation.movies.ui.navigation.RecoverPasswordScreen
import com.manishsputnikcorporation.movies.ui.navigation.SignUpScreen
import com.manishsputnikcorporation.movies.utils.manager.AnalyticsManager
import com.manishsputnikcorporation.movies.utils.manager.AuthManager
import com.manishsputnikcorporation.movies.utils.manager.AuthRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel
class LoginViewModel @Inject constructor(private val analyticsManager: AnalyticsManager, private val authManager: AuthManager) :
    ViewModel() {

    private val _loginEvent: Channel<String> = Channel()
    val loginEvent: Flow<String> = _loginEvent.receiveAsFlow()

    @SuppressLint("ComposableNaming") @Composable fun trackScreen() = analyticsManager.trackScreen(screenName = LoginScreen.route)

    // TODO: to find out an alternative for uncouple AuthManager from this VM.
    suspend fun incognitoSignIn(onNavigation: (String, String) -> Unit) {
        analyticsManager.trackButtonClick(buttonName = "incognito_sign_in")
        when (val result = authManager.signInAnonymously()) {
            is AuthRes.Success -> {
                analyticsManager.trackEvent(eventName = FirebaseAnalytics.Event.LOGIN, params = Bundle())
                onNavigation(MoviesHome.route, LoginScreen.route)
            }
            is AuthRes.Error -> {
                analyticsManager.trackError(errorType = result.errorMessage)
                _loginEvent.send(element = result.errorMessage)
            }
        }
    }

    fun navigateToSignUpScreen(onNavigation: (String, String) -> Unit) {
        analyticsManager.trackButtonClick(buttonName = "email_and_password_sign_in")
        onNavigation(SignUpScreen.route, LoginScreen.route)
    }

    fun navigateToPasswordRecoveryScreen(onNavigation: (String, String) -> Unit) {
        analyticsManager.trackButtonClick(buttonName = "forgotten_password")
        onNavigation(RecoverPasswordScreen.route, LoginScreen.route)
    }

    fun launchGoogleSignIn(context: Context, onNavigation: (String, String) -> Unit) {
        val request: GetCredentialRequest =
            GetCredentialRequest.Builder().addCredentialOption(credentialOption = authManager.getGetSignInWithGoogleOption()).build()

        viewModelScope.launch {
            // TODO: mantener esto en estado para luego cerrarlo con credentialManager.clearCredentialState(clearRequest)
            // TODO: esto va por inyección de dependencias
            // TODO: actualizar la foto y el nombre con los datos obtenidos en Home
            val credentialManager: CredentialManager = CredentialManager.create(context)
            try {
                val result: GetCredentialResponse = credentialManager.getCredential(request = request, context = context)
                when (val result = authManager.signInWithGoogle(result = result)) {
                    is AuthRes.Success -> {
                        analyticsManager.trackEvent(eventName = FirebaseAnalytics.Event.LOGIN, params = Bundle())
                        onNavigation(MoviesHome.route, LoginScreen.route)
                    }
                    is AuthRes.Error -> result.errorMessage.sendErrorEvent()
                }
            } catch (e: Exception) {
                e.message.sendErrorEvent()
            }
        }
    }

    // region Helper methods
    private suspend fun String?.sendErrorEvent() {
        val errorMessage = orEmpty()
        Timber.e(javaClass.simpleName, "Exception: $errorMessage")
        analyticsManager.trackError(errorType = errorMessage)
        _loginEvent.send(element = errorMessage)
    }
    // endregion
}
