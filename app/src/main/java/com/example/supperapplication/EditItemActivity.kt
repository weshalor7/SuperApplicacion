package com.example.supperapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class EditItemActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_item2)

        // 1. Conectamos las vistas del XML
        val etName = findViewById<EditText>(R.id.etEditName)
        val etPrice = findViewById<EditText>(R.id.etEditPrice)
        val etProtein = findViewById<EditText>(R.id.etEditProtein)
        val etCalories = findViewById<EditText>(R.id.etEditCalories)
        val spinnerSuper = findViewById<Spinner>(R.id.spinnerEditSupermarket)
        val btnSave = findViewById<Button>(R.id.btnSaveItem)
        val btnCancel = findViewById<Button>(R.id.btnCancelEdit)

        // 2. Rellenamos el Spinner con los 3 supermercados
        val supermercados = listOf("Mercadona", "Carrefour", "Lidl")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, supermercados)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSuper.adapter = adapterSpinner

        // 3. Recibimos los datos enviados desde HomeFragment
        val id = intent.getIntExtra("EXTRA_ID", -1)
        val nombreActual = intent.getStringExtra("EXTRA_NOMBRE") ?: ""
        val precioActual = intent.getStringExtra("EXTRA_PRECIO") ?: ""
        val proteinasActuales = intent.getStringExtra("EXTRA_PROTEINAS") ?: ""
        val caloriasActuales = intent.getStringExtra("EXTRA_CALORIAS") ?: ""
        val superActual = intent.getStringExtra("EXTRA_SUPERMERCADO") ?: "Carrefour"

        // 4. Ponemos los datos actuales en los EditText (quitando " €" y "g" para editar cómodo)
        etName.setText(nombreActual)
        etPrice.setText(precioActual.replace("€", "").trim())
        etProtein.setText(proteinasActuales.replace("g", "").trim())
        etCalories.setText(caloriasActuales)

        val posicionSuper = supermercados.indexOf(superActual)
        if (posicionSuper >= 0) {
            spinnerSuper.setSelection(posicionSuper)
        }

        // 5. Botón Guardar: devolvemos los datos con las mismas claves EXTRA_...
        btnSave.setOnClickListener {
            val nombreNuevo = etName.text.toString().trim()
            if (nombreNuevo.isEmpty()) {
                etName.error = getString(R.string.error_nom_buit)
                return@setOnClickListener
            }

            val precioTexto = etPrice.text.toString().trim()
            val precioNuevo = if (precioTexto.endsWith("€")) precioTexto else "$precioTexto €"

            val protTexto = etProtein.text.toString().trim()
            val proteinasNuevas = if (protTexto.endsWith("g")) protTexto else "${protTexto}g"

            val caloriasNuevas = etCalories.text.toString().trim()
            val superNuevo = spinnerSuper.selectedItem.toString()

            val intentVuelta = Intent().apply {
                putExtra("EXTRA_ID", id)
                putExtra("EXTRA_NOMBRE", nombreNuevo)
                putExtra("EXTRA_PRECIO", precioNuevo)
                putExtra("EXTRA_PROTEINAS", proteinasNuevas)
                putExtra("EXTRA_CALORIAS", caloriasNuevas)
                putExtra("EXTRA_SUPERMERCADO", superNuevo)
            }
            setResult(RESULT_OK, intentVuelta)
            finish()
        }

        // 6. Botón Cancelar: cierra sin guardar
        btnCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}