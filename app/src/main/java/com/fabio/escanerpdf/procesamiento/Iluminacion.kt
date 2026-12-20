package com.fabio.escanerpdf.procesamiento

import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.max

object Iluminacion {

    private const val LADO_FONDO = 256.0
    private const val LADO_CIERRE = 9.0
    private const val SIGMA_FONDO = 3.0
    private const val PISO_FONDO = 0.25

    fun estimarFondo(gris: Mat): Mat {
        val escala = LADO_FONDO / max(gris.cols(), gris.rows())
        val fondo = Mat()
        Imgproc.resize(gris, fondo, Size(), escala, escala, Imgproc.INTER_AREA)
        val nucleo = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(LADO_CIERRE, LADO_CIERRE))
        Imgproc.morphologyEx(fondo, fondo, Imgproc.MORPH_CLOSE, nucleo)
        nucleo.release()
        Imgproc.GaussianBlur(fondo, fondo, Size(0.0, 0.0), SIGMA_FONDO)
        val piso = PISO_FONDO * Core.minMaxLoc(fondo).maxVal
        Core.max(fondo, Scalar(piso), fondo)
        return fondo
    }

    fun normalizar(gris: Mat, fondo: Mat, normalizada: Mat) {
        val fondoCompleto = Mat()
        Imgproc.resize(fondo, fondoCompleto, gris.size(), 0.0, 0.0, Imgproc.INTER_LINEAR)
        Core.divide(gris, fondoCompleto, normalizada, 255.0)
        fondoCompleto.release()
    }
}
