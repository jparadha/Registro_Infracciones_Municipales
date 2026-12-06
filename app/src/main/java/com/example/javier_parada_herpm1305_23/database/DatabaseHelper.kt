
package com.example.javier_parada_herpm1305_23.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "MunicipalidadDB.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_INFRACCIONES = "infracciones"

        const val COL_FOLIO = "folio"
        const val COL_RUT_INSPECTOR = "rut_inspector"
        const val COL_NOMBRE_LOCAL = "nombre_local"
        const val COL_DIRECCION = "direccion"
        const val COL_INFRACCION = "infraccion"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createTable = """
            CREATE TABLE $TABLE_INFRACCIONES (
                $COL_FOLIO INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_RUT_INSPECTOR TEXT NOT NULL,
                $COL_NOMBRE_LOCAL TEXT NOT NULL,
                $COL_DIRECCION TEXT NOT NULL,
                $COL_INFRACCION TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Aquí se implementarán futuras actualizaciones
        // de la estructura de la base de datos.
    }
}
