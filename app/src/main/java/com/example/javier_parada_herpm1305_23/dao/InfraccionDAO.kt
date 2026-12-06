
package com.example.javier_parada_herpm1305_23.dao

import android.content.ContentValues
import android.content.Context
import com.example.javier_parada_herpm1305_23.database.DatabaseHelper
import com.example.javier_parada_herpm1305_23.model.Infraccion

class InfraccionDAO(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    // Registrar una nueva infracción.
    // SQLite genera automáticamente el folio.
    fun insertar(infraccion: Infraccion): Long {
        val db = dbHelper.writableDatabase

        val valores = ContentValues().apply {
            put(DatabaseHelper.COL_RUT_INSPECTOR, infraccion.rutInspector)
            put(DatabaseHelper.COL_NOMBRE_LOCAL, infraccion.nombreLocal)
            put(DatabaseHelper.COL_DIRECCION, infraccion.direccion)
            put(DatabaseHelper.COL_INFRACCION, infraccion.infraccion)
        }

        return db.insert(
            DatabaseHelper.TABLE_INFRACCIONES,
            null,
            valores
        )
    }

    // Consultar todas las infracciones.
    fun obtenerTodas(): List<Infraccion> {
        val lista = mutableListOf<Infraccion>()
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_INFRACCIONES,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COL_FOLIO} DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Infraccion(
                        folio = it.getInt(
                            it.getColumnIndexOrThrow(DatabaseHelper.COL_FOLIO)
                        ),
                        rutInspector = it.getString(
                            it.getColumnIndexOrThrow(DatabaseHelper.COL_RUT_INSPECTOR)
                        ),
                        nombreLocal = it.getString(
                            it.getColumnIndexOrThrow(DatabaseHelper.COL_NOMBRE_LOCAL)
                        ),
                        direccion = it.getString(
                            it.getColumnIndexOrThrow(DatabaseHelper.COL_DIRECCION)
                        ),
                        infraccion = it.getString(
                            it.getColumnIndexOrThrow(DatabaseHelper.COL_INFRACCION)
                        )
                    )
                )
            }
        }

        return lista
    }

    // Consultar una infracción por su folio.
    fun obtenerPorFolio(folio: Int): Infraccion? {
        val db = dbHelper.readableDatabase

        val cursor = db.query(
            DatabaseHelper.TABLE_INFRACCIONES,
            null,
            "${DatabaseHelper.COL_FOLIO} = ?",
            arrayOf(folio.toString()),
            null,
            null,
            null
        )

        cursor.use {
            if (it.moveToFirst()) {
                return Infraccion(
                    folio = it.getInt(
                        it.getColumnIndexOrThrow(DatabaseHelper.COL_FOLIO)
                    ),
                    rutInspector = it.getString(
                        it.getColumnIndexOrThrow(DatabaseHelper.COL_RUT_INSPECTOR)
                    ),
                    nombreLocal = it.getString(
                        it.getColumnIndexOrThrow(DatabaseHelper.COL_NOMBRE_LOCAL)
                    ),
                    direccion = it.getString(
                        it.getColumnIndexOrThrow(DatabaseHelper.COL_DIRECCION)
                    ),
                    infraccion = it.getString(
                        it.getColumnIndexOrThrow(DatabaseHelper.COL_INFRACCION)
                    )
                )
            }
        }

        return null
    }

    // Actualizar los datos de una infracción.
    // El folio se conserva y no puede modificarse.
    fun actualizar(infraccion: Infraccion): Int {
        val db = dbHelper.writableDatabase

        val valores = ContentValues().apply {
            put(DatabaseHelper.COL_RUT_INSPECTOR, infraccion.rutInspector)
            put(DatabaseHelper.COL_NOMBRE_LOCAL, infraccion.nombreLocal)
            put(DatabaseHelper.COL_DIRECCION, infraccion.direccion)
            put(DatabaseHelper.COL_INFRACCION, infraccion.infraccion)
        }

        return db.update(
            DatabaseHelper.TABLE_INFRACCIONES,
            valores,
            "${DatabaseHelper.COL_FOLIO} = ?",
            arrayOf(infraccion.folio.toString())
        )
    }

    // Cerrar el acceso a la base de datos.
    fun cerrar() {
        dbHelper.close()
    }
}
