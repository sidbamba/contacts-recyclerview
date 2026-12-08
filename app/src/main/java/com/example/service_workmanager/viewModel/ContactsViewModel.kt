package com.example.service_workmanager.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.service_workmanager.repository.ContactRepository
import com.example.service_workmanager.repository.Contacts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ContactsState {
    data object Loading: ContactsState()
    data class Loaded(val contacts: List<Contacts>): ContactsState()
}

class ContactsViewModel(app: Application): AndroidViewModel(app) {

    val repository = ContactRepository(app)

    val _state = MutableStateFlow<ContactsState>(ContactsState.Loading)
    val state = _state.asStateFlow()

    fun getContacts() {
        if (_state.value is ContactsState.Loaded) return

        viewModelScope.launch {
            _state.value = ContactsState.Loading
            _state.value = ContactsState.Loaded(repository.loadContacts())
        }

    }
}