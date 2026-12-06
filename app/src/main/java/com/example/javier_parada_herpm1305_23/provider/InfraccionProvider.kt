
package com.example.javier_parada_herpm1305_23.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.sqlite.SQLiteQueryBuilder
import android.net.Uri
import com.example.javier_parada_herpm1305_23.database.DatabaseHelper

class InfraccionProvider : ContentProvider() {

    private lateinit var dbHelper: DatabaseHelper

    companion object {
        const val AUTHORITY =
            "com.example.javier_parada_herpm1305_23.provider"

        const val PATH_INFRACCIONES = "infracciones"

        val CONTENT_URI: Uri =
            Uri.parse("content://$AUTHORITY/$PATH_INFRACCIONES")

        private const val INFRACCIONES = 1

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_INFRACCIONES, INFRACCIONES)
        }
    }

    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        dbHelper = DatabaseHelper(ctx)
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {

        if (uriMatcher.match(uri) != INFRACCIONES) {
            throw IllegalArgumentException("URI no reconocida: $uri")
        }

        val queryBuilder = SQLiteQueryBuilder().apply {
            tables = DatabaseHelper.TABLE_INFRACCIONES
        }

        val cursor = queryBuilder.query(
            dbHelper.readableDatabase,
            projection,
            selection,
            selectionArgs,
            null,
            null,
            sortOrder ?: "${DatabaseHelper.COL_FOLIO} DESC"
        )

        cursor.setNotificationUri(
            context?.contentResolver,
            uri
        )

        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            INFRACCIONES ->
                "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_INFRACCIONES"

            else ->
                throw IllegalArgumentException("URI no reconocida: $uri")
        }
    }

    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? {
        throw UnsupportedOperationException(
            "El proveedor solo permite consultar infracciones."
        )
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "El proveedor solo permite consultar infracciones."
        )
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "El proveedor solo permite consultar infracciones."
        )
    }
}
