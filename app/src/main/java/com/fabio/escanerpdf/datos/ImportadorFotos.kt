package com.fabio.escanerpdf.datos

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException
import java.io.InputStream

object ImportadorFotos {

    const val MAXIMO_FOTOS = 20
    private const val PIXELES_MAXIMOS = 16_000_000L
    private const val CALIDAD_JPEG = 95
    private const val MIME_JPEG = "image/jpeg"

    @Throws(IOException::class)
    fun importar(contexto: Context, uri: Uri, destino: File) {
        val resolver = contexto.contentResolver
        if (resolver.getType(uri) == MIME_JPEG && cabeSinReducir(resolver, uri)) {
            abrir(resolver, uri).use { entrada -> destino.outputStream().use { entrada.copyTo(it) } }
            return
        }
        val bitmap = sinTransparencia(decodificar(resolver, uri))
        try {
            destino.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, it) }
        } finally {
            bitmap.recycle()
        }
    }

    fun muestreoPara(ancho: Int, alto: Int, pixelesMaximos: Long): Int {
        var muestreo = 1
        while ((ancho.toLong() / muestreo) * (alto.toLong() / muestreo) > pixelesMaximos) muestreo *= 2
        return muestreo
    }

    private fun cabeSinReducir(resolver: ContentResolver, uri: Uri): Boolean {
        val tamano = medir(resolver, uri)
        return tamano.outWidth > 0 && muestreoPara(tamano.outWidth, tamano.outHeight, PIXELES_MAXIMOS) == 1
    }

    private fun decodificar(resolver: ContentResolver, uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decodificador, info, _ ->
                decodificador.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decodificador.setTargetSampleSize(muestreoPara(info.size.width, info.size.height, PIXELES_MAXIMOS))
            }
        }
        val tamano = medir(resolver, uri)
        if (tamano.outWidth <= 0) throw IOException("formato de imagen no compatible")
        val opciones = BitmapFactory.Options().apply {
            inSampleSize = muestreoPara(tamano.outWidth, tamano.outHeight, PIXELES_MAXIMOS)
        }
        val leido = abrir(resolver, uri).use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: throw IOException("formato de imagen no compatible")
        val rotacion = abrir(resolver, uri).use { ExifInterface(it).rotationDegrees }
        if (rotacion == 0) return leido
        val matriz = Matrix().apply { postRotate(rotacion.toFloat()) }
        return Bitmap.createBitmap(leido, 0, 0, leido.width, leido.height, matriz, true)
            .also { if (it !== leido) leido.recycle() }
    }

    private fun sinTransparencia(imagen: Bitmap): Bitmap {
        if (!imagen.hasAlpha()) return imagen
        val opaca = createBitmap(imagen.width, imagen.height)
        Canvas(opaca).apply {
            drawColor(Color.WHITE)
            drawBitmap(imagen, 0f, 0f, null)
        }
        imagen.recycle()
        return opaca
    }

    private fun medir(resolver: ContentResolver, uri: Uri): BitmapFactory.Options {
        val tamano = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        abrir(resolver, uri).use { BitmapFactory.decodeStream(it, null, tamano) }
        return tamano
    }

    private fun abrir(resolver: ContentResolver, uri: Uri): InputStream =
        resolver.openInputStream(uri) ?: throw IOException("no se pudo abrir la imagen")
}
