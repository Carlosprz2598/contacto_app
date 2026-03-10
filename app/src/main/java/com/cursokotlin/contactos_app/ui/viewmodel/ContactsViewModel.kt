package com.cursokotlin.contactos_app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.contactos_app.data.entity.ContactEntity
import com.cursokotlin.contactos_app.data.repository.ContactRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ContactsViewModel(private val repo: ContactRepository) : ViewModel() {

    val contacts: StateFlow<List<ContactEntity>> =
        repo.getAllContacts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selected = MutableStateFlow<ContactEntity?>(null)
    val selected: StateFlow<ContactEntity?> = _selected.asStateFlow()

    fun loadContact(id: Int) {
        viewModelScope.launch {
            _selected.value = repo.getContactById(id)
        }
    }

    fun saveContact(
        id: Int?,
        name: String,
        phone: String,
        email: String,
        photoUri: String?
    ) {
        viewModelScope.launch {
            if (id == null) {
                repo.insert(
                    ContactEntity(
                        name = name,
                        phone = phone,
                        email = email,
                        photoUri = photoUri
                    )
                )
            } else {
                repo.update(
                    ContactEntity(
                        id = id,
                        name = name,
                        phone = phone,
                        email = email,
                        photoUri = photoUri
                    )
                )
            }
        }
    }

    fun deleteContact(contact: ContactEntity) {
        viewModelScope.launch {
            repo.delete(contact)
        }
    }
}