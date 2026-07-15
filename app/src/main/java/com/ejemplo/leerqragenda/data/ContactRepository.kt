package com.ejemplo.leerqragenda.data

import android.content.ContentResolver
import android.database.Cursor
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Note

data class ContactInfo(
    val name: String,
    val phone: String,
    val note: String
)

class ContactRepository(private val contentResolver: ContentResolver) {

    fun buscarPorNota(textoBusqueda: String): List<ContactInfo> {
        val resultados = mutableListOf<ContactInfo>()

        val projection = arrayOf(
            Note.CONTACT_ID,
            Note.NOTE
        )

        val selection = "${Note.MIMETYPE} = ? AND ${Note.NOTE} LIKE ?"
        val selectionArgs = arrayOf(
            Note.CONTENT_ITEM_TYPE,
            "%$textoBusqueda%"
        )

        val cursor: Cursor? = contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )

        cursor?.use { c ->
            val idIndex = c.getColumnIndex(Note.CONTACT_ID)
            val noteIndex = c.getColumnIndex(Note.NOTE)

            while (c.moveToNext()) {
                val contactId = c.getLong(idIndex)
                val noteText = c.getString(noteIndex) ?: ""

                val name = getContactName(contactId)
                val phone = getContactPhone(contactId)

                resultados.add(ContactInfo(name, phone, noteText))
            }
        }

        return resultados
    }

    private fun getContactName(contactId: Long): String {
        val projection = arrayOf(ContactsContract.Contacts.DISPLAY_NAME)
        val cursor = contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            projection,
            "${ContactsContract.Contacts._ID} = ?",
            arrayOf(contactId.toString()),
            null
        )
        val name = cursor?.use { c ->
            if (c.moveToFirst()) {
                c.getString(c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)) ?: ""
            } else ""
        } ?: ""
        cursor?.close()
        return name
    }

    private fun getContactPhone(contactId: Long): String {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId.toString()),
            null
        )
        val phone = cursor?.use { c ->
            if (c.moveToFirst()) {
                c.getString(c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)) ?: ""
            } else ""
        } ?: ""
        cursor?.close()
        return phone
    }

    fun obtenerTodosLosContactos(): List<ContactInfo> {
        val resultados = mutableListOf<ContactInfo>()

        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME
        )

        val cursor = contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            projection,
            null, null, null
        )

        cursor?.use { c ->
            val idIndex = c.getColumnIndex(ContactsContract.Contacts._ID)
            val nameIndex = c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)

            while (c.moveToNext()) {
                val contactId = c.getLong(idIndex)
                val name = c.getString(nameIndex) ?: ""
                val phone = getContactPhone(contactId)
                resultados.add(ContactInfo(name, phone, ""))
            }
        }

        return resultados
    }
}
