package com.example.prueba06

data class Tarea(
    val titulo: String,
    val fechaHora: String = "",
    var esTerminada: Boolean = false
)