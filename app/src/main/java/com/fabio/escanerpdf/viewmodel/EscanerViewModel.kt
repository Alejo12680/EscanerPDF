package com.fabio.escanerpdf.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fabio.escanerpdf.datos.AvanceImportacion
import com.fabio.escanerpdf.datos.Carpetas
import com.fabio.escanerpdf.datos.EstadoCreacionPdf
import com.fabio.escanerpdf.datos.Filtro
import com.fabio.escanerpdf.datos.ImportadorFotos
import com.fabio.escanerpdf.datos.PaginaEscaneada
import com.fabio.escanerpdf.datos.Punto
import com.fabio.escanerpdf.datos.RepositorioDocumentos
import com.fabio.escanerpdf.procesamiento.CargadorImagen
import com.fabio.escanerpdf.procesamiento.DetectorBordes
import com.fabio.escanerpdf.procesamiento.Filtros
import com.fabio.escanerpdf.procesamiento.GeneradorPdf
import com.fabio.escanerpdf.procesamiento.GeometriaRecorte
import com.fabio.escanerpdf.procesamiento.ProcesadorPagina
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EscanerViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val contexto: Context get() = getApplication()
    private val repositorio = RepositorioDocumentos(aplicacion)

    val paginas = mutableStateListOf<PaginaEscaneada>()

    var nombreDocumento by mutableStateOf(nombrePorDefecto())

    private var fotoActual: File? = null
    private var vistaPreviaOriginal: Bitmap? = null
    private val fotosImportadas = ArrayDeque<File>()
    private var giro = 0
    private var esquinasRecortadas: List<Punto>? = null

    var vistaPrevia by mutableStateOf<Bitmap?>(null)
        private set
    var esquinas by mutableStateOf(DetectorBordes.esquinasPorDefecto())
        private set
    val sinRecortar: Boolean get() = esquinas == GeometriaRecorte.SIN_RECORTE
    var importacion by mutableStateOf<AvanceImportacion?>(null)
        private set

    var filtro by mutableStateOf(Filtro.MEJORADO)
        private set

    var ocupado by mutableStateOf(false)
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set

    var pdfRecienCreado by mutableStateOf<File?>(null)
        private set
    var estadoPdf by mutableStateOf(EstadoCreacionPdf.ESPERANDO)
        private set

    init {
        viewModelScope.launch(Dispatchers.IO) {
            Carpetas.vaciar(Carpetas.sesion(contexto))
            Carpetas.vaciar(Carpetas.capturas(contexto))
        }
    }

    fun nuevoDocumento() {
        descartarDocumento()
        nombreDocumento = nombrePorDefecto()
        pdfRecienCreado = null
        estadoPdf = EstadoCreacionPdf.ESPERANDO
    }

    fun descartarDocumento() {
        paginas.clear()
        cancelarImportacion()
        fotoActual = null
        vistaPreviaOriginal = null
        vistaPrevia = null
        Carpetas.vaciar(Carpetas.sesion(contexto))
        Carpetas.vaciar(Carpetas.capturas(contexto))
    }

    fun cargarFoto(foto: File) {
        cancelarImportacion()
        ejecutar("No se pudo abrir la foto") { mostrarFoto(foto) }
    }

    fun importarFotos(uris: List<Uri>, alListo: () -> Unit) {
        if (uris.isEmpty()) return
        cancelarImportacion()
        ejecutar("No se pudieron importar las fotos") {
            val marca = System.currentTimeMillis()
            val archivos = withContext(Dispatchers.IO) {
                uris.mapIndexedNotNull { indice, uri ->
                    val destino = File(Carpetas.capturas(contexto), "importada_${marca}_$indice.jpg")
                    try {
                        ImportadorFotos.importar(contexto, uri, destino)
                        destino
                    } catch (e: IOException) {
                        destino.delete()
                        null
                    }
                }
            }
            val fallidas = uris.size - archivos.size
            if (archivos.isEmpty()) {
                mensajeError = if (uris.size == 1) "No se pudo abrir la foto elegida" else "No se pudo abrir ninguna de las fotos elegidas"
                return@ejecutar
            }
            if (fallidas > 0) {
                mensajeError = if (fallidas == 1) "1 foto no se pudo abrir y se omitió" else "$fallidas fotos no se pudieron abrir y se omitieron"
            }
            fotosImportadas.addAll(archivos.drop(1))
            importacion = AvanceImportacion(actual = 1, total = archivos.size)
            alListo()
            mostrarFoto(archivos.first())
        }
    }

    fun omitirFoto(alTerminar: () -> Unit) {
        descartarFotoActual()
        val siguiente = fotosImportadas.removeFirstOrNull()
        if (siguiente == null) {
            importacion = null
            alTerminar()
            return
        }
        importacion = importacion?.let { it.copy(actual = it.actual + 1) }
        ejecutar("No se pudo abrir la foto") { mostrarFoto(siguiente) }
    }

    private suspend fun mostrarFoto(foto: File) {
        fotoActual = foto
        vistaPreviaOriginal = null
        vistaPrevia = null
        val (original, detectadas) = withContext(Dispatchers.Default) {
            val imagen = CargadorImagen.cargarReducida(foto, LADO_VISTA_PREVIA)
            imagen to DetectorBordes.detectar(imagen)
        }
        if (fotoActual != foto) return
        vistaPreviaOriginal = original
        esquinas = detectadas
        giro = 0
        esquinasRecortadas = null
        mostrarConFiltro(original, filtro)
    }

    private fun cancelarImportacion() {
        fotosImportadas.forEach { it.delete() }
        fotosImportadas.clear()
        importacion = null
    }

    fun cambiarEsquinas(nuevas: List<Punto>) {
        esquinas = nuevas
    }

    fun alternarSinRecortar() {
        if (sinRecortar) {
            esquinas = esquinasRecortadas ?: DetectorBordes.esquinasPorDefecto()
            esquinasRecortadas = null
        } else {
            esquinasRecortadas = esquinas
            esquinas = GeometriaRecorte.SIN_RECORTE
        }
    }

    fun girar(horario: Boolean) {
        val original = vistaPreviaOriginal ?: return
        val conFiltro = vistaPrevia
        val grados = if (horario) 90 else 270
        ejecutar("No se pudo girar la foto") {
            val (girada, giradaConFiltro) = withContext(Dispatchers.Default) {
                val nueva = CargadorImagen.girar(original, grados)
                nueva to when {
                    conFiltro == null -> null
                    conFiltro === original -> nueva
                    else -> CargadorImagen.girar(conFiltro, grados)
                }
            }
            if (vistaPreviaOriginal !== original) return@ejecutar
            giro = (giro + grados) % 360
            vistaPreviaOriginal = girada
            esquinas = GeometriaRecorte.girar(esquinas, horario)
            esquinasRecortadas = esquinasRecortadas?.let { GeometriaRecorte.girar(it, horario) }
            if (giradaConFiltro != null) vistaPrevia = giradaConFiltro else mostrarConFiltro(girada, filtro)
        }
    }

    fun elegirFiltro(nuevo: Filtro) {
        if (nuevo == filtro) return
        filtro = nuevo
        val original = vistaPreviaOriginal ?: return
        ejecutar("No se pudo aplicar el filtro") { mostrarConFiltro(original, nuevo) }
    }

    private suspend fun mostrarConFiltro(original: Bitmap, filtroAplicado: Filtro) {
        val resultado = withContext(Dispatchers.Default) { Filtros.previsualizar(original, filtroAplicado) }
        if (filtro == filtroAplicado && vistaPreviaOriginal === original) vistaPrevia = resultado
    }

    fun descartarFoto() {
        cancelarImportacion()
        descartarFotoActual()
    }

    private fun descartarFotoActual() {
        fotoActual?.delete()
        fotoActual = null
    }

    fun aceptarPagina(alTerminar: () -> Unit) {
        val foto = fotoActual ?: return
        val esquinasElegidas = esquinas
        val giroElegido = giro
        val filtroElegido = filtro
        ejecutar("No se pudo procesar la página") {
            val destino = File(Carpetas.sesion(contexto), "pagina_${System.currentTimeMillis()}.jpg")
            val pagina = withContext(Dispatchers.Default) {
                ProcesadorPagina.procesar(foto, esquinasElegidas, giroElegido, filtroElegido, destino)
            }
            paginas.add(pagina)
            foto.delete()
            fotoActual = null
            val siguiente = fotosImportadas.removeFirstOrNull()
            if (siguiente == null) {
                importacion = null
                alTerminar()
            } else {
                importacion = importacion?.let { it.copy(actual = it.actual + 1) }
                mostrarFoto(siguiente)
            }
        }
    }

    suspend fun cargarParaVer(pagina: PaginaEscaneada): Bitmap =
        withContext(Dispatchers.IO) { CargadorImagen.cargarReducida(pagina.archivo, LADO_VISOR) }

    fun borrarPagina(pagina: PaginaEscaneada) {
        paginas.remove(pagina)
        pagina.archivo.delete()
    }

    fun crearPdf(alTerminar: () -> Unit) {
        if (paginas.isEmpty() || estadoPdf != EstadoCreacionPdf.ESPERANDO) return
        val paginasDelPdf = paginas.toList()
        val nombre = nombreDocumento
        estadoPdf = EstadoCreacionPdf.CREANDO
        ejecutar("No se pudo crear el PDF") {
            try {
                val inicio = SystemClock.elapsedRealtime()
                val archivo = withContext(Dispatchers.IO) {
                    repositorio.archivoParaNuevoPdf(nombre).also { GeneradorPdf.crear(contexto, paginasDelPdf, it) }
                }
                delay(DURACION_MINIMA_CREANDO - (SystemClock.elapsedRealtime() - inicio))
                estadoPdf = EstadoCreacionPdf.LISTO
                delay(PAUSA_PDF_LISTO)
                descartarDocumento()
                pdfRecienCreado = archivo
                alTerminar()
            } finally {
                if (estadoPdf == EstadoCreacionPdf.CREANDO) estadoPdf = EstadoCreacionPdf.ESPERANDO
            }
        }
    }

    fun mensajeErrorMostrado() {
        mensajeError = null
    }

    private fun ejecutar(mensajeSiFalla: String, trabajo: suspend () -> Unit) {
        viewModelScope.launch {
            ocupado = true
            try {
                trabajo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeError = "$mensajeSiFalla: ${e.message}"
            } catch (e: OutOfMemoryError) {
                mensajeError = "$mensajeSiFalla: el celular se quedó sin memoria"
            } finally {
                ocupado = false
            }
        }
    }

    private companion object {
        const val LADO_VISTA_PREVIA = 1600
        const val LADO_VISOR = 1500
        const val DURACION_MINIMA_CREANDO = 1200L
        const val PAUSA_PDF_LISTO = 700L

        fun nombrePorDefecto(): String =
            "Documento " + SimpleDateFormat("yyyy-MM-dd HH-mm", Locale.getDefault()).format(Date())
    }
}
