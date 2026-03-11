package com.example.proyectologin.utils

import android.content.Context
import android.widget.EditText
import android.util.Patterns
import android.text.Editable
import android.text.TextWatcher

class InputValidation(private val context: Context) {

    // Verifica que el campo no esté vacío
    fun isInputEditTextFilled(editText: EditText, errorMessage: String): Boolean {
        val value = editText.text.toString().trim()
        return if (value.isEmpty()) {
            editText.error = errorMessage
            editText.requestFocus()
            false
        } else true
    }

    // Verifica que sea un email válido
    fun isInputEditTextEmail(editText: EditText, errorMessage: String): Boolean {
        val value = editText.text.toString().trim()
        return if (!Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
            editText.error = errorMessage
            editText.requestFocus()
            false
        } else true
    }

    // Verifica que dos campos sean iguales (contraseñas)
    fun isInputEditTextMatches(et1: EditText, et2: EditText, errorMessage: String): Boolean {
        return if (et1.text.toString().trim() != et2.text.toString().trim()) {
            et2.error = errorMessage
            et2.requestFocus()
            false
        } else true
    }

    // Verifica longitud mínima
    fun isInputEditTextMinLength(editText: EditText, minLength: Int, errorMessage: String): Boolean {
        return if (editText.text.toString().trim().length < minLength) {
            editText.error = errorMessage
            editText.requestFocus()
            false
        } else true
    }

    // Validación en tiempo real con TextWatcher
    fun addRealTimeValidation(editText: EditText, validate: (String) -> String?) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s.toString().trim()
                editText.error = validate(value)  // null = sin error
            }
        })
    }
}