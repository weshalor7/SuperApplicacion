package com.example.supperapplication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel encarregat de gestionar l'estat de la llista de productes i la lògica de negoci
 * (afegir, eliminar, modificar i filtrar productes) seguint el patró MVVM.
 */
class ProductosViewModel : ViewModel() {

    // Llista mestra privada amb tots els productes (font de veritat)
    private val llistaCompleta = mutableListOf(
        Producto(1, "Pit de pollastre + Arròs integral", "1,38 €", "35g", "403", "Carrefour"),
        Producto(2, "Salmó a la planxa + Patata", "3,20 €", "28g", "480", "Mercadona"),
        Producto(3, "Iogurt proteic + Civada", "1,15 €", "20g", "250", "Lidl"),
        Producto(4, "Truita de clares + Tonyina", "1,90 €", "32g", "290", "Carrefour"),
        Producto(5, "Formatge fresc batut 0% + Nous", "1,65 €", "24g", "220", "Mercadona"),
        Producto(6, "Hamburguesa de gall dindi + Pa integral", "2,45 €", "30g", "390", "Lidl")
    )

    private var nextId = 7

    // Estat actual dels filtres (preparat per al filtratge multicriteri)
    private var filtreSupermercat: String = "Tots"
    private var filtreProteinaMin: Int = 0
    private var filtreCaloriesMax: Int = 1000
    private var filtreText: String = ""

    // 1. MutableLiveData PRIVAT amb la llista visible al RecyclerView
    private val _productos = MutableLiveData<List<Producto>>()

    // 2. LiveData immutable PÚBLIC observat pel Fragment
    /** Llista observable de productes que es mostra al RecyclerView (ja filtrada). */
    val productos: LiveData<List<Producto>> = _productos

    init {
        aplicarFiltres()
    }

    /**
     * Afegeix un nou producte a la llista subjacent i refresca la vista.
     */
    fun afegirProducte(nombre: String, precio: String, proteinas: String, calorias: String, supermercado: String) {
        val nou = Producto(nextId++, nombre, precio, proteinas, calorias, supermercado)
        llistaCompleta.add(nou)
        aplicarFiltres()
    }

    /**
     * Elimina un producte de la llista subjacent pel seu [id] i refresca la vista.
     */
    fun eliminarProducte(id: Int) {
        llistaCompleta.removeAll { it.id == id }
        aplicarFiltres()
    }

    /**
     * Actualitza les dades d'un producte existent i refresca la vista.
     */
    fun actualitzarProducte(producteActualitzat: Producto) {
        val index = llistaCompleta.indexOfFirst { it.id == producteActualitzat.id }
        if (index != -1) {
            llistaCompleta[index] = producteActualitzat
            aplicarFiltres()
        }
    }

    /**
     * Actualitza els criteris de filtratge i recalcula la llista exposada a [_productos].
     */
    fun actualitzarFiltres(
        supermercat: String = filtreSupermercat,
        proteinaMin: Int = filtreProteinaMin,
        caloriesMax: Int = filtreCaloriesMax,
        text: String = filtreText
    ) {
        filtreSupermercat = supermercat
        filtreProteinaMin = proteinaMin
        filtreCaloriesMax = caloriesMax
        filtreText = text
        aplicarFiltres()
    }

    /**
     * Aplica tots els filtres actius de manera combinada sobre [llistaCompleta].
     */
    private fun aplicarFiltres() {
        val resultat = llistaCompleta.filter { prod ->
            val protNum = prod.proteinas.filter { it.isDigit() }.toIntOrNull() ?: 0
            val kcalNum = prod.calorias.filter { it.isDigit() }.toIntOrNull() ?: 0

            val coincideixSuper = filtreSupermercat == "Tots" ||
                    prod.supermercado.equals(filtreSupermercat, ignoreCase = true)
            val coincideixProt = protNum >= filtreProteinaMin
            val coincideixKcal = kcalNum <= filtreCaloriesMax
            val coincideixText = filtreText.isBlank() ||
                    prod.nombre.contains(filtreText, ignoreCase = true)

            coincideixSuper && coincideixProt && coincideixKcal && coincideixText
        }
        _productos.value = resultat
    }
}