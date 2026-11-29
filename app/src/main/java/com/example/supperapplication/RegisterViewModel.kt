package com.example.supperapplication

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class RegisterViewModel : ViewModel() {

    private val _errorUsername = MutableLiveData<String?>()
    val errorUsername: LiveData<String?> get() = _errorUsername

    private val _errorEmail = MutableLiveData<String?>()
    val errorEmail: LiveData<String?> get() = _errorEmail

    private val _errorPassword = MutableLiveData<String?>()
    val errorPassword: LiveData<String?> get() = _errorPassword

    private val _errorConfirmPassword = MutableLiveData<String?>()
    val errorConfirmPassword: LiveData<String?> get() = _errorConfirmPassword

    private val _registroExitoso = MutableLiveData<Boolean>()
    val registroExitoso: LiveData<Boolean> get() = _registroExitoso

    fun validarRegistro(username: String, email: String, pass: String, confirmPass: String) {
        var esValido = true

        if (username.isBlank()) {
            _errorUsername.value = "El nom d'usuari no pot estar buit"
            esValido = false
        } else {
            _errorUsername.value = null
        }

        if (email.isBlank()) {
            _errorEmail.value = "El correu no pot estar buit"
            esValido = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _errorEmail.value = "Format de correu invàlid"
            esValido = false
        } else {
            _errorEmail.value = null
        }

        if (pass.length < 6) {
            _errorPassword.value = "La contrasenya ha de tenir mínim 6 caràcters"
            esValido = false
        } else {
            _errorPassword.value = null
        }

        if (confirmPass.isBlank()) {
            _errorConfirmPassword.value = "Repeteix la contrasenya"
            esValido = false
        } else if (pass != confirmPass) {
            _errorConfirmPassword.value = "Les contrasenyes no coincideixen"
            esValido = false
        } else {
            _errorConfirmPassword.value = null
        }
        _registroExitoso.value = esValido
    }
}