package com.fabio.escanerpdf.datos

import java.io.File
import java.io.IOException
import java.text.Collator

class OrganizadorCarpetas(private val raiz: File) {

    fun listar(carpeta: String?): List<DocumentoPdf> = pdfsEn(carpetaDe(carpeta))

    fun listarTodos(): List<DocumentoPdf> = pdfsEn(raiz) + subcarpetas().flatMap(::pdfsEn)

    fun listarCarpetas(): List<CarpetaPdf> {
        val orden = Collator.getInstance()
        return subcarpetas()
            .map { carpeta -> CarpetaPdf(carpeta.name, archivosPdf(carpeta).size, carpeta.lastModified(), colorDe(carpeta)) }
            .sortedWith(compareBy(orden) { it.nombre })
    }

    fun documentoDe(archivo: File): DocumentoPdf =
        DocumentoPdf(archivo, archivo.nameWithoutExtension, archivo.lastModified(), archivo.length())

    fun carpetaDelArchivo(archivo: File): String? =
        archivo.parentFile?.takeIf { it.absolutePath != raiz.absolutePath }?.name

    fun archivoParaNuevoPdf(nombreDeseado: String, carpeta: String?): File {
        val destino = carpetaDe(carpeta).takeIf { it.isDirectory } ?: raiz
        return archivoSinRepetir(destino, limpiarNombre(nombreDeseado), "pdf")
    }

    @Throws(IOException::class)
    fun crearCarpeta(nombreDeseado: String): String {
        val nombre = limpiarNombre(nombreDeseado, CARPETA_POR_DEFECTO)
        if (existeCarpeta(nombre)) throw IOException("Ya existe una carpeta llamada \"$nombre\"")
        if (!File(raiz, nombre).mkdir()) throw IOException("No se pudo crear la carpeta")
        return nombre
    }

    @Throws(IOException::class)
    fun renombrarCarpeta(actual: String, nombreDeseado: String): String {
        val nombre = limpiarNombre(nombreDeseado, CARPETA_POR_DEFECTO)
        if (nombre == actual) return nombre
        if (existeCarpeta(nombre, excepto = actual)) throw IOException("Ya existe una carpeta llamada \"$nombre\"")
        if (!renombrar(File(raiz, actual), File(raiz, nombre))) throw IOException("No se pudo renombrar la carpeta")
        return nombre
    }

    private fun renombrar(origen: File, destino: File): Boolean {
        if (!origen.name.equals(destino.name, ignoreCase = true)) return origen.renameTo(destino)
        val intermedia = File(raiz, ".${origen.name}.renombrando")
        if (!origen.renameTo(intermedia)) return false
        if (intermedia.renameTo(destino)) return true
        intermedia.renameTo(origen)
        return false
    }

    fun borrarCarpeta(nombre: String): Boolean = File(raiz, nombre).deleteRecursively()

    @Throws(IOException::class)
    fun cambiarColor(nombre: String, color: ColorCarpeta) {
        val carpeta = File(raiz, nombre)
        val fecha = carpeta.lastModified()
        File(carpeta, ARCHIVO_COLOR).writeText(color.name)
        carpeta.setLastModified(fecha)
    }

    private fun colorDe(carpeta: File): ColorCarpeta {
        val guardado = File(carpeta, ARCHIVO_COLOR).takeIf { it.isFile }?.readText()?.trim()
        return ColorCarpeta.entries.find { it.name == guardado } ?: ColorCarpeta.AZUL
    }

    @Throws(IOException::class)
    fun mover(documento: DocumentoPdf, carpeta: String?): File {
        val destino = archivoSinRepetir(carpetaDe(carpeta), documento.archivo.nameWithoutExtension, "pdf")
        if (!documento.archivo.renameTo(destino)) throw IOException("No se pudo mover el PDF")
        return destino
    }

    private fun carpetaDe(nombre: String?): File = if (nombre == null) raiz else File(raiz, nombre)

    private fun existeCarpeta(nombre: String, excepto: String? = null): Boolean =
        subcarpetas().any { it.name.equals(nombre, ignoreCase = true) && it.name != excepto }

    private fun subcarpetas(): List<File> =
        raiz.listFiles { archivo -> archivo.isDirectory && !archivo.name.startsWith(".") }.orEmpty().toList()

    private fun archivosPdf(carpeta: File): List<File> =
        carpeta.listFiles { archivo -> archivo.isFile && archivo.extension.equals("pdf", ignoreCase = true) }
            .orEmpty()
            .toList()

    private fun pdfsEn(carpeta: File): List<DocumentoPdf> =
        archivosPdf(carpeta).sortedByDescending { it.lastModified() }.map(::documentoDe)

    companion object {
        const val LARGO_MAXIMO_NOMBRE = 80
        private const val CARPETA_POR_DEFECTO = "Carpeta"
        private const val ARCHIVO_COLOR = ".color"

        fun limpiarNombre(nombre: String, porDefecto: String = "Documento"): String =
            nombre.replace(Regex("""[\p{Cc}\p{Cf}]"""), "")
                .replace(Regex("""[\\/:*?"<>|]"""), "_")
                .trim()
                .trimStart('.', ' ')
                .take(LARGO_MAXIMO_NOMBRE)
                .ifBlank { porDefecto }

        fun archivoSinRepetir(carpeta: File, base: String, extension: String): File {
            var archivo = File(carpeta, "$base.$extension")
            var numero = 2
            while (archivo.exists()) {
                archivo = File(carpeta, "$base ($numero).$extension")
                numero++
            }
            return archivo
        }
    }
}
