package com.fabio.escanerpdf.procesamiento

import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import com.fabio.escanerpdf.datos.Filtro
import com.fabio.escanerpdf.datos.Punto
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.max

object Filtros {

    private const val LADO_BASE = 600.0
    private const val LADO_MINIATURA = 240.0

    fun miniaturas(imagen: Bitmap, esquinas: List<Punto>): Map<Filtro, Bitmap> {
        OpenCv.asegurarCargado()
        val rgba = Mat()
        val pagina = Mat()
        val color = Mat()
        val gris = Mat()
        try {
            Utils.bitmapToMat(imagen, rgba)
            ProcesadorPagina.enderezar(rgba, esquinas, pagina, Imgproc.INTER_LINEAR)
            reducir(pagina, color, LADO_BASE)
            Imgproc.cvtColor(color, gris, Imgproc.COLOR_RGBA2GRAY)
            return Filtro.entries.associateWith { filtro ->
                when (filtro) {
                    Filtro.COLOR -> aMiniatura(color)
                    Filtro.GRIS -> aMiniatura(gris)
                    Filtro.BLANCO_NEGRO -> aMiniaturaYLiberar(BlancoYNegro.aplicar(gris))
                    Filtro.MEJORADO -> aMiniaturaYLiberar(Mejorado.aplicar(gris))
                }
            }
        } finally {
            rgba.release()
            pagina.release()
            color.release()
            gris.release()
        }
    }

    private fun aMiniaturaYLiberar(filtrada: Mat): Bitmap =
        try {
            aMiniatura(filtrada)
        } finally {
            filtrada.release()
        }

    private fun aMiniatura(imagen: Mat): Bitmap {
        val reducida = Mat()
        val rgba = Mat()
        try {
            reducir(imagen, reducida, LADO_MINIATURA)
            if (reducida.channels() == 1) {
                Imgproc.cvtColor(reducida, rgba, Imgproc.COLOR_GRAY2RGBA)
            } else {
                reducida.copyTo(rgba)
            }
            val miniatura = createBitmap(rgba.cols(), rgba.rows())
            Utils.matToBitmap(rgba, miniatura)
            return miniatura
        } finally {
            reducida.release()
            rgba.release()
        }
    }

    private fun reducir(imagen: Mat, salida: Mat, lado: Double) {
        val escala = lado / max(imagen.cols(), imagen.rows())
        if (escala < 1.0) {
            Imgproc.resize(imagen, salida, Size(), escala, escala, Imgproc.INTER_AREA)
        } else {
            imagen.copyTo(salida)
        }
    }
}
