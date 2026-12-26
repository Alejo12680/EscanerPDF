package com.fabio.escanerpdf.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fabio.escanerpdf.datos.CarpetaPdf
import com.fabio.escanerpdf.datos.Carpetas
import com.fabio.escanerpdf.datos.ColorCarpeta
import com.fabio.escanerpdf.datos.DocumentoPdf
import com.fabio.escanerpdf.datos.PortadaPdf
import com.fabio.escanerpdf.datos.PortadasPdf
import com.fabio.escanerpdf.datos.RepositorioDocumentos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class InicioViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val repositorio = RepositorioDocumentos(aplicacion)
    private var iniciado = false

    var carpetaAbierta by mutableStateOf<String?>(null)
        private set

    var carpetas by mutableStateOf<List<CarpetaPdf>>(emptyList())
        private set

    var documentos by mutableStateOf<List<DocumentoPdf>?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    fun entrar(pdfResaltado: File?) {
        if (!iniciado) {
            iniciado = true
            carpetaAbierta = pdfResaltado?.let(repositorio::carpetaDelArchivo)
        }
        refrescar()
    }

    fun refrescar() {
        val carpeta = carpetaAbierta
        viewModelScope.launch {
            val (listaCarpetas, listaDocumentos) = withContext(Dispatchers.IO) {
                val visibles = repositorio.listar(carpeta)
                PortadasPdf.preparar(carpetaPortadas(), repositorio.listarTodos(), visibles)
                repositorio.listarCarpetas() to visibles
            }
            if (carpeta != carpetaAbierta) return@launch
            carpetas = listaCarpetas
            documentos = listaDocumentos
        }
    }

    fun abrirCarpeta(nombre: String) {
        carpetaAbierta = nombre
        documentos = null
        refrescar()
    }

    fun cerrarCarpeta() {
        carpetaAbierta = null
        documentos = null
        refrescar()
    }

    fun borrar(documento: DocumentoPdf) {
        viewModelScope.launch {
            val borrado = withContext(Dispatchers.IO) { repositorio.borrar(documento) }
            mensaje = if (borrado) "Se borró \"${documento.nombre}\"" else "No se pudo borrar el documento"
            refrescar()
        }
    }

    fun crearCarpeta(nombre: String, documentoParaMover: DocumentoPdf?) {
        ejecutar {
            val creada = repositorio.crearCarpeta(nombre)
            if (documentoParaMover == null) {
                "Se creó la carpeta \"$creada\""
            } else {
                repositorio.mover(documentoParaMover, creada)
                "Se movió \"${documentoParaMover.nombre}\" a \"$creada\""
            }
        }
    }

    fun renombrarCarpeta(carpeta: CarpetaPdf, nombre: String) {
        ejecutar {
            val nuevo = repositorio.renombrarCarpeta(carpeta.nombre, nombre)
            "La carpeta ahora se llama \"$nuevo\""
        }
    }

    fun borrarCarpeta(carpeta: CarpetaPdf) {
        ejecutar {
            if (!repositorio.borrarCarpeta(carpeta.nombre)) throw IOException("No se pudo borrar la carpeta")
            "Se borró la carpeta \"${carpeta.nombre}\""
        }
    }

    fun cambiarColor(carpeta: CarpetaPdf, color: ColorCarpeta) {
        ejecutar {
            repositorio.cambiarColor(carpeta.nombre, color)
            null
        }
    }

    fun mover(documento: DocumentoPdf, carpeta: String?) {
        ejecutar {
            repositorio.mover(documento, carpeta)
            "Se movió \"${documento.nombre}\" a ${if (carpeta == null) "Inicio" else "\"$carpeta\""}"
        }
    }

    fun guardarEnDescargas(documento: DocumentoPdf) {
        viewModelScope.launch {
            mensaje = try {
                val carpeta = withContext(Dispatchers.IO) { repositorio.guardarEnDescargas(documento) }
                "Guardado en $carpeta"
            } catch (e: IOException) {
                "No se pudo guardar: ${e.message}"
            } catch (e: SecurityException) {
                "No se pudo guardar: falta el permiso de almacenamiento"
            }
        }
    }

    fun portadaGuardada(documento: DocumentoPdf): PortadaPdf? = PortadasPdf.guardada(documento)

    suspend fun portada(documento: DocumentoPdf, ancho: Int, alto: Int): PortadaPdf? =
        withContext(Dispatchers.IO) { PortadasPdf.leer(carpetaPortadas(), documento, ancho, alto) }

    fun uriCompartible(documento: DocumentoPdf): Uri = repositorio.uriCompartible(documento)

    suspend fun urisDeCarpeta(carpeta: CarpetaPdf): List<Uri> =
        withContext(Dispatchers.IO) { repositorio.urisDeCarpeta(carpeta.nombre) }

    fun mostrarMensaje(texto: String) {
        mensaje = texto
    }

    fun mensajeMostrado() {
        mensaje = null
    }

    private fun ejecutar(trabajo: () -> String?) {
        viewModelScope.launch {
            mensaje = try {
                withContext(Dispatchers.IO) { trabajo() }
            } catch (e: IOException) {
                e.message ?: "No se pudo completar la acción"
            }
            refrescar()
        }
    }

    private fun carpetaPortadas() = Carpetas.portadas(getApplication())
}
