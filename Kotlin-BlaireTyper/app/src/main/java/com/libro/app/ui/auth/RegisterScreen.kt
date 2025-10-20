package com.libro.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.libro.app.common.UiState
import com.libro.app.navigation.Screen
import com.libro.app.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
  onNavigate: (String) -> Unit,
  viewModel: RegisterViewModel = hiltViewModel()
) {
  var phone by remember { mutableStateOf("") }
  var username by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  val state by viewModel.state.collectAsStateWithLifecycle()

  LaunchedEffect(state) {
    when (val s = state) {
      is UiState.Success -> {
        onNavigate(Screen.MainRoot.route)
        viewModel.clear()
      }
      else -> { }
    }
  }

  Scaffold { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(text = "Create account", style = MaterialTheme.typography.headlineMedium)

      Spacer(Modifier.height(24.dp))

      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Phone") },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(Modifier.height(12.dp))

      OutlinedTextField(
        value = username,
        onValueChange = { username = it },
        label = { Text("Username") },
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(Modifier.height(12.dp))

      OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              imageVector = if (passwordVisible) androidx.compose.material.icons.Icons.Filled.Visibility else androidx.compose.material.icons.Icons.Filled.VisibilityOff,
              contentDescription = if (passwordVisible) "Hide password" else "Show password"
            )
          }
        },
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(Modifier.height(20.dp))

      Button(
        onClick = { viewModel.register(phone, username, password) },
        enabled = state !is UiState.Loading,
        modifier = Modifier.fillMaxWidth()
      ) {
        if (state is UiState.Loading) {
          CircularProgressIndicator(modifier = Modifier.size(16.dp))
        } else {
          Text("Sign Up")
        }
      }

      val errorState = state as? UiState.Error
      if (errorState != null) {
        Spacer(Modifier.height(12.dp))
        Text(
          text = errorState.message,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodyMedium
        )
      }

      Spacer(Modifier.height(8.dp))
      TextButton(onClick = { onNavigate(Screen.Login.route) }) {
        Text("Already have an account? Sign in")
      }
    }
  }
}

