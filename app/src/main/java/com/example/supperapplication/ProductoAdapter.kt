package com.example.supperapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adaptador del [RecyclerView] encarregat de vincular la llista de [Producto]
 * amb les targetes visuals (`item_producto.xml`) i delegar els esdeveniments de clic.
 *
 * @property onEditarClick Callback executat quan l'usuari prem el botó d'editar un producte.
 * @property onEliminarClick Callback executat quan l'usuari prem el botó d'eliminar un producte.
 */
class ProductoAdapter(
    private val onEditarClick: (Producto) -> Unit,
    private val onEliminarClick: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    private var listaProductos: List<Producto> = emptyList()

    /**
     * ViewHolder que manté les referències a les vistes de cada targeta de producte
     * per evitar crides repetides a `findViewById`.
     */
    class ProductoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreProducto)
        val tvPrecio: TextView = view.findViewById(R.id.tvPrecioProducto)
        val tvProteinas: TextView = view.findViewById(R.id.tvProteinasProducto)
        val tvCalorias: TextView = view.findViewById(R.id.tvCaloriasProducto)
        val btnEditar: Button = view.findViewById(R.id.btnEditarProducto)
        val btnBorrar: Button = view.findViewById(R.id.btnBorrarProducto)
    }

    /**
     * Actualitza la llista de productes mostrada al RecyclerView i notifica els canvis.
     */
    fun setProductos(nuevosProductos: List<Producto>) {
        listaProductos = nuevosProductos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]
        val context = holder.itemView.context

        holder.tvNombre.text = producto.nombre
        holder.tvPrecio.text = producto.precio
        holder.tvProteinas.text = context.getString(R.string.formato_proteina, producto.proteinas)
        holder.tvCalorias.text = context.getString(R.string.formato_calorias, producto.calorias)

        holder.btnEditar.contentDescription = context.getString(R.string.desc_editar_producto, producto.nombre)
        holder.btnBorrar.contentDescription = context.getString(R.string.desc_borrar_producto, producto.nombre)

        holder.btnEditar.setOnClickListener {
            onEditarClick(producto)
        }

        holder.btnBorrar.setOnClickListener {
            onEliminarClick(producto)
        }
    }

    override fun getItemCount(): Int = listaProductos.size
}