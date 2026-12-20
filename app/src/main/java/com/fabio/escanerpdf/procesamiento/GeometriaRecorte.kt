package com.fabio.escanerpdf.procesamiento

import com.fabio.escanerpdf.datos.Punto
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

object GeometriaRecorte {

    private const val CASI_CERO = 1e-6f

    val SIN_RECORTE = listOf(Punto(0f, 0f), Punto(1f, 0f), Punto(1f, 1f), Punto(0f, 1f))

    fun puntoMedio(esquinas: List<Punto>, lado: Int): Punto {
        val a = esquinas[lado]
        val b = esquinas[(lado + 1) % 4]
        return Punto((a.x + b.x) / 2, (a.y + b.y) / 2)
    }

    fun moverLado(
        esquinas: List<Punto>,
        lado: Int,
        dx: Float,
        dy: Float,
        ancho: Float,
        alto: Float,
    ): List<Punto> {
        val siguiente = (lado + 1) % 4
        val a = esquinas[lado]
        val b = esquinas[siguiente]
        val ladoX = (b.x - a.x) * ancho
        val ladoY = (b.y - a.y) * alto
        val largo = hypot(ladoX, ladoY)
        if (largo < CASI_CERO) return esquinas
        val normalX = -ladoY / largo
        val normalY = ladoX / largo

        var desde = Float.NEGATIVE_INFINITY
        var hasta = Float.POSITIVE_INFINITY
        for (p in listOf(a, b)) {
            for ((posicion, direccion, limite) in listOf(
                Triple(p.x * ancho, normalX, ancho),
                Triple(p.y * alto, normalY, alto),
            )) {
                if (direccion > CASI_CERO) {
                    desde = max(desde, -posicion / direccion)
                    hasta = min(hasta, (limite - posicion) / direccion)
                } else if (direccion < -CASI_CERO) {
                    desde = max(desde, (limite - posicion) / direccion)
                    hasta = min(hasta, -posicion / direccion)
                }
            }
        }
        if (desde > hasta) return esquinas

        val avance = (dx * normalX + dy * normalY).coerceIn(desde, hasta)
        val desplazX = avance * normalX / ancho
        val desplazY = avance * normalY / alto
        return esquinas.mapIndexed { indice, p ->
            if (indice == lado || indice == siguiente) {
                Punto((p.x + desplazX).coerceIn(0f, 1f), (p.y + desplazY).coerceIn(0f, 1f))
            } else {
                p
            }
        }
    }

    fun girar(esquinas: List<Punto>, horario: Boolean): List<Punto> =
        if (horario) {
            listOf(3, 0, 1, 2).map { esquinas[it] }.map { Punto(1f - it.y, it.x) }
        } else {
            listOf(1, 2, 3, 0).map { esquinas[it] }.map { Punto(it.y, 1f - it.x) }
        }
}
