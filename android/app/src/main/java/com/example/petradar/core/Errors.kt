package com.example.petradar.core

import retrofit2.HttpException
import java.io.IOException

// serverul a raspuns 401 = token invalid sau expirat
fun Exception.isUnauthorized(): Boolean = this is HttpException && code() == 401

// text prietenos pentru utilizator
fun Exception.toMessage(): String = when {
    this is HttpException -> "Eroare server (${code()})"
    this is IOException -> "Nu m-am putut conecta la server"
    else -> "Ceva nu a mers"
}