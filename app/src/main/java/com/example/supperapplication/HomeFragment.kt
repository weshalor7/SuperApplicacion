package com.example.supperapplication

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Fragment principal que mostra la llista de productes mitjançant un [RecyclerView]
 * i permet gestionar-los (afegir, eliminar, editar i filtrar) a través de [ProductosViewModel].
 */
class HomeFragment : Fragment() {

    private lateinit var viewModel: ProductosViewModel
    private lateinit var btnMercadona: Button
    private lateinit var btnCarrefour: Button
    private lateinit var btnLidl: Button
    private lateinit var productoAdapter: ProductoAdapter
    private lateinit var recyclerView: RecyclerView

    private var supermercadoActual: String = "Tots"

    // Launcher preparat perquè EditItemActivity retorni el producte modificat
    private val editItemLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val data = result.data!!
            val id = data.getIntExtra("EXTRA_ID", -1)
            val nombre = data.getStringExtra("EXTRA_NOMBRE") ?: ""
            val precio = data.getStringExtra("EXTRA_PRECIO") ?: ""
            val proteinas = data.getStringExtra("EXTRA_PROTEINAS") ?: ""
            val calorias = data.getStringExtra("EXTRA_CALORIAS") ?: ""
            val supermercado = data.getStringExtra("EXTRA_SUPERMERCADO") ?: "Carrefour"

