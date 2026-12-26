package com.fabio.escanerpdf.datos

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

class RepositorioDocumentos(private val contexto: Context) {

    private val organizador by lazy { OrganizadorCarpetas(Carpetas.pdfs(contexto)) }

    fun listar(carpeta: String?): List<DocumentoPdf> = organizador.listar(carpeta)

    fun listarTodos(): List<DocumentoPdf> = organizador.listarTodos()

    fun listarCarpetas(): List<CarpetaPdf> = organizador.listarCarpetas()

    fun carpetaDelArchivo(archivo: File): String? = organizador.carpetaDelArchivo(archivo)

    fun archivoParaNuevoPdf(nombreDeseado: String, carpeta: String?): File =
        organizador.archivoParaNuevoPdf(nombreDeseado, carpeta)

    fun documentoDe(archivo: File): DocumentoPdf = organizador.documentoDe(archivo)

    fun borrar(documento: DocumentoPdf): Boolean = documento.archivo.delete()

    @Throws(IOException::class)
    fun crearCarpeta(nombre: String): String = organizador.crearCarpeta(nombre)

    @Throws(IOException::class)
    fun renombrarCarpeta(actual: String, nombre: String): String = organizador.renombrarCarpeta(actual, nombre)

    fun borrarCarpeta(nombre: String): Boolean = organizador.borrarCarpeta(nombre)

    @Throws(IOException::class)
    fun cambiarColor(carpeta: String, color: ColorCarpeta) = organizador.cambiarColor(carpeta, color)

    @Throws(IOException::class)
    fun mover(documento: DocumentoPdf, carpeta: String?): File = organizador.mover(documento, carpeta)

    fun uriCompartible(documento: DocumentoPdf): Uri =
        FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", documento.archivo)

    fun urisDeCarpeta(carpeta: String): List<Uri> = organizador.listar(carpeta).map(::uriCompartible)

    @Throws(IOException::class)
    fun guardarEnDescargas(documento: DocumentoPdf): String {
        val nombreArchivo = documento.archivo.name
        val subcarpeta = listOfNotNull(CARPETA_PUBLICA, carpetaDelArchivo(documento.archivo)).joinToString("/")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            guardarConMediaStore(documento.archivo, nombreArchivo, subcarpeta)
        } else {
            guardarConArchivoDirecto(documento.archivo, nombreArchivo, subcarpeta)
        }
        return "${Environment.DIRECTORY_DOWNLOADS}/$subcarpeta"
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun guardarConMediaStore(origen: File, nombreArchivo: String, subcarpeta: String) {
        val resolver = contexto.contentResolver
        val valores = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, nombreArchivo)
            put(MediaStore.MediaColumns.MIME_TYPE, MIME_PDF)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$subcarpeta")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
            ?: throw IOException("No se pudo crear el archivo en Descargas")
        try {
            val salida = resolver.openOutputStream(uri)
                ?: throw IOException("No se pudo escribir en Descargas")
            salida.use { destino -> origen.inputStream().use { it.copyTo(destino) } }
            valores.clear()
            valores.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, valores, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    private fun guardarConArchivoDirecto(origen: File, nombreArchivo: String, subcarpeta: String) {
        @Suppress("DEPRECATION")
        val descargas = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val carpeta = File(descargas, subcarpeta)
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw IOException("No se pudo crear la carpeta Descargas/$subcarpeta")
        }
        val destino = OrganizadorCarpetas.archivoSinRepetir(carpeta, File(nombreArchivo).nameWithoutExtension, "pdf")
        origen.copyTo(destino)
        MediaScannerConnection.scanFile(contexto, arrayOf(destino.absolutePath), arrayOf(MIME_PDF), null)
    }

    companion object {
        const val MIME_PDF = "application/pdf"
        private const val CARPETA_PUBLICA = "EscanerPDF"
    }
}
