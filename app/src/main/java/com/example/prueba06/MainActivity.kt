package com.example.prueba06

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private val listaGlobalTareas = ArrayList<Tarea>()
    private val listaFiltrada = ArrayList<Tarea>()
    private lateinit var adaptador: TareasAdapter

    private var fechaHoraSeleccionada: String = ""
    private var filtroActual: String = "TODAS"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLayout)) { vista, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(systemBars.left + 48, systemBars.top + 48, systemBars.right + 48, systemBars.bottom + 48)
            insets
        }

        val tilNuevaTarea = findViewById<TextInputLayout>(R.id.tilNuevaTarea)
        val etNuevaTarea = findViewById<TextInputEditText>(R.id.etNuevaTarea)
        val btnSeleccionarFecha = findViewById<MaterialButton>(R.id.btnSeleccionarFecha)
        val btnAgregar = findViewById<MaterialButton>(R.id.btnAgregar)
        val toggleGroupFiltro = findViewById<MaterialButtonToggleGroup>(R.id.toggleGroupFiltro)
        val rvTareas = findViewById<RecyclerView>(R.id.rvTareas)

        // Configurar Adapter
        adaptador = TareasAdapter(
            listaFiltrada,
            onCambioEstado = { posicion, estaTerminada ->
                val tarea = listaFiltrada[posicion]
                tarea.esTerminada = estaTerminada
                aplicarFiltro(filtroActual)
            },
            onEliminar = { posicion ->
                val tarea = listaFiltrada[posicion]
                listaGlobalTareas.remove(tarea)
                aplicarFiltro(filtroActual)
                Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show()
            }
        )

        rvTareas.layoutManager = LinearLayoutManager(this)
        rvTareas.adapter = adaptador

        // Diálogo para Fecha y Hora
        btnSeleccionarFecha.setOnClickListener {
            val calendario = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                TimePickerDialog(this, { _, hourOfDay, minute ->
                    val minutoFormateado = String.format("%02d", minute)
                    fechaHoraSeleccionada = "$dayOfMonth/${month + 1}/$year $hourOfDay:$minutoFormateado"
                    btnSeleccionarFecha.text = fechaHoraSeleccionada
                }, calendario.get(Calendar.HOUR_OF_DAY), calendario.get(Calendar.MINUTE), true).show()
            }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Agregar Tarea
        btnAgregar.setOnClickListener {
            val textoTarea = etNuevaTarea.text?.toString()?.trim() ?: ""

            if (textoTarea.isNotEmpty()) {
                tilNuevaTarea.error = null
                val nuevaTarea = Tarea(titulo = textoTarea, fechaHora = fechaHoraSeleccionada)
                listaGlobalTareas.add(nuevaTarea)

                // Reiniciar campos
                etNuevaTarea.text?.clear()
                fechaHoraSeleccionada = ""
                btnSeleccionarFecha.text = "Asignar Fecha/Hora"

                aplicarFiltro(filtroActual)
            } else {
                tilNuevaTarea.error = "Escribe una tarea primero"
            }
        }

        // Eventos de filtro de botones (Todas, Pendientes, Terminadas)
        toggleGroupFiltro.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                filtroActual = when (checkedId) {
                    R.id.btnFiltroPendientes -> "PENDIENTES"
                    R.id.btnFiltroTerminadas -> "TERMINADAS"
                    else -> "TODAS"
                }
                aplicarFiltro(filtroActual)
            }
        }
    }

    private fun aplicarFiltro(filtro: String) {
        listaFiltrada.clear()
        when (filtro) {
            "PENDIENTES" -> listaFiltrada.addAll(listaGlobalTareas.filter { !it.esTerminada })
            "TERMINADAS" -> listaFiltrada.addAll(listaGlobalTareas.filter { it.esTerminada })
            else -> listaFiltrada.addAll(listaGlobalTareas)
        }
        adaptador.notifyDataSetChanged()
    }
}