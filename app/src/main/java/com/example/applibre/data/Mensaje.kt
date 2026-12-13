package com.example.applibre.data

import java.util.Date

data class Mensaje(
    val id: String = "",
    val autorUid: String = "",
    val texto: String = "",
    val fecha: Date? = null
)