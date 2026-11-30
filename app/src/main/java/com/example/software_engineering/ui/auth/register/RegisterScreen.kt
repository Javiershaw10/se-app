package com.example.software_engineering.ui.auth.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.software_engineering.ui.auth.components.AuthButton
import com.example.software_engineering.ui.auth.components.AuthTextField
import com.example.software_engineering.ui.auth.components.EmailField
import com.example.software_engineering.ui.auth.components.PasswordField
import com.example.software_engineering.ui.shared.UpwiseLogo
import com.example.software_engineering.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.registerState.collectAsState()
    val emailFocus   = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val confirmFocus  = remember { FocusRequester() }

    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegisterSuccess()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(64.dp))

        // ── Logo ─────────────────────────────────────────────────────────────
        UpwiseLogo(modifier = Modifier.size(64.dp), size = 64.dp)

        Spacer(Modifier.height(32.dp))

        // ── Form heading ──────────────────────────────────────────────────────
        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Join Upwise and start your journey.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(28.dp))

        // ── Fields ────────────────────────────────────────────────────────────
        AuthTextField(
            value = state.name,
            onValueChange = viewModel::onRegisterNameChange,
            label = "Username",
            imeAction = ImeAction.Next,
            onImeAction = { emailFocus.requestFocus() }
        )

        Spacer(Modifier.height(16.dp))

        EmailField(
            value = state.email,
            onValueChange = viewModel::onRegisterEmailChange,
            imeAction = ImeAction.Next,
            onImeAction = { passwordFocus.requestFocus() },
            modifier = Modifier.focusRequester(emailFocus)
        )

        Spacer(Modifier.height(16.dp))

        PasswordField(
            value = state.password,
            onValueChange = viewModel::onRegisterPasswordChange,
            imeAction = ImeAction.Next,
            onImeAction = { confirmFocus.requestFocus() },
            modifier = Modifier.focusRequester(passwordFocus)
        )

        Spacer(Modifier.height(16.dp))

        PasswordField(
            value = state.confirmPassword,
            onValueChange = viewModel::onRegisterConfirmPasswordChange,
            label = "Confirm Password",
            imeAction = ImeAction.Done,
            onImeAction = viewModel::register,
            modifier = Modifier.focusRequester(confirmFocus)
        )

        // ── Error ─────────────────────────────────────────────────────────────
        if (state.errorMessage != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = state.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(28.dp))

        // ── Primary button ────────────────────────────────────────────────────
        AuthButton(
            text = "Create Account",
            onClick = viewModel::register,
            isLoading = state.isLoading
        )

        Spacer(Modifier.height(24.dp))

        // ── Login nav ─────────────────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Already have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onNavigateToLogin) {
                Text(
                    text = "Log In",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}
