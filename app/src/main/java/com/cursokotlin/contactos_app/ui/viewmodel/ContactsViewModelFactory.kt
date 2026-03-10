package com.cursokotlin.contactos_app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cursokotlin.contactos_app.data.repository.ContactRepository

class ContactsViewModelFactory(
    private val repo: ContactRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ContactsViewModel(repo) as T
    }
}
