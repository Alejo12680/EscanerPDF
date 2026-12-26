package com.fabio.escanerpdf.datos

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object PortadasPdf {

    private const val MEMORIA_MAXIMA = 16 * 1024 * 1024
    private const val ANCHO_GUARDADO = 240
    private const val CALIDAD_JPEG = 85
    private const val PRECARGADAS = 12

    private val enMemoria = object : LruCache<String, PortadaPdf>(MEMORIA_MAXIMA) {
        override fun sizeOf(clave: String, portada: PortadaPdf): Int = portada.imagen.byteCount
    }

    fun guardada(documento: DocumentoPdf): PortadaPdf? = enMemoria.get(nombre(documento))

    fun leer(carpeta: File, documento: DocumentoPdf, ancho: Int, alto: Int): PortadaPdf? {
        val nombre = nombre(documento)
        enMemoria.get(nombre)?.let { return it }
        val archivo = File(carpeta, nombre)
        val portada = leerDeDisco(archivo)
            ?: dibujar(documento, ancho, alto)?.also { escribir(archivo, it) }
            ?: return null
        enMemoria.put(nombre, portada)
        return portada
    }

    fun guardar(carpeta: File, documento: DocumentoPdf, miniatura: Bitmap, paginas: Int) {
        val escala = min(1f, ANCHO_GUARDADO.toFloat() / miniatura.width)
        val imagen = miniatura.scale(
            (miniatura.width * escala).roundToInt().coerceAtLeast(1),
            (miniatura.height * escala).roundToInt().coerceAtLeast(1),
        )
        val portada = PortadaPdf(imagen, paginas)
        val nombre = nombre(documento)
        enMemoria.put(nombre, portada)
        escribir(File(carpeta, nombre), portada)
    }

    fun preparar(carpeta: File, todos: List<DocumentoPdf>, visibles: List<DocumentoPdf>) {
        val vigentes = todos.map(::nombre).toSet()
        carpeta.listFiles()?.filter { it.name !in vigentes }?.forEach { it.delete() }
        for (documento in visibles.take(PRECARGADAS)) {
            val nombre = nombre(documento)
            if (enMemoria.get(nombre) != null) continue
            leerDeDisco(File(carpeta, nombre))?.let { enMemoria.put(nombre, it) }
        }
    }

    private fun nombre(documento: DocumentoPdf): String =
        "${documento.archivo.nameWithoutExtension}_${documento.fechaModificacion}_${documento.tamanoBytes}.portada"

    private fun leerDeDisco(archivo: File): PortadaPdf? {
        if (!archivo.exists()) return null
        return try {
            DataInputStream(archivo.inputStream().buffered()).use { entrada ->
                val paginas = entrada.readInt()
                BitmapFactory.decodeStream(entrada)?.let { PortadaPdf(it, paginas) }
            }
        } catch (e: IOException) {
            null
        }
    }

    private fun escribir(archivo: File, portada: PortadaPdf) {
        val temporal = File(archivo.parentFile, "${archivo.name}.tmp")
        try {
            DataOutputStream(temporal.outputStream().buffered()).use { salida ->
                salida.writeInt(portada.paginas)
                portada.imagen.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)
            }
            if (!temporal.renameTo(archivo)) temporal.delete()
        } catch (e: IOException) {
            temporal.delete()
        }
    }

    private fun dibujar(documento: DocumentoPdf, ancho: Int, alto: Int): PortadaPdf? {
        return try {
            ParcelFileDescriptor.open(documento.archivo, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { lector ->
                    if (lector.pageCount == 0) return null
                    lector.openPage(0).use { pagina ->
                        val escala = max(ancho.toFloat() / pagina.width, alto.toFloat() / pagina.height)
                        val imagen = createBitmap(
                            (pagina.width * escala).roundToInt().coerceAtLeast(1),
                            (pagina.height * escala).roundToInt().coerceAtLeast(1),
                        )
                        imagen.eraseColor(Color.WHITE)
                        pagina.render(imagen, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        PortadaPdf(imagen, lector.pageCount)
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
