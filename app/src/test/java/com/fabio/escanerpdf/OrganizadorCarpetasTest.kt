package com.fabio.escanerpdf

import com.fabio.escanerpdf.datos.ColorCarpeta
import com.fabio.escanerpdf.datos.OrganizadorCarpetas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class OrganizadorCarpetasTest {

    @get:Rule
    val temporal = TemporaryFolder()

    private lateinit var raiz: File
    private lateinit var organizador: OrganizadorCarpetas

    @Before
    fun preparar() {
        raiz = temporal.newFolder("pdfs")
        organizador = OrganizadorCarpetas(raiz)
    }

    private fun pdf(carpeta: File, nombre: String): File =
        File(carpeta, "$nombre.pdf").apply { writeText("%PDF-1.4") }

    @Test
    fun crearCarpeta_limpiaElNombre() {
        val nombre = organizador.crearCarpeta("  Tareas/2026 ")

        assertEquals("Tareas_2026", nombre)
        assertTrue(File(raiz, "Tareas_2026").isDirectory)
    }

    @Test
    fun crearCarpeta_repetidaSinImportarMayusculas_falla() {
        organizador.crearCarpeta("Cédulas")

        assertThrows(IOException::class.java) { organizador.crearCarpeta("cédulas") }
    }

    @Test
    fun crearCarpeta_nombreVacio_usaCarpeta() {
        assertEquals("Carpeta", organizador.crearCarpeta("   "))
    }

    @Test
    fun mover_aUnaCarpetaYDeVueltaAInicio() {
        val documento = organizador.documentoDe(pdf(raiz, "Taller"))
        organizador.crearCarpeta("Grado 11")

        val movido = organizador.mover(documento, "Grado 11")

        assertEquals(File(File(raiz, "Grado 11"), "Taller.pdf"), movido)
        assertTrue(organizador.listar(null).isEmpty())
        assertEquals(listOf("Taller"), organizador.listar("Grado 11").map { it.nombre })

        organizador.mover(organizador.documentoDe(movido), null)

        assertEquals(listOf("Taller"), organizador.listar(null).map { it.nombre })
        assertTrue(organizador.listar("Grado 11").isEmpty())
    }

    @Test
    fun mover_conNombreRepetido_agregaUnNumero() {
        organizador.crearCarpeta("Grado 11")
        pdf(File(raiz, "Grado 11"), "Taller")
        val documento = organizador.documentoDe(pdf(raiz, "Taller"))

        val movido = organizador.mover(documento, "Grado 11")

        assertEquals("Taller (2).pdf", movido.name)
        assertEquals(2, organizador.listar("Grado 11").size)
    }

    @Test
    fun renombrarCarpeta_conservaSusPdf() {
        organizador.crearCarpeta("Cedulas")
        pdf(File(raiz, "Cedulas"), "cédula majo")

        val nuevo = organizador.renombrarCarpeta("Cedulas", "Cédulas 2026")

        assertEquals("Cédulas 2026", nuevo)
        assertFalse(File(raiz, "Cedulas").exists())
        assertEquals(listOf("cédula majo"), organizador.listar("Cédulas 2026").map { it.nombre })
    }

    @Test
    fun renombrarCarpeta_soloCambiarMayusculas_funciona() {
        organizador.crearCarpeta("tareas")

        assertEquals("Tareas", organizador.renombrarCarpeta("tareas", "Tareas"))
        assertEquals(listOf("Tareas"), organizador.listarCarpetas().map { it.nombre })
    }

    @Test
    fun renombrarCarpeta_aUnNombreQueYaExiste_falla() {
        organizador.crearCarpeta("Tareas")
        organizador.crearCarpeta("Talleres")

        assertThrows(IOException::class.java) { organizador.renombrarCarpeta("Talleres", "TAREAS") }
    }

    @Test
    fun borrarCarpeta_borraTambienSusPdf() {
        organizador.crearCarpeta("Viejos")
        pdf(File(raiz, "Viejos"), "uno")
        pdf(File(raiz, "Viejos"), "dos")
        pdf(raiz, "suelto")

        assertTrue(organizador.borrarCarpeta("Viejos"))
        assertFalse(File(raiz, "Viejos").exists())
        assertEquals(listOf("suelto"), organizador.listarTodos().map { it.nombre })
    }

    @Test
    fun listarCarpetas_cuentaLosPdfYOrdenaSinFijarseEnTildes() {
        organizador.crearCarpeta("Cálculo")
        organizador.crearCarpeta("biología")
        organizador.crearCarpeta("Álgebra")
        pdf(File(raiz, "biología"), "célula")
        File(File(raiz, "biología"), "nota.txt").writeText("no es un pdf")

        val carpetas = organizador.listarCarpetas()

        assertEquals(listOf("Álgebra", "biología", "Cálculo"), carpetas.map { it.nombre })
        assertEquals(listOf(0, 1, 0), carpetas.map { it.cantidadPdfs })
    }

    @Test
    fun listarTodos_incluyeLosPdfDeLasCarpetas() {
        pdf(raiz, "suelto")
        organizador.crearCarpeta("A")
        pdf(File(raiz, "A"), "dentro")

        assertEquals(setOf("suelto", "dentro"), organizador.listarTodos().map { it.nombre }.toSet())
        assertEquals(listOf("suelto"), organizador.listar(null).map { it.nombre })
    }

    @Test
    fun archivoParaNuevoPdf_enUnaCarpetaQueYaNoExiste_guardaEnInicio() {
        organizador.crearCarpeta("Grado 11")

        assertEquals(File(File(raiz, "Grado 11"), "Taller.pdf"), organizador.archivoParaNuevoPdf("Taller", "Grado 11"))

        organizador.borrarCarpeta("Grado 11")

        assertEquals(File(raiz, "Taller.pdf"), organizador.archivoParaNuevoPdf("Taller", "Grado 11"))
    }

    @Test
    fun carpetaDelArchivo_distingueInicioDeUnaCarpeta() {
        organizador.crearCarpeta("Cédulas")

        assertNull(organizador.carpetaDelArchivo(pdf(raiz, "suelto")))
        assertEquals("Cédulas", organizador.carpetaDelArchivo(pdf(File(raiz, "Cédulas"), "majo")))
    }

    @Test
    fun color_porDefectoEsAzul_yUnValorDesconocidoTambien() {
        organizador.crearCarpeta("Tareas")
        assertEquals(ColorCarpeta.AZUL, organizador.listarCarpetas().single().color)

        File(File(raiz, "Tareas"), ".color").writeText("FUCSIA")

        assertEquals(ColorCarpeta.AZUL, organizador.listarCarpetas().single().color)
    }

    @Test
    fun cambiarColor_seGuardaYSigueAlRenombrar() {
        organizador.crearCarpeta("Tareas")

        organizador.cambiarColor("Tareas", ColorCarpeta.VERDE)
        assertEquals(ColorCarpeta.VERDE, organizador.listarCarpetas().single().color)

        organizador.renombrarCarpeta("Tareas", "Talleres")
        assertEquals(ColorCarpeta.VERDE, organizador.listarCarpetas().single().color)
    }

    @Test
    fun cambiarColor_noCuentaComoPdfNiCambiaLaFecha() {
        organizador.crearCarpeta("Tareas")
        val carpeta = File(raiz, "Tareas")
        carpeta.setLastModified(1_700_000_000_000)

        organizador.cambiarColor("Tareas", ColorCarpeta.MORADO)

        val listada = organizador.listarCarpetas().single()
        assertEquals(0, listada.cantidadPdfs)
        assertEquals(1_700_000_000_000, listada.fechaModificacion)
        assertTrue(organizador.listarTodos().isEmpty())
    }
}