            if (id != -1) {
                val actualizado = Producto(id, nombre, precio, proteinas, calorias, supermercado)
                viewModel.actualitzarProducte(actualizado)
                Toast.makeText(
                    requireContext(),
                    getString(R.string.msg_producte_actualitzat, nombre),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_home_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[ProductosViewModel::class.java]

        // 1. Configurar RecyclerView i Adapter primer per evitar errors d'inicialització
        recyclerView = view.findViewById(R.id.rvListaProductos)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        productoAdapter = ProductoAdapter(
            onEditarClick = { producto ->
                val intent = Intent(requireContext(), EditItemActivity::class.java).apply {
                    putExtra("EXTRA_ID", producto.id)
                    putExtra("EXTRA_NOMBRE", producto.nombre)
                    putExtra("EXTRA_PRECIO", producto.precio)
                    putExtra("EXTRA_PROTEINAS", producto.proteinas)
                    putExtra("EXTRA_CALORIAS", producto.calorias)
                    putExtra("EXTRA_SUPERMERCADO", producto.supermercado)
                }
                editItemLauncher.launch(intent)
            },
            onEliminarClick = { producto ->
                viewModel.eliminarProducte(producto.id)
                Toast.makeText(
                    requireContext(),
                    getString(R.string.msg_producte_eliminat, producto.nombre),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
        recyclerView.adapter = productoAdapter

        // 2. Observar els canvis de la llista des del ViewModel
        viewModel.productos.observe(viewLifecycleOwner) { listaFiltrada ->
            productoAdapter.setProductos(listaFiltrada)
        }

        // 3. Buscador per text connectat al filtre del ViewModel i estilitzat en blanc
        val svBuscar = view.findViewById<SearchView>(R.id.svBuscarProducto)
        val blanco = ContextCompat.getColor(requireContext(), R.color.blanco)
        val grisTexto = ContextCompat.getColor(requireContext(), R.color.gris_texto)

        val searchEditText = svBuscar.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)
        searchEditText.setTextColor(blanco)
        searchEditText.setHintTextColor(grisTexto)

        val searchIcon = svBuscar.findViewById<ImageView>(androidx.appcompat.R.id.search_mag_icon)
        searchIcon.setColorFilter(blanco)

        val closeIcon = svBuscar.findViewById<ImageView>(androidx.appcompat.R.id.search_close_btn)
        closeIcon.setColorFilter(blanco)

        svBuscar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.actualitzarFiltres(text = query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.actualitzarFiltres(text = newText.orEmpty())
                return true
            }
        })

        // 4. Botons de supermercat (si es torna a prémer el mateix, mostra "Tots")
        btnMercadona = view.findViewById(R.id.btnMercadona)
        btnCarrefour = view.findViewById(R.id.btnCarrefour)
        btnLidl = view.findViewById(R.id.btnLidl)

        actualizarEstilosSupermercado("Tots")

        btnMercadona.setOnClickListener { alternarSupermercado("Mercadona") }
        btnCarrefour.setOnClickListener { alternarSupermercado("Carrefour") }
        btnLidl.setOnClickListener { alternarSupermercado("Lidl") }

        // 5. Sliders dinàmics de proteïna i calories connectats al filtre del ViewModel
        val tvProteina = view.findViewById<TextView>(R.id.tvProteina)
        val sbProteina = view.findViewById<SeekBar>(R.id.sbProteina)
        val tvCalorias = view.findViewById<TextView>(R.id.tvCalorias)
        val sbCalorias = view.findViewById<SeekBar>(R.id.sbCalorias)

        sbProteina.progress = 0
        sbCalorias.progress = 1000
        tvProteina.text = getString(R.string.formato_slider_proteina, sbProteina.progress)
        tvCalorias.text = getString(R.string.formato_slider_calorias, sbCalorias.progress)

        sbProteina.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvProteina.text = getString(R.string.formato_slider_proteina, progress)
                viewModel.actualitzarFiltres(proteinaMin = progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbCalorias.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvCalorias.text = getString(R.string.formato_slider_calorias, progress)
                viewModel.actualitzarFiltres(caloriesMax = progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // 6. Botó flotant (+) per afegir un nou producte a la llista
        val fabAfegir = view.findViewById<FloatingActionButton>(R.id.fabAfegirProducte)
        fabAfegir.setOnClickListener {
            val superNou = if (supermercadoActual == "Tots") "Carrefour" else supermercadoActual
            viewModel.afegirProducte(
                nombre = "Nou producte proteic",
                precio = "2,50 €",
                proteinas = "30g",
                calorias = "350",
                supermercado = superNou
            )
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_producte_afegit),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun alternarSupermercado(supermercado: String) {
        supermercadoActual = if (supermercadoActual == supermercado) "Tots" else supermercado
        actualizarEstilosSupermercado(supermercadoActual)
        viewModel.actualitzarFiltres(supermercat = supermercadoActual)
    }

    private fun actualizarEstilosSupermercado(supermercado: String) {
        val verdeActivo = ContextCompat.getColor(requireContext(), R.color.verde_macrosuper)
        val tarjetaInactiva = ContextCompat.getColor(requireContext(), R.color.fondo_tarjeta)
        val textoOscuro = ContextCompat.getColor(requireContext(), R.color.fondo_oscuro)
        val textoBlanco = ContextCompat.getColor(requireContext(), R.color.blanco)

        btnMercadona.backgroundTintList = ColorStateList.valueOf(tarjetaInactiva)
        btnMercadona.setTextColor(textoBlanco)

        btnCarrefour.backgroundTintList = ColorStateList.valueOf(tarjetaInactiva)
        btnCarrefour.setTextColor(textoBlanco)

        btnLidl.backgroundTintList = ColorStateList.valueOf(tarjetaInactiva)
        btnLidl.setTextColor(textoBlanco)

        when (supermercado) {
            "Mercadona" -> {
                btnMercadona.backgroundTintList = ColorStateList.valueOf(verdeActivo)
                btnMercadona.setTextColor(textoOscuro)
            }
            "Carrefour" -> {
                btnCarrefour.backgroundTintList = ColorStateList.valueOf(verdeActivo)
                btnCarrefour.setTextColor(textoOscuro)
            }
            "Lidl" -> {
                btnLidl.backgroundTintList = ColorStateList.valueOf(verdeActivo)
                btnLidl.setTextColor(textoOscuro)
            }
        }
    }
}