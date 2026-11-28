package com.example.supperapplication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {

    private val _loginResult = MutableLiveData<Boolean>()
    val loginResult: LiveData<Boolean> get() = _loginResult

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Por favor, completa todos los campos"
            _loginResult.value = false
            return
        }

        if (email == "admin@app.com" && password == "123456") {
            _errorMessage.value = null
            _loginResult.value = true
        } else {
            _errorMessage.value = "Correo o contraseña incorrectos"
            _loginResult.value = false
        }
    }
}