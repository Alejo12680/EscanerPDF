package com.fabio.escanerpdf

import com.fabio.escanerpdf.datos.ImportadorFotos
import com.fabio.escanerpdf.datos.Punto
import com.fabio.escanerpdf.datos.RepositorioDocumentos
import com.fabio.escanerpdf.procesamiento.DetectorBordes
import com.fabio.escanerpdf.procesamiento.Mejorado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicaPuraTest {

    @Test
    fun ordenarEsquinas_puntosDesordenados_quedanEnSentidoHorarioDesdeArribaIzquierda() {
        val supIzq = Punto(0.10f, 0.10f)
        val supDer = Punto(0.88f, 0.12f)
        val infDer = Punto(0.90f, 0.85f)
        val infIzq = Punto(0.15f, 0.90f)

        val ordenadas = DetectorBordes.ordenarEsquinas(listOf(infDer, supIzq, infIzq, supDer))

        assertEquals(listOf(supIzq, supDer, infDer, infIzq), ordenadas)
    }

    @Test
    fun ordenarEsquinas_hojaGirada30Grados_conservaElOrden() {
        val supIzq = Punto(0.390f, 0.090f)
        val supDer = Punto(0.910f, 0.390f)
        val infDer = Punto(0.610f, 0.910f)
        val infIzq = Punto(0.090f, 0.610f)

        val ordenadas = DetectorBordes.ordenarEsquinas(listOf(infIzq, infDer, supDer, supIzq))

        assertEquals(listOf(supIzq, supDer, infDer, infIzq), ordenadas)
    }

    @Test
    fun curvaMejorado_papelBlancoYTextoNegro() {
        val conteos = FloatArray(256)
        for (valor in 250..255) conteos[valor] = 100f
        conteos[150] = 20f
        conteos[30] = 10f

        val curva = Mejorado.calcularCurva(conteos).map { it.toInt() and 0xFF }

        assertEquals(255, curva[250])
        assertEquals(0, curva[30])
        assertTrue(curva[150] in 1..254)
        assertTrue(curva.zipWithNext().all { (antes, despues) -> antes <= despues })
    }

    @Test
    fun curvaMejorado_paginaSinTextoNoSeRompe() {
        val conteos = FloatArray(256)
        conteos[200] = 1000f

        val curva = Mejorado.calcularCurva(conteos).map { it.toInt() and 0xFF }

        assertEquals(255, curva[200])
        assertTrue(curva.zipWithNext().all { (antes, despues) -> antes <= despues })
    }

    @Test
    fun muestreoImportar_soloReduceLasFotosMuyGrandes() {
        assertEquals(1, ImportadorFotos.muestreoPara(4000, 3000, 16_000_000))
        assertEquals(1, ImportadorFotos.muestreoPara(4608, 3456, 16_000_000))
        assertEquals(2, ImportadorFotos.muestreoPara(8160, 6120, 16_000_000))
        assertEquals(4, ImportadorFotos.muestreoPara(12000, 9000, 16_000_000))
    }

    @Test
    fun limpiarNombre_reemplazaCaracteresProhibidos() {
        assertEquals("Tarea_ 1_2", RepositorioDocumentos.limpiarNombre("  Tarea: 1/2 "))
    }

    @Test
    fun limpiarNombre_vacio_usaNombrePorDefecto() {
        assertEquals("Documento", RepositorioDocumentos.limpiarNombre("   "))
    }

    @Test
    fun limpiarNombre_quitaCaracteresInvisiblesYDeControl() {
        assertEquals("Notasfdp.exe", RepositorioDocumentos.limpiarNombre("Notas‮fdp.exe"))
        assertEquals("Tarea final", RepositorioDocumentos.limpiarNombre("Tarea\u0000\n final​"))
    }

    @Test
    fun limpiarNombre_sinPuntosAlInicio() {
        assertEquals("oculto", RepositorioDocumentos.limpiarNombre(" ..oculto"))
        assertEquals("Documento", RepositorioDocumentos.limpiarNombre(".."))
    }
}
