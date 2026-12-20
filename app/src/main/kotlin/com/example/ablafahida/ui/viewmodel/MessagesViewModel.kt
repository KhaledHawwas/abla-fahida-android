package com.example.ablafahida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ablafahida.data.model.ChatThread
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.di.AppContainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MessagesViewModel(
  private val repository: AblaFahidaRepository = AppContainer.repository,
) : ViewModel() {

  val threads: StateFlow<List<ChatThread>> = repository.chatThreads

  fun observeThread(motherId: String): Flow<ChatThread?> = repository.getChatThread(motherId)

  fun markAsRead(motherId: String) {
    repository.markThreadAsRead(motherId)
  }

  fun sendMessage(motherId: String, text: String) {
    viewModelScope.launch {
      repository.sendMessage(motherId, text)
    }
  }

  suspend fun refreshChat(motherId: String) {
    repository.refreshChat(motherId)
  }
}
