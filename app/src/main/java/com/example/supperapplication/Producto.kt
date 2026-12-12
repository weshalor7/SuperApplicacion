package com.example.supperapplication

/**
 * Model de dades que representa un producte alimentari amb els seus valors nutricionals.
 *
 * @property id Identificador únic del producte per poder editar-lo o eliminar-lo amb seguretat.
 * @property nombre Nom descriptiu del producte o àpat.
 * @property precio Preu formatat (ex. "1,38 €").
 * @property proteinas Quantitat de proteïnes formatada (ex. "35g").
 * @property calorias Valor energètic en quilocalories (ex. "403").
 * @property supermercado Supermercat on es ven el producte ("Mercadona", "Carrefour" o "Lidl").
 */
data class Producto(
    val id: Int,
    val nombre: String,
    val precio: String,
    val proteinas: String,
    val calorias: String,
    val supermercado: String = "Carrefour"
)