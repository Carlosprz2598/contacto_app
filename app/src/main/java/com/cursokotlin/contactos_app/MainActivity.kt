package com.cursokotlin.contactos_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.cursokotlin.contactos_app.data.db.AppDatabase
import com.cursokotlin.contactos_app.data.repository.ContactRepository
import com.cursokotlin.contactos_app.ui.navigation.AppNav
import com.cursokotlin.contactos_app.ui.viewmodel.ContactsViewModel
import com.cursokotlin.contactos_app.ui.viewmodel.ContactsViewModelFactory
import com.cursokotlin.contactos_app.ui.theme.Contactos_appTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        val repo = ContactRepository(db.contactDao())
        val vm = ViewModelProvider(this, ContactsViewModelFactory(repo))[ContactsViewModel::class.java]

        setContent {
            Contactos_appTheme {
                AppNav(vm)
            }
        }
    }
}