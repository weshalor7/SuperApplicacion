package com.example.supperapplication

import java.io.Serializable

data class Producto(
    val id: Int,
    val nombre: String,
    val precio: String,
    val proteinas: String,
    val calorias: String,
    val supermercado: String = "Carrefour"
) : Serializable