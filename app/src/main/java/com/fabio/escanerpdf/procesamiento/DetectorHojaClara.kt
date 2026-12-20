package com.fabio.escanerpdf.procesamiento

import android.graphics.Bitmap
import com.fabio.escanerpdf.datos.Punto
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.Point
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

object DetectorHojaClara {

    const val LADO_EN_VIVO = 320
    private const val LADO_RECORTE = 640
    private const val LADO_BASE = 320.0
    private const val LADO_DESENFOQUE = 5.0
    private const val LADO_LIMPIEZA = 9.0
    private const val CANDIDATOS = 3
    private const val AREA_MINIMA = 0.08
    private const val AREA_MAXIMA = 0.97
    private const val LLENADO_MINIMO = 0.85
    private const val COSENO_MAXIMO = 0.7
    private const val MARGEN_BORDE = 0.02
    private const val BORDES_MAXIMOS = 2
    private const val DISTANCIA_PARECIDAS = 0.03f

    fun buscar(imagen: Bitmap, lado: Int): List<Punto>? {
        OpenCv.asegurarCargado()
        val rgba = Mat()
        val pequena = Mat()
        val gris = Mat()
        val mascara = Mat()
        val conMarco = Mat()
        val jerarquia = Mat()
        val contornos = mutableListOf<MatOfPoint>()
        try {
            Utils.bitmapToMat(imagen, rgba)
            val escala = lado.toDouble() / max(rgba.cols(), rgba.rows())
            if (escala < 1.0) {
                Imgproc.resize(rgba, pequena, Size(), escala, escala, Imgproc.INTER_AREA)
            } else {
                rgba.copyTo(pequena)
            }
            Imgproc.cvtColor(pequena, gris, Imgproc.COLOR_RGBA2GRAY)

            val proporcion = max(gris.cols(), gris.rows()) / LADO_BASE
            val desenfoque = impar(LADO_DESENFOQUE * proporcion)
            Imgproc.GaussianBlur(gris, gris, Size(desenfoque, desenfoque), 0.0)
            Imgproc.threshold(gris, mascara, 0.0, 255.0, Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU)
            val limpieza = impar(LADO_LIMPIEZA * proporcion)
            val nucleo = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(limpieza, limpieza))
            Imgproc.morphologyEx(mascara, mascara, Imgproc.MORPH_CLOSE, nucleo)
            Imgproc.morphologyEx(mascara, mascara, Imgproc.MORPH_OPEN, nucleo)
            nucleo.release()
            Core.copyMakeBorder(mascara, conMarco, 1, 1, 1, 1, Core.BORDER_CONSTANT, Scalar(0.0))
            Imgproc.findContours(
                conMarco, contornos, jerarquia, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE, Point(-1.0, -1.0),
            )

            val ancho = mascara.cols().toDouble()
            val alto = mascara.rows().toDouble()
            val total = ancho * alto
            val cuadrilatero = contornos
                .map { it.toArray() }
                .map { puntos -> puntos to DetectorBordes.areaPoligono(puntos.toList()) }
                .sortedByDescending { (_, area) -> area }
                .take(CANDIDATOS)
                .filter { (_, area) -> area in AREA_MINIMA * total..AREA_MAXIMA * total }
                .firstNotNullOfOrNull { (puntos, area) -> comoHoja(puntos, area, ancho, alto) }
                ?: return null
            return DetectorBordes.ordenarEsquinas(
                cuadrilatero.map { Punto((it.x / ancho).toFloat(), (it.y / alto).toFloat()) }
            )
        } finally {
            rgba.release()
            pequena.release()
            gris.release()
            mascara.release()
            conMarco.release()
            jerarquia.release()
            contornos.forEach { it.release() }
        }
    }

    fun detectarParaRecorte(imagen: Bitmap): List<Punto> =
        elegirParaRecorte(clara = buscar(imagen, LADO_RECORTE), clasica = DetectorBordes.buscar(imagen))

    fun elegirParaRecorte(clara: List<Punto>?, clasica: List<Punto>?): List<Punto> = when {
        clara == null -> clasica ?: DetectorBordes.esquinasPorDefecto()
        clasica != null && distancia(clara, clasica) <= DISTANCIA_PARECIDAS -> clasica
        else -> clara
    }

    private fun comoHoja(puntos: Array<Point>, area: Double, ancho: Double, alto: Double): List<Point>? {
        val esquinas = DetectorBordes.aproximarConCasco(puntos) ?: return null
        if (area < LLENADO_MINIMO * DetectorBordes.areaPoligono(esquinas)) return null
        if (DetectorBordes.cosenoMaximo(esquinas) > COSENO_MAXIMO) return null
        if (bordesTocados(esquinas, ancho, alto) > BORDES_MAXIMOS) return null
        return esquinas
    }

    private fun bordesTocados(esquinas: List<Point>, ancho: Double, alto: Double): Int {
        val margenX = MARGEN_BORDE * ancho
        val margenY = MARGEN_BORDE * alto
        return listOf(
            esquinas.minOf { it.x } < margenX,
            esquinas.minOf { it.y } < margenY,
            esquinas.maxOf { it.x } > ancho - margenX,
            esquinas.maxOf { it.y } > alto - margenY,
        ).count { it }
    }

    private fun distancia(a: List<Punto>, b: List<Punto>): Float =
        a.zip(b).maxOf { (p, q) -> hypot(p.x - q.x, p.y - q.y) }

    private fun impar(valor: Double): Double = (valor.roundToInt() or 1).toDouble()
}
