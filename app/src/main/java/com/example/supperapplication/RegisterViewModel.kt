package com.example.supperapplication

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * ViewModel encarregat de gestionar i validar les dades del formulari de registre.
 * Utilitza [AndroidViewModel] per accedir als recursos de text de `strings.xml`.
 */
class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val _errorUsername = MutableLiveData<String?>()
    /** Missatge d'error per al camp nom d'usuari, o `null` si és vàlid. */
    val errorUsername: LiveData<String?> get() = _errorUsername

    private val _errorEmail = MutableLiveData<String?>()
    /** Missatge d'error per al camp correu electrònic, o `null` si és vàlid. */
    val errorEmail: LiveData<String?> get() = _errorEmail

    private val _errorPassword = MutableLiveData<String?>()
    /** Missatge d'error per a la contrasenya, o `null` si és vàlida. */
    val errorPassword: LiveData<String?> get() = _errorPassword

    private val _errorConfirmPassword = MutableLiveData<String?>()
    /** Missatge d'error per a la confirmació de contrasenya, o `null` si coincideix. */
    val errorConfirmPassword: LiveData<String?> get() = _errorConfirmPassword

    private val _registroExitoso = MutableLiveData<Boolean>()
    /** Indica si totes les validacions del registre s'han superat correctament. */
    val registroExitoso: LiveData<Boolean> get() = _registroExitoso

    /**
     * Valida els camps introduïts al registre i actualitza els [LiveData] d'error.
     */
    fun validarRegistro(username: String, email: String, pass: String, confirmPass: String) {
        val context = getApplication<Application>()
        var esValido = true

        if (username.isBlank()) {
            _errorUsername.value = context.getString(R.string.err_username_buit)
            esValido = false
        } else {
            _errorUsername.value = null
        }

        if (email.isBlank()) {
            _errorEmail.value = context.getString(R.string.err_email_buit)
            esValido = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _errorEmail.value = context.getString(R.string.err_email_invalid)
            esValido = false
        } else {
            _errorEmail.value = null
        }

        if (pass.length < 6) {
            _errorPassword.value = context.getString(R.string.err_pass_curta)
            esValido = false
        } else {
            _errorPassword.value = null
        }

        if (confirmPass.isBlank()) {
            _errorConfirmPassword.value = context.getString(R.string.err_pass_repetir)
            esValido = false
        } else if (pass != confirmPass) {
            _errorConfirmPassword.value = context.getString(R.string.err_pass_no_coincideix)
            esValido = false
        } else {
            _errorConfirmPassword.value = null
        }

        _registroExitoso.value = esValido
    }
}