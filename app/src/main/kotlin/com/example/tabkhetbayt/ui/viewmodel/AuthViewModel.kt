package com.example.tabkhetbayt.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tabkhetbayt.data.model.UserRole
import com.example.tabkhetbayt.data.model.UserSession
import com.example.tabkhetbayt.data.repository.TabkhetBaytRepository
import com.example.tabkhetbayt.data.validation.ApiValidators
import com.example.tabkhetbayt.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
)

class AuthViewModel(
  private val repository: TabkhetBaytRepository = AppContainer.repository,
) : ViewModel() {

  val currentUser: StateFlow<UserSession?> = repository.currentUser

  private val _uiState = MutableStateFlow(AuthUiState())
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

  fun login(phone: String, password: String, onSuccess: (UserSession) -> Unit) {
    ApiValidators.validateLogin(phone, password)?.let { err ->
      _uiState.value = AuthUiState(errorMessage = err)
      return
    }
    viewModelScope.launch {
      _uiState.value = AuthUiState(isLoading = true)
      val result = repository.login(phone, password)
      result.onSuccess { session ->
        _uiState.value = AuthUiState()
        onSuccess(session)
      }.onFailure { err ->
        _uiState.value = AuthUiState(errorMessage = err.message ?: "تعذّر تسجيل الدخول")
      }
    }
  }

  fun register(
    name: String,
    phone: String,
    password: String,
    role: UserRole,
    onSuccess: (UserSession) -> Unit,
  ) {
    ApiValidators.validateRegister(name, phone, password)?.let { err ->
      _uiState.value = AuthUiState(errorMessage = err)
      return
    }
    viewModelScope.launch {
      _uiState.value = AuthUiState(isLoading = true)
      val result = repository.register(name, phone, password, role)
      result.onSuccess { session ->
        _uiState.value = AuthUiState()
        onSuccess(session)
      }.onFailure { err ->
        _uiState.value = AuthUiState(errorMessage = err.message ?: "تعذّر إنشاء الحساب")
      }
    }
  }

  fun logout() {
    viewModelScope.launch { repository.logout() }
  }

  fun clearError() {
    _uiState.value = _uiState.value.copy(errorMessage = null)
  }
}
