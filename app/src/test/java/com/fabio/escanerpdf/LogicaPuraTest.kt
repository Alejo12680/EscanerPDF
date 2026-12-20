package com.fabio.escanerpdf

import com.fabio.escanerpdf.datos.ImportadorFotos
import com.fabio.escanerpdf.datos.Punto
import com.fabio.escanerpdf.datos.RepositorioDocumentos
import com.fabio.escanerpdf.procesamiento.DetectorBordes
import com.fabio.escanerpdf.procesamiento.DetectorHojaClara
import com.fabio.escanerpdf.procesamiento.GeometriaRecorte
import com.fabio.escanerpdf.procesamiento.Mejorado
import com.fabio.escanerpdf.procesamiento.SeguimientoHoja
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

        val curva = Mejorado.curvaParaPapel(conteos)!!.map { it.toInt() and 0xFF }

        assertEquals(255, curva[250])
        assertEquals(0, curva[30])
        assertTrue(curva[150] in 1..254)
        assertTrue(curva.zipWithNext().all { (antes, despues) -> antes <= despues })
    }

    @Test
    fun curvaMejorado_paginaSinTextoNoSeRompe() {
        val conteos = FloatArray(256)
        conteos[250] = 1000f

        val curva = Mejorado.curvaParaPapel(conteos)!!.map { it.toInt() and 0xFF }

        assertEquals(255, curva[250])
        assertTrue(curva.zipWithNext().all { (antes, despues) -> antes <= despues })
    }

    @Test
    fun curvaMejorado_fotoSinPapel_noUsaLaCurvaDePapel() {
        val conteos = FloatArray(256) { 10f }

        assertNull(Mejorado.curvaParaPapel(conteos))
    }

    @Test
    fun curvaMejoradoFoto_estiraElContrasteSinQuemar() {
        val conteos = FloatArray(256)
        for (valor in 40..180) conteos[valor] = 10f

        val curva = Mejorado.curvaParaFoto(conteos).map { it.toInt() and 0xFF }

        assertEquals(0, curva[40])
        assertEquals(255, curva[180])
        assertTrue(curva[110] in 120..135)
        assertTrue(curva.zipWithNext().all { (antes, despues) -> antes <= despues })
    }

    @Test
    fun curvaMejoradoFoto_imagenPareja_noSaleNegra() {
        val conteos = FloatArray(256)
        conteos[200] = 1000f

        val curva = Mejorado.curvaParaFoto(conteos).map { it.toInt() and 0xFF }

        assertEquals(255, curva[200])
    }

    @Test
    fun muestreoImportar_soloReduceLasFotosMuyGrandes() {
        assertEquals(1, ImportadorFotos.muestreoPara(4000, 3000, 16_000_000))
        assertEquals(1, ImportadorFotos.muestreoPara(4608, 3456, 16_000_000))
        assertEquals(2, ImportadorFotos.muestreoPara(8160, 6120, 16_000_000))
        assertEquals(4, ImportadorFotos.muestreoPara(12000, 9000, 16_000_000))
    }

    @Test
    fun moverLado_soloAvanzaDeFrenteAlLado() {
        val esquinas = listOf(Punto(0.1f, 0.1f), Punto(0.9f, 0.1f), Punto(0.9f, 0.9f), Punto(0.1f, 0.9f))

        val movidas = GeometriaRecorte.moverLado(esquinas, 0, dx = 300f, dy = 200f, ancho = 1000f, alto = 2000f)

        assertCerca(listOf(Punto(0.1f, 0.2f), Punto(0.9f, 0.2f), esquinas[2], esquinas[3]), movidas)
    }

    @Test
    fun moverLado_seDetieneEnElBordeSinTorcerse() {
        val esquinas = listOf(Punto(0.2f, 0.3f), Punto(0.8f, 0.1f), Punto(0.9f, 0.9f), Punto(0.1f, 0.9f))

        val movidas = GeometriaRecorte.moverLado(esquinas, 0, dx = 0f, dy = -5000f, ancho = 1000f, alto = 1000f)

        assertEquals(0f, movidas[1].y, 1e-5f)
        assertEquals(movidas[0].x - esquinas[0].x, movidas[1].x - esquinas[1].x, 1e-5f)
        assertEquals(movidas[0].y - esquinas[0].y, movidas[1].y - esquinas[1].y, 1e-5f)
        assertEquals(esquinas.subList(2, 4), movidas.subList(2, 4))
    }

    @Test
    fun puntoMedio_estaEnLaMitadDelLado() {
        val esquinas = listOf(Punto(0.1f, 0.2f), Punto(0.9f, 0.4f), Punto(0.8f, 0.9f), Punto(0.2f, 0.8f))

        assertCerca(listOf(Punto(0.85f, 0.65f)), listOf(GeometriaRecorte.puntoMedio(esquinas, 1)))
        assertCerca(listOf(Punto(0.15f, 0.5f)), listOf(GeometriaRecorte.puntoMedio(esquinas, 3)))
    }

    @Test
    fun girar_mantieneElOrdenDeLasEsquinas() {
        val esquinas = listOf(Punto(0.1f, 0.2f), Punto(0.8f, 0.1f), Punto(0.9f, 0.9f), Punto(0.2f, 0.7f))

        for (horario in listOf(true, false)) {
            val giradas = GeometriaRecorte.girar(esquinas, horario)
            assertEquals(DetectorBordes.ordenarEsquinas(giradas), giradas)
        }
        assertCerca(listOf(Punto(0.3f, 0.2f)), GeometriaRecorte.girar(esquinas, horario = true).take(1))
        assertCerca(listOf(Punto(0.1f, 0.2f)), GeometriaRecorte.girar(esquinas, horario = false).take(1))
    }

    @Test
    fun girar_idaYVueltaDejaLoMismo() {
        val esquinas = listOf(Punto(0.1f, 0.2f), Punto(0.8f, 0.1f), Punto(0.9f, 0.9f), Punto(0.2f, 0.7f))

        val derecha = GeometriaRecorte.girar(esquinas, horario = true)
        assertCerca(esquinas, GeometriaRecorte.girar(derecha, horario = false))
        assertCerca(esquinas, (1..4).fold(esquinas) { actuales, _ -> GeometriaRecorte.girar(actuales, horario = true) })
        assertEquals(GeometriaRecorte.SIN_RECORTE, GeometriaRecorte.girar(GeometriaRecorte.SIN_RECORTE, horario = true))
    }

    @Test
    fun seguimientoHoja_apareceConLaPrimeraDeteccion() {
        val seguimiento = SeguimientoHoja()
        val hoja = rectangulo(0.2f, 0.2f, 0.8f, 0.8f)

        assertNull(seguimiento.actualizar(null))
        assertEquals(hoja, seguimiento.actualizar(hoja))
    }

    @Test
    fun seguimientoHoja_suavizaYSeOcultaTrasTresFallos() {
        val seguimiento = SeguimientoHoja()
        val hoja = rectangulo(0.2f, 0.2f, 0.8f, 0.8f)
        seguimiento.actualizar(hoja)
        seguimiento.actualizar(hoja)

        val suavizada = seguimiento.actualizar(rectangulo(0.24f, 0.2f, 0.84f, 0.8f))!!
        assertEquals(0.22f, suavizada[0].x, 1e-5f)

        assertNotNull(seguimiento.actualizar(null))
        assertNotNull(seguimiento.actualizar(null))
        assertNull(seguimiento.actualizar(null))
    }

    @Test
    fun seguimientoHoja_ignoraUnaDeteccionSueltaLejos() {
        val seguimiento = SeguimientoHoja()
        val hoja = rectangulo(0.2f, 0.2f, 0.8f, 0.8f)
        val lejos = rectangulo(0.5f, 0.5f, 0.9f, 0.9f)
        seguimiento.actualizar(hoja)
        seguimiento.actualizar(hoja)

        assertEquals(hoja, seguimiento.actualizar(lejos))
        assertEquals(lejos, seguimiento.actualizar(lejos))
    }

    @Test
    fun hojaClara_siLasDosCoinciden_elRecorteUsaElDetectorClasico() {
        val clara = rectangulo(0.2f, 0.2f, 0.8f, 0.8f)
        val clasica = rectangulo(0.21f, 0.2f, 0.8f, 0.81f)

        assertEquals(clasica, DetectorHojaClara.elegirParaRecorte(clara, clasica))
    }

    @Test
    fun hojaClara_siNoCoinciden_elRecorteUsaLaHojaClara() {
        val clara = rectangulo(0.5f, 0.5f, 0.9f, 0.9f)
        val clasica = rectangulo(0.1f, 0.1f, 0.9f, 0.9f)

        assertEquals(clara, DetectorHojaClara.elegirParaRecorte(clara, clasica))
        assertEquals(clara, DetectorHojaClara.elegirParaRecorte(clara, null))
    }

    @Test
    fun hojaClara_sinHojaClara_elRecorteQuedaComoAntes() {
        val clasica = rectangulo(0.1f, 0.1f, 0.9f, 0.9f)

        assertEquals(clasica, DetectorHojaClara.elegirParaRecorte(null, clasica))
        assertEquals(DetectorBordes.esquinasPorDefecto(), DetectorHojaClara.elegirParaRecorte(null, null))
    }

    private fun rectangulo(izquierda: Float, arriba: Float, derecha: Float, abajo: Float): List<Punto> =
        listOf(Punto(izquierda, arriba), Punto(derecha, arriba), Punto(derecha, abajo), Punto(izquierda, abajo))

    private fun assertCerca(esperadas: List<Punto>, reales: List<Punto>) {
        assertEquals(esperadas.size, reales.size)
        esperadas.zip(reales).forEach { (esperada, real) ->
            assertEquals(esperada.x, real.x, 1e-5f)
            assertEquals(esperada.y, real.y, 1e-5f)
        }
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
