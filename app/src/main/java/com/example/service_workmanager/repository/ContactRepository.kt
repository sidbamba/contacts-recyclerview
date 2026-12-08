package com.example.service_workmanager.repository

import android.content.Context
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Contacts(val id: Long, val name: String, val phoneNumber: String)

class ContactRepository(val context: Context) {

    suspend fun loadContacts(): List<Contacts> = withContext(Dispatchers.IO) {
        val contacts = mutableListOf<Contacts>()

        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,arrayOf(ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER), null,
            null, "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIndex = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (it.moveToNext()) {
                contacts.add(
                    Contacts(
                        id = it.getLong(idIndex),
                        name = it.getString(nameIndex),
                        phoneNumber = it.getString(numberIndex)
                    )
                )
            }
        }

        contacts.distinctBy { it.id }


    }


}