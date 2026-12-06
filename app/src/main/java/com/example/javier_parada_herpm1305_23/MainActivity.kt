
package com.example.javier_parada_herpm1305_23

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.javier_parada_herpm1305_23.dao.InfraccionDAO
import com.example.javier_parada_herpm1305_23.model.Infraccion

class MainActivity : AppCompatActivity() {

    private lateinit var dao: InfraccionDAO

    private lateinit var etRutInspector: EditText
    private lateinit var etNombreLocal: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etInfraccion: EditText
    private lateinit var tvListadoInfracciones: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Inicializar acceso a SQLite.
        dao = InfraccionDAO(this)

        // Vincular controles de la pantalla.
        etRutInspector = findViewById(R.id.etRutInspector)
        etNombreLocal = findViewById(R.id.etNombreLocal)
        etDireccion = findViewById(R.id.etDireccion)
        etInfraccion = findViewById(R.id.etInfraccion)
        tvListadoInfracciones = findViewById(R.id.tvListadoInfracciones)

        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)

        // Mostrar los registros almacenados.
        cargarInfracciones()

        // Registrar una nueva infracción.
        btnRegistrar.setOnClickListener {
            registrarInfraccion()
        }
    }

    private fun registrarInfraccion() {

        val rut = etRutInspector.text.toString().trim()
        val nombre = etNombreLocal.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val descripcion = etInfraccion.text.toString().trim()

        // Validar que los campos estén completos.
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
        etRutInspector.text.clear()
        etNombreLocal.text.clear()
        etDireccion.text.clear()
        etInfraccion.text.clear()

        etRutInspector.requestFocus()
    }

    override fun onDestroy() {
        super.onDestroy()

        if (::dao.isInitialized) {
            dao.cerrar()
        }
    }
}
