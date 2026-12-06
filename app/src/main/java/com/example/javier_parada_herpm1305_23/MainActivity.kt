
package com.example.javier_parada_herpm1305_23

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.javier_parada_herpm1305_23.dao.InfraccionDAO
import com.example.javier_parada_herpm1305_23.model.Infraccion

class MainActivity : AppCompatActivity() {

    private lateinit var dao: InfraccionDAO

    private lateinit var etBuscarFolio: EditText
    private lateinit var etRutInspector: EditText
    private lateinit var etNombreLocal: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etInfraccion: EditText
    private lateinit var tvListadoInfracciones: TextView

    private lateinit var btnRegistrar: Button
    private lateinit var btnBuscar: Button
    private lateinit var btnActualizar: Button

    // Guarda el folio del registro que se está modificando.
    private var folioEnEdicion: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar acceso a SQLite.
        dao = InfraccionDAO(this)

        // Vincular controles de la pantalla.
        etBuscarFolio = findViewById(R.id.etBuscarFolio)
        etRutInspector = findViewById(R.id.etRutInspector)
        etNombreLocal = findViewById(R.id.etNombreLocal)
        etDireccion = findViewById(R.id.etDireccion)
        etInfraccion = findViewById(R.id.etInfraccion)
        tvListadoInfracciones = findViewById(R.id.tvListadoInfracciones)

        btnRegistrar = findViewById(R.id.btnRegistrar)
        btnBuscar = findViewById(R.id.btnBuscar)
        btnActualizar = findViewById(R.id.btnActualizar)

        // Mostrar los registros almacenados.
        cargarInfracciones()

        // Registrar una nueva infracción.
        btnRegistrar.setOnClickListener {
            registrarInfraccion()
        }

        // Buscar una infracción por su folio.
        btnBuscar.setOnClickListener {
            buscarInfraccion()
        }

        // Guardar los cambios de una infracción.
        btnActualizar.setOnClickListener {
            actualizarInfraccion()
        }
    }

    private fun registrarInfraccion() {

        val rut = etRutInspector.text.toString().trim()
        val nombre = etNombreLocal.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val descripcion = etInfraccion.text.toString().trim()

        if (
            rut.isEmpty() ||
            nombre.isEmpty() ||
            direccion.isEmpty() ||
            descripcion.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Completa todos los campos.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val nuevaInfraccion = Infraccion(
            folio = 0,
            rutInspector = rut,
            nombreLocal = nombre,
            direccion = direccion,
            infraccion = descripcion
        )

        try {
            val folioGenerado = dao.insertar(nuevaInfraccion)

            if (folioGenerado != -1L) {

                Toast.makeText(
                    this,
                    "Infracción registrada. Folio: $folioGenerado",
                    Toast.LENGTH_LONG
                ).show()

                limpiarFormulario()
                cargarInfracciones()

            } else {
                Toast.makeText(
                    this,
                    "No fue posible registrar la infracción.",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error al guardar: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun buscarInfraccion() {

        val folioTexto = etBuscarFolio.text.toString().trim()

        if (folioTexto.isEmpty()) {
            Toast.makeText(
                this,
                "Ingresa un folio para buscar.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val folio = folioTexto.toIntOrNull()

        if (folio == null || folio <= 0) {
            Toast.makeText(
                this,
                "Ingresa un folio válido.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            val infraccionEncontrada = dao.obtenerPorFolio(folio)

            if (infraccionEncontrada != null) {

                // Cargar los datos encontrados en el formulario.
                etRutInspector.setText(infraccionEncontrada.rutInspector)
                etNombreLocal.setText(infraccionEncontrada.nombreLocal)
                etDireccion.setText(infraccionEncontrada.direccion)
                etInfraccion.setText(infraccionEncontrada.infraccion)

                // Conservar el folio original.
                folioEnEdicion = infraccionEncontrada.folio

                // Mostrar el botón de actualización.
                btnRegistrar.visibility = View.GONE
                btnActualizar.visibility = View.VISIBLE

                Toast.makeText(
                    this,
                    "Infracción encontrada. Folio: $folio",
                    Toast.LENGTH_SHORT
                ).show()

            } else {
                Toast.makeText(
                    this,
                    "No existe una infracción con ese folio.",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error al buscar: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun actualizarInfraccion() {

        val folio = folioEnEdicion

        if (folio == null) {
            Toast.makeText(
                this,
                "Primero debes buscar una infracción.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val rut = etRutInspector.text.toString().trim()
        val nombre = etNombreLocal.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val descripcion = etInfraccion.text.toString().trim()

        if (
            rut.isEmpty() ||
            nombre.isEmpty() ||
            direccion.isEmpty() ||
            descripcion.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Completa todos los campos.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Se utiliza el folio original, sin permitir su modificación.
        val infraccionActualizada = Infraccion(
            folio = folio,
            rutInspector = rut,
            nombreLocal = nombre,
            direccion = direccion,
            infraccion = descripcion
        )

        try {
            val filasActualizadas = dao.actualizar(infraccionActualizada)

            if (filasActualizadas > 0) {

                Toast.makeText(
                    this,
                    "Infracción actualizada. Folio: $folio",
                    Toast.LENGTH_LONG
                ).show()

                limpiarFormulario()
                cargarInfracciones()

            } else {
                Toast.makeText(
                    this,
                    "No fue posible actualizar la infracción.",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error al actualizar: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun cargarInfracciones() {

        try {
            val infracciones = dao.obtenerTodas()

            if (infracciones.isEmpty()) {
                tvListadoInfracciones.text =
                    "Todavía no hay infracciones registradas."
                return
            }

            val resultado = StringBuilder()

            for (item in infracciones) {
                resultado.append("Folio: ${item.folio}\n")
                resultado.append("Inspector: ${item.rutInspector}\n")
                resultado.append("Establecimiento: ${item.nombreLocal}\n")
                resultado.append("Dirección: ${item.direccion}\n")
                resultado.append("Infracción: ${item.infraccion}\n")
                resultado.append("------------------------------\n\n")
            }

            tvListadoInfracciones.text = resultado.toString()

        } catch (e: Exception) {
            tvListadoInfracciones.text =
                "Error al consultar las infracciones: ${e.message}"
        }
    }

    private fun limpiarFormulario() {

        etBuscarFolio.text.clear()
        etRutInspector.text.clear()
        etNombreLocal.text.clear()
        etDireccion.text.clear()
        etInfraccion.text.clear()

        // Salir del modo de edición.
        folioEnEdicion = null

        btnActualizar.visibility = View.GONE
        btnRegistrar.visibility = View.VISIBLE

        etRutInspector.requestFocus()
    }

    override fun onDestroy() {
        super.onDestroy()

        if (::dao.isInitialized) {
            dao.cerrar()
        }
    }
}
