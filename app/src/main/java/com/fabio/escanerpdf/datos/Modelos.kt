package com.fabio.escanerpdf.datos

import android.graphics.Bitmap
import java.io.File

data class Punto(val x: Float, val y: Float)

enum class Filtro(val etiqueta: String) {
    COLOR("Color"),
    GRIS("Escala"),
    BLANCO_NEGRO("Fax"),
    MEJORADO("Mejorado"),
}

data class AvanceImportacion(val actual: Int, val total: Int) {
    val quedanMas: Boolean get() = actual < total
}

enum class EstadoCreacionPdf {
    ESPERANDO,
    CREANDO,
    LISTO,
}

data class PaginaEscaneada(
    val archivo: File,
    val ancho: Int,
    val alto: Int,
    val enEscalaDeGrises: Boolean,
    val miniatura: Bitmap,
)

data class DocumentoPdf(
    val archivo: File,
    val nombre: String,
    val fechaModificacion: Long,
    val tamanoBytes: Long,
)

data class PortadaPdf(
    val imagen: Bitmap,
    val paginas: Int,
)
