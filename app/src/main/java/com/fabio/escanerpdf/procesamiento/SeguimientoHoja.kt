package com.fabio.escanerpdf.procesamiento

import com.fabio.escanerpdf.datos.Punto
import kotlin.math.hypot

class SeguimientoHoja {

    private var mostradas: List<Punto>? = null
    private var ultimaDetectada: List<Punto>? = null
    private var fallosSeguidos = 0

    fun actualizar(detectadas: List<Punto>?): List<Punto>? {
        val anterior = ultimaDetectada
        ultimaDetectada = detectadas
        if (detectadas == null) {
            fallosSeguidos++
            if (fallosSeguidos >= FALLOS_PARA_OCULTAR) mostradas = null
            return mostradas
        }
        fallosSeguidos = 0
        val actuales = mostradas
        mostradas = when {
            actuales == null -> detectadas
            distancia(actuales, detectadas) <= SALTO_MAXIMO -> mezclar(actuales, detectadas)
            anterior != null && distancia(anterior, detectadas) <= SALTO_MAXIMO -> detectadas
            else -> actuales
        }
        return mostradas
    }

    private fun mezclar(actuales: List<Punto>, detectadas: List<Punto>): List<Punto> =
        actuales.zip(detectadas) { a, d -> Punto(a.x + PESO_NUEVA * (d.x - a.x), a.y + PESO_NUEVA * (d.y - a.y)) }

    private fun distancia(a: List<Punto>, b: List<Punto>): Float =
        a.zip(b).maxOf { (p, q) -> hypot(p.x - q.x, p.y - q.y) }

    private companion object {
        const val FALLOS_PARA_OCULTAR = 3
        const val SALTO_MAXIMO = 0.1f
        const val PESO_NUEVA = 0.5f
    }
}
