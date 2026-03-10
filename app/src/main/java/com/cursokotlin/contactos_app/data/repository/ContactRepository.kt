package com.cursokotlin.contactos_app.data.repository

import com.cursokotlin.contactos_app.data.dao.ContactDao
import com.cursokotlin.contactos_app.data.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

class ContactRepository(private val dao: ContactDao) {

    fun getAllContacts(): Flow<List<ContactEntity>> = dao.getAllContacts()

    suspend fun getContactById(id: Int): ContactEntity? = dao.getContactById(id)

    suspend fun insert(contact: ContactEntity) = dao.insertContact(contact)

    suspend fun update(contact: ContactEntity) = dao.updateContact(contact)

    suspend fun delete(contact: ContactEntity) = dao.deleteContact(contact)
}