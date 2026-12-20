package com.fabio.escanerpdf.procesamiento

import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfFloat
import org.opencv.core.MatOfInt
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

object Mejorado {

    private const val NITIDEZ = 0.6
    private const val DIVISOR_SIGMA = 2500.0
    private const val PERCENTIL_PAPEL = 0.5
    private const val PERCENTIL_RUIDO = 0.25
    private const val VECES_RUIDO = 2.5
    private const val PERCENTIL_NEGRO = 0.005
    private const val NEGRO_MAXIMO = 90.0
    private const val SEPARACION_MINIMA = 40.0
    private const val GAMMA = 1.8
    private const val BLANCO_MINIMO_PAPEL = 200.0
    private const val PERCENTIL_BLANCO_FOTO = 0.995

    fun aplicar(gris: Mat): Mat {
        val fondo = Iluminacion.estimarFondo(gris)
        val normalizada = Mat()
        val foto = Mat()
        val resultado = Mat()
        try {
            Iluminacion.normalizar(gris, fondo, normalizada)
            enfocar(normalizada)
            val curvaPapel = curvaParaPapel(contar(normalizada))
            if (curvaPapel != null) {
                aplicarCurva(normalizada, curvaPapel, resultado)
            } else {
                gris.copyTo(foto)
                enfocar(foto)
                aplicarCurva(foto, curvaParaFoto(contar(foto)), resultado)
            }
            return resultado
        } finally {
            fondo.release()
            normalizada.release()
            foto.release()
        }
    }

    private fun enfocar(imagen: Mat) {
        val borrosa = Mat()
        val sigma = max(1.0, max(imagen.cols(), imagen.rows()) / DIVISOR_SIGMA)
        Imgproc.GaussianBlur(imagen, borrosa, Size(0.0, 0.0), sigma)
        Core.addWeighted(imagen, 1 + NITIDEZ, borrosa, -NITIDEZ, 0.0, imagen)
        borrosa.release()
    }

    private fun contar(imagen: Mat): FloatArray {
        val canales = MatOfInt(0)
        val sinMascara = Mat()
        val histograma = Mat()
        val niveles = MatOfInt(256)
        val rango = MatOfFloat(0f, 256f)
        try {
            Imgproc.calcHist(listOf(imagen), canales, sinMascara, histograma, niveles, rango)
            return FloatArray(256).also { histograma.get(0, 0, it) }
        } finally {
            canales.release()
            sinMascara.release()
            histograma.release()
            niveles.release()
            rango.release()
        }
    }

    private fun aplicarCurva(imagen: Mat, valores: ByteArray, resultado: Mat) {
        val curva = Mat(1, 256, CvType.CV_8U)
        curva.put(0, 0, valores)
        Core.LUT(imagen, curva, resultado)
        curva.release()
    }

    fun curvaParaPapel(conteos: FloatArray): ByteArray? {
        val percentil = percentiles(conteos)
        val papel = percentil(PERCENTIL_PAPEL)
        val ruido = max(1, papel - percentil(PERCENTIL_RUIDO))
        val blanco = min(255.0, papel - VECES_RUIDO * ruido)
        if (blanco < BLANCO_MINIMO_PAPEL) return null
        var negro = min(percentil(PERCENTIL_NEGRO).toDouble(), NEGRO_MAXIMO)
        if (blanco - negro < SEPARACION_MINIMA) negro = max(0.0, blanco - SEPARACION_MINIMA)
        return curva(negro, blanco, GAMMA)
    }

    fun curvaParaFoto(conteos: FloatArray): ByteArray {
        val percentil = percentiles(conteos)
        val blanco = max(percentil(PERCENTIL_BLANCO_FOTO).toDouble(), SEPARACION_MINIMA)
        val negro = min(percentil(PERCENTIL_NEGRO).toDouble(), blanco - SEPARACION_MINIMA)
        return curva(negro, blanco, 1.0)
    }

    private fun percentiles(conteos: FloatArray): (Double) -> Int {
        val acumulado = FloatArray(256)
        var suma = 0f
        for (i in 0 until 256) {
            suma += conteos[i]
            acumulado[i] = suma
        }
        return { fraccion -> acumulado.indexOfFirst { it >= fraccion * suma }.coerceAtLeast(0) }
    }

    private fun curva(negro: Double, blanco: Double, gamma: Double): ByteArray =
        ByteArray(256) { valor ->
            val avance = ((valor - negro) / max(1.0, blanco - negro)).coerceIn(0.0, 1.0)
            (255 * avance.pow(gamma)).roundToInt().toByte()
        }
}
