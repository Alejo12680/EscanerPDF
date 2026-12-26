# EscanerPDF

App Android para estudiantes que fotografía hojas y las convierte en PDF. Funciona 100% sin internet.

- **Lenguaje:** Kotlin + Jetpack Compose
- **Cámara:** CameraX (~12 MP)
- **Procesamiento:** OpenCV 4.12.0 (bordes, enderezado, blanco y negro)
- **PDF:** PdfBox-Android
- **Arquitectura:** MVVM
- **Celulares objetivo:** Android 12 a 16 (Samsung, Motorola, Oppo), en vertical. `minSdk` 24.
- **Distribución:** APK (no Play Store)

---

## Índice

1. [Qué hace la app](#1-qué-hace-la-app)
2. [Decisiones técnicas y por qué](#2-decisiones-técnicas-y-por-qué)
3. [Estructura del proyecto](#3-estructura-del-proyecto)
4. [El viaje de una foto (recorrido por el código)](#4-el-viaje-de-una-foto-recorrido-por-el-código)
5. [Archivo por archivo](#5-archivo-por-archivo)
6. [Kotlin para quien viene de Java](#6-kotlin-para-quien-viene-de-java)
7. [Conceptos de Jetpack Compose usados](#7-conceptos-de-jetpack-compose-usados)
8. [Compilar, instalar y probar](#8-compilar-instalar-y-probar)
9. [Seguridad y privacidad](#9-seguridad-y-privacidad)
10. [Limitaciones conocidas](#10-limitaciones-conocidas)
11. [Pendientes e ideas](#11-pendientes-e-ideas)

---

## 1. Qué hace la app

```
Bienvenida ──► Inicio ──Escanear──► Cámara ──foto──► Recorte ──Otra página──► Cámara ...
                                                        │
                                                        └──Listo──► Revisión ──Crear PDF──► Inicio
                                                                       │                     (PDF resaltado)
                                                                       └──Agregar──► Cámara
```

0. **Bienvenida:** al abrir la app aparece el logo sobre un fondo azulado, con una animación corta (la línea roja "escanea" la hoja). Después pasa sola a Inicio.

1. **Inicio:** portada con ilustración cuando no hay documentos, o la lista de PDFs creados. Cada PDF es una tarjeta azul con la **miniatura de su primera página**, el nombre, la fecha, el número de páginas y el tamaño. Tocar la tarjeta **abre** el PDF; el botón redondo de la derecha abre un menú con **Compartir**, **Descargar** (copiar a la carpeta pública), **Mover a carpeta** y **Borrar**. **Carpetas:** arriba de la lista está **"Añadir carpeta"**, y debajo las carpetas (con el mismo estilo de tarjeta pero en un azul más claro, un ícono de carpeta y cuántos PDF tienen). Tocar una carpeta la abre en la misma pantalla, con su nombre arriba y una flecha para volver; su menú tiene **Renombrar**, **Cambiar color** (azul, turquesa, verde, morado, naranja, rojo o gris), **Compartir** (todos sus PDF juntos) y **Borrar** (con sus PDF, después de un aviso que dice cuántos son). Al escanear con una carpeta abierta, el PDF nuevo se guarda en ella, y **Descargar** copia a `Descargas/EscanerPDF/<carpeta>`. Abajo, la barra **"Desliza para escanear"** abre la cámara. Arriba, **Cerrar** cierra la app por completo.
2. **Cámara:** vista previa en 4:3 y botón disparador. Muestra qué número de página se va a tomar. Cuando la app encuentra la hoja, la marca **en vivo con un área azul** y aparece "Mantén la cámara fija"; si la hoja sale de la imagen, el área desaparece. Desde la segunda página aparece **Listo (n)** a la derecha del disparador; la fila inferior se divide en tres espacios iguales (`Modifier.weight(1f)` a cada lado), así el botón nunca se monta sobre el disparador aunque la pantalla sea angosta. A la izquierda está **Importar**: abre el selector de fotos de Android para elegir hasta 20 fotos de la galería, y cada una pasa por el recorte como una página.
3. **Recorte:** la app propone las 4 esquinas de la hoja y el usuario las ajusta si hace falta (con lupa). Hay **8 puntos**: las 4 esquinas y uno en la mitad de cada lado, que mueve ese lado completo. Abajo están **Rotar a la izquierda**, **Rotar a la derecha**, **Sin recortar** (toma la foto completa; el mismo botón pasa a decir **Recortar** y devuelve los puntos como estaban) y **Siguiente**. Con fotos importadas, el título dice "Foto 2 de 3" y **Omitir** salta la foto.
4. **Filtros:** la página ya enderezada, en su resolución real, con zoom (pellizcar o tocar dos veces) para ver si quedó nítida o pixelada. Abajo, una tira con 4 miniaturas de la misma página: **Color**, **Escala** (de grises), **Fax** (blanco y negro puro) y **Mejorado** (el que viene marcado). El filtro elegido se mantiene para las páginas siguientes. **Otra página** vuelve a la cámara y **Listo** pasa a Revisión; con fotos importadas, mientras queden más, hay un solo botón: **Siguiente foto**. "Atrás" vuelve al recorte sin perder los puntos.
5. **Revisión:** miniaturas de las páginas (tocar una la abre en pantalla completa con zoom), borrar páginas, agregar más y nombre del documento.
6. **Crear PDF:** una pantalla de espera con el logo animado ("Creando tu PDF…" y luego "¡PDF listo!") cubre el cambio mientras se arma el PDF. Se guarda en la carpeta privada y se vuelve a Inicio con el PDF nuevo resaltado.

---

## 2. Decisiones técnicas y por qué

| Decisión | Por qué |
|---|---|
| **Sin permiso de INTERNET** | Privacidad: las fotos nunca salen del celular. El manifest además *elimina* `INTERNET` y `ACCESS_NETWORK_STATE` por si alguna librería los agrega (CameraX trae `media3-common`, que agrega `ACCESS_NETWORK_STATE`). |
| **Sin ML Kit ni Google Play Services** | Funcionan con descargas de modelos y servicios de Google; queremos que todo esté dentro del APK. |
| **CameraX con ~12 MP** | Suficiente nitidez para texto sin archivos gigantes. Se pide 4000x3000; si el celular no la tiene, usa la más cercana por encima (p. ej. 4032x3024) y si no hay, por debajo. |
| **OpenCV detecta en pequeño, endereza en grande** | Detectar bordes en 600 px es rápido y basta (el usuario puede corregir). El enderezado se hace sobre la foto original completa para no perder nitidez. |
| **OpenCV 4.12.0** | Desde la 4.12.0 sus librerías nativas están alineadas a páginas de 16 KB. Con la 4.10.0, un celular con Android 15 y páginas de 16 KB no podría cargar OpenCV, y Android 16 la correría en "modo compatibilidad". |
| **PdfBox-Android con JPEG incrustado tal cual** (calidad 95 en Fax, 90 en Color, Escala y Mejorado) | El JPEG se mete en el PDF sin descomprimir ni recomprimir (filtro `DCTDecode`): no se pierde calidad y el PDF pesa casi lo mismo que las fotos. Ideal para WhatsApp. |
| **El PDF se guarda primero en la carpeta privada** | No hace falta ningún permiso. Solo cuando el usuario toca "Descargar" se copia a `Download/EscanerPDF`. |
| **Carpetas de verdad, sin base de datos** | Cada carpeta es una carpeta dentro de `files/pdfs`. Mover un PDF es renombrar el archivo (instantáneo, sin copiar), no hay una lista aparte que se pueda desordenar, y Compartir, el FileProvider y el paso de datos a un celular nuevo funcionan sin cambios. Un solo nivel: no hay carpetas dentro de carpetas. |
| **FileProvider para Abrir y Compartir** | Android prohíbe pasar rutas `file://` a otras apps. El FileProvider entrega una URI `content://` con permiso temporal de lectura. |
| **MVVM** | Las pantallas (Compose) solo dibujan; el estado vive en los ViewModel; el trabajo pesado está en `procesamiento/` y los archivos en `datos/`. |
| **Íconos como Vector Assets** | Un XML pequeño por ícono, en vez de la librería `material-icons-extended`, que pesa varios MB. |
| **Solo librerías ARM (`abiFilters`)** | Los celulares reales son ARM. Quitar las versiones x86 de OpenCV reduce mucho el APK. |
| **`useLegacyPackaging = true`** | Comprime las `.so` dentro del APK: archivo más chico para pasarlo por WhatsApp o Drive (se descomprimen al instalar). |
| **`compileSdk 37`** | `androidx.core` 1.19 y `material3` 1.5 exigen compilar contra Android 37. Se usa 37.0 (no 37.1) porque es lo máximo que soporta AGP 9.1.1. |
| **`targetSdk 36`** | Ver [sección 10](#targetsdk-36). Coincide con Android 16, el más nuevo de los celulares objetivo. |
| **Orientación vertical fija, también en la foto** | La app y la foto siempre son verticales, igual que la pantalla. La rotación automática de CameraX está **desactivada**: con el celular acostado sobre la hoja (mirando hacia abajo), el sensor de gravedad no sabe dónde es "arriba" y la foto salía de lado. |
| **Mejorado por defecto, con Color, Escala y Fax opcionales** | Mejorado corrige la luz (papel blanco parejo, sin sombras) pero **no** obliga a cada punto a ser blanco o negro, así que el texto impreso en gris (formularios, sellos, registros civiles) se conserva. Fax (el antiguo B/N) da blanco y negro puro: es el más liviano y limpia el grano del papel reciclado, pero puede borrar texto gris. Color sirve para sellos, firmas en azul o dibujos, y Escala para fotos o sombreados; los dos guardan la hoja tal como se ve. Los nombres los eligió el usuario: Escala era "Gris" y Fax era "B/N". |
| **`largeHeap`** | Margen extra de memoria para fotos de 12 MP en celulares básicos. |

---

## 3. Estructura del proyecto

```
app/src/main/
├── AndroidManifest.xml
├── res/
│   ├── drawable/ic_*.xml              Íconos vectoriales (ver tabla en 5.8)
│   ├── drawable/ic_launcher_*.xml     Capas del ícono de la app (fondo, logo y monocromo)
│   ├── drawable/logo_*.xml            Partes del logo para animarlo (hoja, línea roja, "+", nombre)
│   ├── drawable/fondo_bienvenida.xml  Degradado azulado de la ventana al abrir (Android 7 a 11)
│   ├── mipmap-anydpi-v26/             Ícono adaptable (Android 8+)
│   ├── mipmap-*dpi/ic_launcher*.webp  Ícono en imagen para Android 7
│   ├── raw/sonido_mas.wav             Sonido de la bienvenida cuando aparece el "+"
│   ├── values/themes.xml              Tema de la ventana (fondo al abrir)
│   ├── values-v31/themes.xml          Pantalla de inicio del sistema (Android 12+)
│   └── xml/file_paths.xml             Carpetas que el FileProvider puede compartir
└── java/com/fabio/escanerpdf/
    ├── MainActivity.kt                Única Activity: carga el tema y la navegación
    ├── datos/
    │   ├── Modelos.kt                 Punto, Filtro, EstadoCreacionPdf, PaginaEscaneada, DocumentoPdf, PortadaPdf, CarpetaPdf
    │   ├── Carpetas.kt                Carpetas privadas de la app
    │   ├── RepositorioDocumentos.kt   Puerta de entrada a los PDFs: carpetas, compartir y copiar a Descargas
    │   ├── OrganizadorCarpetas.kt     Carpetas y PDFs en disco (crear, renombrar, mover, borrar, nombres seguros)
    │   ├── PortadasPdf.kt             Miniatura de la primera página y número de páginas de cada PDF
    │   └── ImportadorFotos.kt         Copia las fotos elegidas de la galería a la carpeta privada
    ├── procesamiento/
    │   ├── OpenCv.kt                  Carga la librería nativa una sola vez
    │   ├── CargadorImagen.kt          Lee fotos reducidas y derechas (EXIF)
    │   ├── DetectorBordes.kt          Encuentra las 4 esquinas de la hoja
    │   ├── GeometriaRecorte.kt        Mover un lado, girar las esquinas y "Sin recortar"
    │   ├── DetectorHojaClara.kt       Busca la hoja como la mancha clara y rectangular más grande (rápido, para la cámara en vivo)
    │   ├── SeguimientoHoja.kt         Suaviza la hoja detectada en vivo para que el área azul no salte
    │   ├── BlancoYNegro.kt            Filtro Fax: blanco y negro puro
    │   ├── Iluminacion.kt             Corrige la luz de la página (compartido por Fax y Mejorado)
    │   ├── Mejorado.kt                Filtro Mejorado: papel blanco y texto gris conservado
    │   ├── Filtros.kt                 Miniaturas de la página con Color, Escala, Fax y Mejorado
    │   ├── ProcesadorPagina.kt        Endereza en resolución completa y guarda JPEG 95
    │   └── GeneradorPdf.kt            Arma el PDF con PdfBox
    ├── viewmodel/
    │   ├── EscanerViewModel.kt        Estado del documento que se está escaneando
    │   └── InicioViewModel.kt         Carpetas, lista de PDFs, sus miniaturas y sus acciones
    └── ui/
        ├── navegacion/NavegacionApp.kt   Rutas y pila de pantallas
        ├── bienvenida/PantallaBienvenida.kt  Logo animado al abrir la app
        ├── bienvenida/SonidoBienvenida.kt    Reproduce el sonido del "+" (respeta el modo silencio)
        ├── inicio/PantallaInicio.kt      Inicio: carpetas y PDFs, abrir una carpeta, menús y diálogos
        ├── inicio/Tarjetas.kt            Estilo de vidrio, tarjeta de PDF, tarjeta de carpeta y menú
        ├── inicio/DialogosCarpeta.kt     Nombre de carpeta, panel "Mover a…" y borrar carpeta
        ├── inicio/AccionesPdf.kt         Intents de Abrir y Compartir (uno o varios PDF)
        ├── camara/PantallaCamara.kt      Permiso, vista previa, hoja en vivo (área azul) y captura
        ├── recorte/PantallaRecorte.kt    Rotar, Sin recortar, Repetir/Omitir y Siguiente
        ├── recorte/EditorEsquinas.kt     Foto con 8 puntos arrastrables (esquinas y lados) y lupa
        ├── filtros/PantallaFiltros.kt    Página enderezada con zoom, tira de filtros, Otra página y Listo
        ├── revision/PantallaRevision.kt  Miniaturas, nombre y Crear PDF
        ├── revision/VisorPagina.kt       Página en pantalla completa con zoom
        ├── revision/CapaCreandoPdf.kt    Pantalla de espera mientras se crea el PDF
        ├── componentes/Botones.kt        Botones con degradado (BotonDegradado, BotonSuave, BotonCristal)
        ├── componentes/ImagenConZoom.kt  Imagen que se agranda con pellizco o doble toque (Filtros y Revisión)
        ├── componentes/DeslizarParaEscanear.kt  Barra de "Desliza para escanear"
        ├── componentes/LogoAnimado.kt    Logo en capas (la línea roja y el "+" se animan)
        └── theme/                        Colores de la app (azul, naranja) y tipografía

app/src/test/java/com/fabio/escanerpdf/LogicaPuraTest.kt          Pruebas que corren en la PC
app/src/test/java/com/fabio/escanerpdf/OrganizadorCarpetasTest.kt  Pruebas de las carpetas (en la PC, con carpetas temporales)
```

**Regla de dependencias:** `ui` → `viewmodel` → `procesamiento` / `datos`. Nunca al revés: ni `procesamiento` ni `datos` saben que existe Compose.

---

## 4. El viaje de una foto (recorrido por el código)

Seguir este recorrido con el código abierto es la mejor forma de entender la app.

1. **Inicio → Cámara.** En `PantallaInicio` se toca "Escanear". `NavegacionApp` llama a `escaner.nuevoDocumento(carpeta)` (vacía la sesión anterior y recuerda la carpeta abierta, o `null` si se está en Inicio) y navega a `camara`.
2. **Permiso.** `PantallaCamara` revisa el permiso de cámara; si falta, lo pide con `rememberLauncherForActivityResult`.
3. **Captura.** `tomarFoto()` le pide a CameraX que guarde un JPEG en `cache/capturas/foto_<hora>.jpg`, siempre en vertical. Según el celular, el giro se aplica de dos formas: algunos guardan la foto "acostada" y anotan en el EXIF cuántos grados hay que girarla; otros (como el Moto g22) ya giran los píxeles y dejan el EXIF en 0. La app funciona con ambos porque siempre lee el EXIF.
4. **Cámara → Recorte.** `alCapturar(foto, hojaEnVivo)` llama a `escaner.cargarFoto(foto, hojaEnVivo)` y navega a `recorte`. `hojaEnVivo` dice si el área azul se veía al tocar el disparador.
   - **O importar:** "Importar" abre el selector de fotos. `escaner.importarFotos(fotos)` copia cada una a `cache/capturas/importada_<hora>_<n>.jpg` con `ImportadorFotos`, navega a `recorte` y carga la primera; las demás esperan en una cola. Desde ahí siguen el mismo camino que una foto de la cámara.
5. **Vista previa y detección** (`EscanerViewModel.cargarFoto`, en un hilo de fondo):
   - `CargadorImagen.cargarReducida(foto, 1600)` → Bitmap pequeño (lado mayor entre 1600 y 3200 px) ya girado según el EXIF.
   - `DetectorBordes.detectar(bitmap)` → 4 esquinas **normalizadas** (0..1).
   - El recorte muestra la foto tal cual, sin filtro: el filtro se elige después, sobre la página ya enderezada.
6. **Ajuste manual.** `EditorEsquinas` dibuja la foto y los 8 puntos. Cada arrastre calcula la lista nueva de esquinas y llama a `escaner.cambiarEsquinas(nuevas)`.
   - **Rotar:** `escaner.girar(horario)` gira la foto reducida 90° y también las esquinas, y suma esos grados en `giro`.
   - **Sin recortar:** `escaner.alternarSinRecortar()` pone las esquinas en las 4 puntas de la foto, o devuelve las que había.
7. **Siguiente → Filtros** → `escaner.prepararFiltros()` y se navega a `filtros`. En un hilo de fondo, `ProcesadorPagina.procesar(foto, esquinas, giro, filtro, destino)` arma la página final con el filtro elegido:
   - `Imgcodecs.imread` lee la foto **original completa** (12 MP) **en color** (filtro Color) o directamente **en gris** (Escala, Fax y Mejorado), sin aplicar EXIF, y `girar()` aplica la **misma** rotación que tenía la vista previa: la del EXIF más el `giro` del usuario. Así las esquinas normalizadas coinciden exactamente.
   - Las esquinas se multiplican por el tamaño real → `warpPerspective` "aplana" la hoja.
   - Con Fax se aplica `BlancoYNegro.aplicar()` y con Mejorado `Mejorado.aplicar()`; con Color y Escala la página enderezada se guarda tal cual. Se guarda `files/sesion/pagina_<hora>.jpg` (calidad 95 en Fax, 90 en los demás).
   - Se crea una miniatura de 400 px para Revisión.
   - Esa página se carga en grande (`CargadorImagen.cargarHasta`, hasta 4096 px) para verla con zoom, y `Filtros.miniaturas` arma las 4 miniaturas de la tira.
   - Al tocar otro filtro se procesa otra vez la foto original con ese filtro. Cada resultado queda guardado como **borrador**: volver a un filtro ya visto es instantáneo.
8. **Listo u Otra página** → `escaner.aceptarPagina()`: la página del filtro elegido pasa a `escaner.paginas` (no se vuelve a procesar), se borran los otros borradores y la foto original de `cache/capturas`.
9. **Revisión.** `PantallaRevision` muestra `escaner.paginas`. Se pueden borrar páginas, cambiar el nombre o tocar una página para revisarla con zoom (`VisorPagina`).
10. **Crear PDF** → `escaner.crearPdf()`:
   - `estadoPdf` pasa a `CREANDO` y aparece `CapaCreandoPdf` encima de toda la pantalla.
   - `RepositorioDocumentos.archivoParaNuevoPdf(nombre)` limpia el nombre y evita repetidos (`Nombre (2).pdf`).
   - `GeneradorPdf.crear()` mete cada JPEG en una página.
   - `PortadasPdf.guardar()` guarda la miniatura de la primera página (la misma de Revisión) como portada del PDF. Así, en Inicio aparece al instante, sin tener que abrir el PDF para dibujarla.
   - Si terminó muy rápido, espera hasta completar 1,2 s (`DURACION_MINIMA_CREANDO`), para que la capa no aparezca y desaparezca de golpe.
   - `estadoPdf` pasa a `LISTO` ("¡PDF listo!") durante 0,7 s (`PAUSA_PDF_LISTO`).
   - Se vacía la sesión, se guarda `pdfRecienCreado` para resaltarlo y se navega a Inicio. La capa sigue tapando Revisión mientras se desvanece, así no se ve la lista de páginas vaciándose.
10. **De vuelta en Inicio.** `PantallaInicio` recarga la lista desde `files/pdfs` y resalta el PDF nuevo.

### ¿Por qué coordenadas normalizadas?

La vista previa mide ~1600 px y la original ~4000 px. Si la esquina se guardara en píxeles de la vista previa, habría que convertirla. Guardándola como fracción (por ejemplo `x = 0.25` significa "a un cuarto del ancho"), sirve para cualquier tamaño: en pantalla se multiplica por el ancho dibujado, y para enderezar, por el ancho real de la foto.

---

## 5. Archivo por archivo

### 5.1 Configuración

**`gradle/libs.versions.toml`** — catálogo de versiones: cada librería se declara una vez con su versión y en `build.gradle.kts` se usa como `libs.nombre`. Para actualizar una librería se cambia solo aquí.

**`app/build.gradle.kts`**

| Bloque | Qué hace |
|---|---|
| `compileSdk { version = release(37) }` | Versión de Android contra la que se compila (APIs disponibles). |
| `minSdk = 24` | Android mínimo en el que se instala. |
| `targetSdk = 36` | Versión cuyos comportamientos acepta la app (ver sección 10). |
| `versionCode = 3`, `versionName = "1.2"` | `versionCode` es un número entero que Android compara entre APKs: no deja instalar uno con un número **menor** que el instalado, y Play Store exige subirlo en cada publicación. Subirlo en cada entrega también permite saber qué versión tiene cada celular. `versionName` es el texto que ve el usuario en *Ajustes → Apps*. La 1.1 trajo los filtros Color y Gris, el B/N con núcleo oscuro y el diseño nuevo. La 1.2 trae el filtro Mejorado, importar desde la galería, los 8 puntos con Rotar y Sin recortar, la pantalla de filtros con zoom y la hoja en vivo en la cámara. |
| `ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }` | Va **dentro de `defaultConfig`**. Solo empaqueta las `.so` de procesadores ARM. |
| `packaging { jniLibs { useLegacyPackaging = true } }` | Comprime las `.so` dentro del APK. |
| `dependencies` | Compose, Navigation, Lifecycle/ViewModel, CameraX, ExifInterface, OpenCV y PdfBox. |
| `implementation(libs.pdfbox.android) { exclude(group = "org.bouncycastle") }` | Quita BouncyCastle, la librería de cifrado que trae PdfBox. La app no cifra PDFs y esa versión tenía fallas conocidas (ver sección 9). |

### 5.2 Manifest y FileProvider

**`AndroidManifest.xml`**
- `uses-feature camera required=true`: la app necesita cámara.
- `CAMERA`: se pide al entrar a la cámara.
- `WRITE_EXTERNAL_STORAGE maxSdkVersion=28`: solo existe para Android 9 o menos. En Android 10+ se usa MediaStore, que no requiere permiso. Con celulares Android 12+ ese camino nunca se ejecuta, pero no estorba.
- `INTERNET` y `ACCESS_NETWORK_STATE` con `tools:node="remove"`: borran esos permisos si una librería los trae. Gradle avisa *"INTERNET was tagged ... but no other declaration present"*: es buena señal, significa que ninguna librería pidió internet.
- `screenOrientation="portrait"`: vertical fija. `tools:ignore` silencia el aviso de lint sobre orientación bloqueada.
- `largeHeap="true"`: más memoria para fotos grandes.
- `allowBackup="false"` + `dataExtractionRules` + `fullBackupContent`: los PDFs **no** se suben a la copia de seguridad de Google Drive. Solo pasan de un celular a otro cuando el usuario estrena celular y copia los datos por cable o Wi-Fi (Android 12+). Detalles en la sección 9.
- `android:icon="@mipmap/ic_launcher"` y `android:roundIcon="@mipmap/ic_launcher_round"`: el ícono de la app (ver 5.8).
- `android:theme="@style/Theme.EscanerPDF"`: el tema de `res/values/themes.xml`, que define cómo se ve la ventana **antes** de que Compose dibuje (ver 5.8).
- `<provider FileProvider>`: autoridad `${applicationId}.fileprovider`, apunta a `@xml/file_paths`.

**`res/xml/file_paths.xml`** — el FileProvider solo puede compartir `files/pdfs/`. Las fotos y páginas en proceso nunca quedan expuestas.

**`res/xml/data_extraction_rules.xml`** (Android 12+) y **`res/xml/backup_rules.xml`** (Android 6 a 11) — reglas de copia de seguridad:
- `<cloud-backup>` y `<full-backup-content>` excluyen todo (`<exclude domain="..." path="." />` en cada carpeta de la app).
- `<device-transfer>` incluye solo `files/pdfs/`: al pasar los datos a un celular nuevo, se van los PDFs, pero no las fotos ni las páginas a medio escanear.

### 5.3 `datos/`

**`Modelos.kt`**
- `Punto(x, y)`: coordenadas normalizadas 0..1.
- `Filtro`: `enum class` con `COLOR`, `GRIS`, `BLANCO_NEGRO` y `MEJORADO`; cada uno trae su `etiqueta` para el botón ("Color", "Escala", "Fax", "Mejorado"). Un `enum` de Kotlin es igual que en Java, y `Filtro.entries` da la lista de todos en el orden en que están escritos, que es el orden de los botones.
  - En el código los nombres siguen siendo `GRIS` y `BLANCO_NEGRO` porque describen lo que hace cada filtro; lo que ve el usuario es la `etiqueta`. Cambiar una etiqueta no obliga a tocar el resto del código.
- `EstadoCreacionPdf`: `ESPERANDO`, `CREANDO` o `LISTO`. Decide si se ve la capa de espera de Crear PDF y qué dice.
- `PaginaEscaneada`: archivo JPEG + `ancho` y `alto` (el PDF los necesita para declarar la imagen) + `enEscalaDeGrises` (si el JPEG tiene 1 canal) + `miniatura`.
- `AvanceImportacion(actual, total)`: en qué foto importada va el recorte ("Foto 2 de 3"); `quedanMas` dice si falta alguna.
- `CarpetaPdf`: nombre de la carpeta, cuántos PDF tiene, su fecha de modificación y su `color`.
- `ColorCarpeta`: `enum class` con los 7 colores que se pueden elegir (`AZUL`, `TURQUESA`, `VERDE`, `MORADO`, `NARANJA`, `ROJO`, `GRIS`), cada uno con su `etiqueta`. Aquí solo está el nombre del color; los tonos de verdad (los `Color` de Compose) están en `Tarjetas.kt`, porque la capa de datos no debe depender de la interfaz.
- `DocumentoPdf`: archivo + nombre, fecha y tamaño **leídos una vez** al listar (si se leyeran del disco en cada redibujo de Compose, la lista sería lenta).
- `PortadaPdf`: la miniatura de la primera página (`imagen`) y el número de páginas (`paginas`) de un PDF.

**`Carpetas.kt`** — rutas privadas (no necesitan permisos ni las ven otras apps):

| Carpeta | Contenido |
|---|---|
| `cache/capturas` | Fotos recién tomadas o importadas; se borran al procesarlas, al omitirlas o al cancelar. |
| `files/sesion` | Páginas ya procesadas del documento en curso. |
| `files/pdfs` | PDFs terminados (la única carpeta compartible). Las carpetas del usuario son subcarpetas de esta: `files/pdfs/Cédulas/cédula majo.pdf`. |
| `cache/portadas` | Miniaturas de los PDFs para las tarjetas de Inicio (ver `PortadasPdf.kt`). Si Android vacía la caché por falta de espacio, se vuelven a dibujar. |

**`ImportadorFotos.kt`** — trae una foto de la galería a la carpeta privada:
- El selector de fotos entrega una `Uri` (una dirección `content://`, no un archivo). `contentResolver.openInputStream(uri)` la abre para leerla; con eso basta y **no se necesita ningún permiso**.
- **JPEG de hasta 16 MP:** se copia **byte por byte**. No pierde calidad y conserva su EXIF, así que el giro se respeta igual que con la cámara.
- **Todo lo demás** (HEIC de algunos Samsung, PNG, WebP, o fotos de más de 16 MP como las de 50 o 108 MP) se decodifica, se endereza y se guarda como JPEG de calidad 95:
  - Android 9 en adelante: `ImageDecoder`, que lee HEIC y **aplica solo** el giro del EXIF. `setTargetSampleSize` lo reduce al decodificar.
  - Android 7 y 8: `BitmapFactory` con `inSampleSize` y el giro del EXIF aplicado a mano con una `Matrix` (en esas versiones no hay fotos HEIC).
  - `muestreoPara(ancho, alto, 16 MP)` busca la reducción más chica (1, 2, 4…) que deja la foto en 16 MP o menos. Una de 50 MP queda en ~12,5 MP y una de 108 MP en ~6,8 MP. Así ningún celular, ni siquiera el Moto g22, se queda sin memoria al enderezar la página.
  - Si la imagen tiene transparencia (una captura PNG, por ejemplo), se pinta sobre **blanco**: en JPEG lo transparente saldría negro.
- Si una foto no se puede leer, se omite y se avisa cuántas fallaron.

**`OrganizadorCarpetas.kt`** — todo lo que toca carpetas y PDFs en el disco. Solo usa `java.io.File`, nada de Android: recibe la carpeta raíz (`files/pdfs`) en el constructor. Por eso se puede probar en la PC con carpetas temporales (ver 5.9).
- `listar(carpeta)`: PDFs de una carpeta (`null` = Inicio), del más nuevo al más viejo. `listarTodos()`: los de Inicio y los de todas las carpetas.
- `listarCarpetas()`: las subcarpetas con cuántos PDF tiene cada una, en **orden alfabético** con `Collator`. `Collator` compara como un diccionario: "Álgebra" queda antes que "biología" y esta antes que "Cálculo", sin fijarse en tildes ni mayúsculas. Un orden simple de `String` pondría primero las mayúsculas y al final las letras con tilde.
- `crearCarpeta(nombre)`: limpia el nombre con `limpiarNombre` (si queda vacío, "Carpeta") y no deja crear una que ya exista, **sin importar mayúsculas** ("cédulas" choca con "Cédulas"). Así tampoco chocan en Descargas, donde Android no distingue mayúsculas. Si algo falla, lanza `IOException` con un mensaje listo para mostrar.
- `renombrarCarpeta(actual, nombre)`: lo mismo, permitiendo cambiar solo las mayúsculas de la misma carpeta ("tareas" → "Tareas").
  - Ese caso se hace en **dos pasos**, pasando por un nombre intermedio (`.tareas.renombrando`). En un disco que no distingue mayúsculas (como el de Windows, donde corren las pruebas), renombrar directo de "tareas" a "Tareas" no hace nada. La prueba lo detectó. Si el segundo paso falla, se devuelve el nombre original.
- `borrarCarpeta(nombre)`: `deleteRecursively()` borra la carpeta con todo lo que tiene.
- `cambiarColor(nombre, color)`: guarda el color en un archivo oculto **dentro de la carpeta**, `.color`, con el nombre del color (`VERDE`). `colorDe` lo lee al listar; si no existe o trae algo desconocido, la carpeta es `AZUL`.
  - **Por qué dentro de la carpeta y no en una lista aparte:** al renombrarla, el archivo se va con ella; al borrarla, se borra con ella; y al pasar los datos a un celular nuevo, viaja junto con los PDF. Una lista aparte habría que mantenerla al día en cada una de esas operaciones.
  - No cuenta como PDF (solo se cuentan los `.pdf`) y nunca se comparte.
  - Escribir un archivo dentro de una carpeta cambia su fecha de modificación, y la tarjeta mostraría la fecha de hoy. Por eso se guarda la fecha antes y se devuelve con `setLastModified`.
- `subcarpetas()` ignora las carpetas que empiezan con punto (como la intermedia de un renombrado que se cortó a la mitad). `limpiarNombre` nunca deja un nombre con punto al inicio, así que las del usuario siempre aparecen.
- `mover(documento, carpeta)`: `renameTo` a la otra carpeta (`null` = Inicio). Como es el mismo disco, no se copia nada: es instantáneo y el archivo conserva su fecha. Si en el destino ya hay un PDF con ese nombre, usa `archivoSinRepetir` (` (2)`, ` (3)`…).
- `archivoParaNuevoPdf(nombre, carpeta)`: dónde guardar un PDF recién creado. Si la carpeta ya no existe, lo guarda en Inicio en vez de fallar.
- `carpetaDelArchivo(archivo)`: en qué carpeta está un PDF (`null` si está en Inicio).
- `limpiarNombre` (en el `companion object`, se usa para PDFs y carpetas):
  1. Quita los caracteres de control (`\p{Cc}`: saltos de línea, el carácter nulo) y los invisibles de formato (`\p{Cf}`), como el que invierte la dirección del texto (U+202E). Con ese carácter, "Notas‮fdp.exe" se **vería** como "Notasexe.pdf": un truco conocido para disfrazar archivos.
  2. Cambia `\ / : * ? " < > |` por `_`. La `/` es la más importante: sin esto, un nombre como `../algo` podría guardar el archivo (o crear la carpeta) fuera de la carpeta de PDFs.
  3. Quita espacios y puntos al inicio: un archivo que empieza con punto queda **oculto** en muchos exploradores de archivos.
  4. Recorta a 80 caracteres (`LARGO_MAXIMO_NOMBRE`, que también limita el campo de texto del diálogo) y usa el nombre por defecto si queda vacío: "Documento" para PDFs y "Carpeta" para carpetas (`porDefecto`).

**`RepositorioDocumentos.kt`** — lo que usan los ViewModels. Las operaciones de carpetas y PDFs pasan directo a `OrganizadorCarpetas` (que se crea con `by lazy` la primera vez que se usa). Aquí queda lo que necesita Android:
- `uriCompartible(doc)`: URI `content://` del FileProvider. `urisDeCarpeta(carpeta)`: las de todos los PDF de una carpeta, para compartirlos juntos.
- `guardarEnDescargas(doc)`: copia a `Download/EscanerPDF`, o a `Download/EscanerPDF/<carpeta>` si el PDF está en una carpeta (`listOfNotNull` arma la ruta y deja afuera la carpeta cuando es `null`):
  - **Android 10+** (`guardarConMediaStore`, marcada con `@RequiresApi(Q)` porque `MediaStore.Downloads` no existe antes): se inserta un registro en MediaStore con `RELATIVE_PATH = Download/EscanerPDF/...` e `IS_PENDING = 1` (oculto mientras se escribe), se copian los bytes y se pone `IS_PENDING = 0`. Si falla, se borra el registro. MediaStore crea la subcarpeta solo.
  - **Android 9 o menos** (`guardarConArchivoDirecto`): crea la carpeta pública con `mkdirs`, copia y llama a `MediaScannerConnection.scanFile` para que aparezca enseguida en las apps de archivos.

**`PortadasPdf.kt`** — la miniatura de cada tarjeta de Inicio, con el número de páginas. Se busca en tres lugares, del más rápido al más lento:
1. **En memoria** (`LruCache`): instantáneo.
2. **En disco** (`cache/portadas`): un archivo de unos 10 KB que se lee en pocos milisegundos.
3. **Dibujarla desde el PDF** con `PdfRenderer`: lo más lento, porque tiene que descomprimir la foto completa de la página (en un PDF de 3,5 MB, una foto de 12 MP) solo para sacar una imagen de 150 px. Por eso se hace **una sola vez por PDF**, y el resultado se guarda en disco y en memoria.

- **Al crear un PDF** (`guardar`), la portada ya existe: es la miniatura de la primera página que se ve en Revisión, reducida a 240 px de ancho como máximo (`ANCHO_GUARDADO`). Se guarda de una vez, así el PDF nuevo nunca pasa por el paso 3.
- **Al abrir Inicio o una carpeta** (`preparar(carpeta, todos, visibles)`, desde `InicioViewModel.refrescar`, en el hilo de E/S):
  - borra de `cache/portadas` las miniaturas de PDFs que ya no existen (borrados o cambiados). Revisa **todos** los PDF (`todos`, de Inicio y de todas las carpetas): si solo mirara los que se están mostrando, borraría las miniaturas de los PDF que están en otras carpetas;
  - lee del disco las de los primeros 12 PDFs que se van a mostrar (`visibles`) (`PRECARGADAS`, más de los que caben en la pantalla) y las deja en memoria **antes** de mostrar la lista. Así las tarjetas aparecen con su miniatura desde el primer cuadro. En el emulador, leer 5 miniaturas tardó 31 ms.
- **El archivo en disco** guarda el número de páginas y la imagen juntos: `DataOutputStream.writeInt(paginas)` y después la imagen en JPEG de calidad 85 (`compress`). Al leerlo, `DataInputStream.readInt()` y `BitmapFactory.decodeStream()` en el mismo orden.
  - Se escribe primero en un archivo `.tmp` y luego se renombra (`renameTo`). Renombrar es instantáneo: si la app se cierra a mitad de la escritura, queda un `.tmp` incompleto (que `preparar` borra) y nunca una miniatura cortada a la mitad.
  - El nombre del archivo lleva el nombre del PDF, su fecha de modificación y su tamaño (`Recibo_1798305647073_101129.portada`). Si el PDF cambiara, el nombre ya no coincide y se dibuja otra vez.
- **`LruCache`** es un mapa con tope: aquí 16 MB. Si se llena, saca la miniatura que lleva más tiempo sin usarse. `sizeOf` le dice cuánto pesa cada una (`imagen.byteCount`).
  - `PortadasPdf` es un `object` y no vive en `InicioViewModel`, porque ese ViewModel se crea de nuevo cada vez que se vuelve a Inicio después de crear un PDF (`popUpTo(inicio) { inclusive = true }`), y se perdería lo guardado.
- **Dibujar** (`dibujar`):
  1. `PdfRenderer` viene con Android (desde la API 21) y dibuja una página de un PDF sobre un `Bitmap`. No hace falta ninguna librería nueva; PdfBox sirve para **crear** PDFs, no para dibujarlos.
  2. Abre el archivo con `ParcelFileDescriptor.open(..., MODE_READ_ONLY)`, abre solo la primera página (`openPage(0)`) y lee `pageCount`, que da el número de páginas sin dibujar las demás.
  3. Crea un `Bitmap` del tamaño justo para **cubrir** el recuadro de la miniatura (`max(ancho / anchoPagina, alto / altoPagina)`), no del tamaño de la página.
  4. Lo pinta de **blanco** (`eraseColor`) antes de dibujar: `PdfRenderer` deja transparente lo que no tiene contenido, y se vería el azul de la tarjeta a través de la hoja.
  - Los tres (`ParcelFileDescriptor`, `PdfRenderer` y la página) se cierran con `use { }`, aunque algo falle.
  - **Si el PDF está dañado o tiene contraseña**, atrapa el error y devuelve `null`: la tarjeta muestra el ícono de PDF y no dice cuántas páginas tiene. No se guarda nada en disco.
- `guardada` solo mira la memoria; `leer` sigue los tres pasos.

### 5.4 `procesamiento/`

**`OpenCv.kt`** — `OpenCVLoader.initLocal()` carga `libopencv_java4.so`. Con `by lazy` se ejecuta una sola vez, la primera vez que se usa, y es seguro entre hilos.

**`CargadorImagen.kt`**
- `rotacionExif(archivo)`: 0, 90, 180 o 270 grados, leídos del EXIF con `ExifInterface`.
- `cargarReducida(archivo, ladoMaximo)`:
  1. Lee solo el tamaño (`inJustDecodeBounds = true`), sin cargar píxeles.
  2. Calcula `inSampleSize` (potencia de 2): con 2 se carga 1 de cada 2 píxeles por lado, o sea 4 veces menos memoria. Una foto de 12 MP completa ocupa ~48 MB como Bitmap.
  3. Gira según el EXIF con `girar`.
- `cargarHasta(archivo, ladoTope)`: igual, pero el lado mayor queda **como máximo** en `ladoTope`. Filtros la usa con 4096: una página de la cámara (~2400x3300) se carga completa, para que el zoom muestre los píxeles reales. 4096 es el tamaño de imagen que cualquier celular puede dibujar de una vez; una más grande se carga a la mitad.
- Las dos comparten `cargar(archivo, muestreoPara)`: lo único que cambia es cómo se elige `inSampleSize`, y eso se pasa como una lambda.
- `girar(bitmap, grados)`: devuelve una copia girada con una `Matrix` (o el mismo Bitmap si son 0 grados). La usa también el botón Rotar. **No** recicla el original: en Rotar, Compose todavía puede estar dibujándolo, y reciclarlo haría fallar la app. `cargarReducida` sí recicla el suyo, porque nadie más lo tiene.

**`DetectorBordes.kt`** — busca la hoja en una copia de **600 px** (`Utils.bitmapToMat` → `Mat` RGBA → `resize` con `INTER_AREA`, el mejor método para reducir). Prueba dos métodos, en orden:

**Método 1, `buscarPorContornos`** (el original; funciona cuando los cuatro bordes se ven completos):
1. Gris → `GaussianBlur 5x5` (quita ruido y textura del papel) → `Canny(50, 150)` (bordes) → `dilate 3x3` (une líneas cortadas).
2. `findContours` (todos los contornos).
3. De los **10 más grandes**, `approxPolyDP` con tolerancia del 2% del perímetro. Se acepta el primero que quede con **4 vértices**, sea **convexo** y ocupe **al menos el 15%** de la foto.

**Método 2, `buscarPorRegion`** (se agregó después de probar con un OPPO A60: papel reciclado sobre una tela rosada y una hoja que se salía de la foto). El método 1 falla cuando un borde casi no se ve o cuando la hoja toca el marco de la foto, porque el contorno queda abierto.
1. `calcularBordes`: `Canny(20, 60)` (más sensible) sobre el gris **y** sobre el "croma", que mide qué tan lejos del gris neutro está cada color (canales a y b del espacio Lab). Así aparece el borde entre un papel beige y una tela rosada aunque tengan el mismo brillo.
2. `soloBordesLargos`: con `connectedComponentsWithStats` se descartan los bordes cortos, como las letras, y quedan las líneas largas (≥15% del lado menor): bordes de la hoja, de la mesa, etc.
3. Esas líneas, engrosadas, funcionan como **paredes**. `connectedComponents` encuentra las zonas que quedan encerradas, y se elige la que más ocupa el **centro** de la foto (la hoja casi siempre está ahí). Después, una **apertura** de 15 px (`MORPH_OPEN`, `LADO_APERTURA`) corta las uniones delgadas por donde la zona se "escapa" hacia el fondo, por ejemplo hacia una curva clara de la tela.
4. `findContours` de esa zona → `convexHull` → `approxPolyDP`, subiendo la tolerancia de a poco hasta que queden 4 puntos (`aproximarConCasco`).
5. `ajustarLados`: la aproximación traza cuerdas que quedan unos píxeles por dentro del borde real. Por eso cada punto del contorno se asigna al lado más cercano, se ajusta una **recta** a cada lado (`fitLine` con `DIST_HUBER`, que ignora puntos raros) y las esquinas son los **cruces** de rectas vecinas.
6. `esValido`: el área debe estar entre el 15% y el 98%, la figura debe ser convexa, los ángulos razonables (`cosenoMaximo` ≤ 0,6) y debe tener **soporte**: al menos el 60% del perímetro tiene que caer sobre bordes reales (los tramos pegados al marco de la foto no cuentan). Así no se acepta un cuadrilátero inventado.

Si ninguno sirve, `buscar(imagen)` devuelve `null` y `detectar(imagen)` usa `esquinasPorDefecto()` (rectángulo con 5% de margen). El recorte usa `detectar`, que siempre entrega 4 esquinas.

**Área de un contorno (`areaPoligono`):** para elegir el contorno más grande se calcula su área a mano con la **fórmula del cordón de zapato**: se suma `x × y_siguiente − x_siguiente × y` en cada vértice y la mitad del valor absoluto es el área. Antes se usaba `Imgproc.contourArea`, pero en el emulador daba un área equivocada con contornos de puntos enteros (5698 en vez de 24651 en una de las pruebas), y no se sabe si también pasa en algunos celulares. Donde `contourArea` acertaba, el resultado es el mismo; donde fallaba, ahora se elige bien. Con la cita de prueba, las esquinas quedaron más cerca de las reales. Al final, `ordenarEsquinas` ordena por ángulo alrededor del centro (sentido horario) y rota la lista para que empiece en el punto con menor `x + y` (arriba a la izquierda). Así funciona aunque la hoja esté girada (lo prueba `LogicaPuraTest`).

**`DetectorHojaClara.kt`** — la búsqueda rápida de la hoja, pensada para la cámara en vivo. Nació porque `DetectorBordes` en vivo era lento y se equivocaba: uno de sus métodos parte del **centro** de la imagen (pensado para una foto ya tomada, con la hoja al medio). Con la hoja abajo, en el OPPO no la encontraba o marcaba la alfombrilla del mouse. La idea: **la hoja suele ser la mancha clara y rectangular más grande de la imagen**.
1. Reduce la imagen a 320 px (`LADO_EN_VIVO`) y la pasa a gris con un desenfoque suave.
2. **Otsu** (`THRESH_OTSU`): elige solo el umbral que mejor separa lo claro de lo oscuro y deja una máscara blanca y negra.
3. **Cierre** (`MORPH_CLOSE`, 9x9) rellena las letras dentro de la hoja; **apertura** (`MORPH_OPEN`, 9x9) corta uniones finas, como una raya de la alfombrilla pegada a la hoja.
4. Se le agrega un marco negro de 1 píxel (`copyMakeBorder`) antes de `findContours`, para que una hoja cortada por el borde de la imagen tenga su contorno completo. `Point(-1.0, -1.0)` devuelve las coordenadas a su lugar.
5. De las 3 manchas más grandes, la primera que **parezca una hoja**:
   - ocupa entre el 8% y el 97% de la imagen;
   - `aproximarConCasco` (de `DetectorBordes`) la reduce a 4 esquinas;
   - la mancha llena al menos el 85% de ese cuadrilátero (`LLENADO_MINIMO`): un círculo o una mancha irregular no pasa;
   - ángulos razonables (`cosenoMaximo` ≤ 0,7);
   - toca **como mucho 2 bordes** de la imagen. Un cielo o una pared que llena el fondo toca 3 o 4 y se descarta; una hoja cortada por un lado o una esquina sí vale.
- Tarda unos 3 ms en la PC; con las capturas del OPPO encontró la hoja en todas, incluidas las que el detector anterior no veía o confundía.
- **Límite:** una hoja blanca sobre una mesa blanca no se distingue por brillo; ahí el área no aparece (el recorte igual usa el detector de siempre).
- `detectarParaRecorte(imagen)`: se usa solo si el área azul se veía al tomar la foto. Busca la hoja con los dos detectores sobre la foto real (este a 640 px, para más precisión) y `elegirParaRecorte` decide:
  - si los dos encuentran casi lo mismo (esquinas a menos del 3%), usa el de `DetectorBordes`, que ajusta rectas a los lados y es un poco más preciso;
  - si no coinciden, usa la hoja clara, que es lo que el usuario vio en azul;
  - si la hoja clara no aparece, queda como siempre.
- Las fotos importadas y las tomadas sin área azul siguen usando solo `DetectorBordes.detectar`, igual que antes.
- `impar()`: los tamaños de los núcleos se agrandan en proporción a la imagen y siempre quedan impares, como pide OpenCV.

**`SeguimientoHoja.kt`** — recibe cada detección en vivo (4 esquinas o `null`) y decide qué mostrar, para que el área azul no tiemble ni aparezca por un error suelto:
- **Aparecer:** con la **primera** detección. Al principio se pedían dos detecciones seguidas parecidas, pero en el OPPO el área tardaba mucho: mientras uno acerca el celular, cada cuadro es distinto del anterior y no aparecía hasta quedar casi quieto. `DetectorBordes` ya descarta lo que no parece una hoja (área, ángulos y bordes reales), así que un error suelto es raro.
- **Seguir:** si la nueva detección está cerca de lo que se muestra, el área avanza **la mitad** del camino (`PESO_NUEVA = 0.5`). Así el temblor de la mano se suaviza.
- **Saltar:** si la hoja se movió mucho (alguna esquina más del 10% de la imagen, `SALTO_MAXIMO`), se espera a una segunda detección en el lugar nuevo y ahí salta. Así un cuadrilátero suelto lejos, por ejemplo un mueble, no se roba el área.
- **Ocultar:** después de **3 fallos seguidos** (`FALLOS_PARA_OCULTAR`, unos ¾ de segundo). Un solo cuadro sin hoja no la hace parpadear.
- Es una `class` (no un `object`) porque guarda estado: lo último mostrado, la última detección y cuántos fallos van. La pantalla crea una con `remember { SeguimientoHoja() }`. Es Kotlin puro, así que se prueba con JUnit.

**`GeometriaRecorte.kt`** — las cuentas de la pantalla de recorte. Es Kotlin puro (sin Android ni Compose), así se prueba con JUnit en la PC:
- `SIN_RECORTE`: las 4 puntas de la foto, (0,0), (1,0), (1,1) y (0,1).
- `puntoMedio(esquinas, lado)`: la mitad del lado. El lado 0 va de la esquina 0 a la 1 (arriba), el 1 de la 1 a la 2 (derecha), el 2 de la 2 a la 3 (abajo) y el 3 de la 3 a la 0 (izquierda).
- `moverLado(esquinas, lado, dx, dy, ancho, alto)`: mueve las dos esquinas de ese lado **lo mismo**, así el lado avanza paralelo a sí mismo.
  - Solo cuenta la parte del movimiento que va **de frente al lado** (la *normal*): con el lado de arriba, el dedo puede ir en diagonal y el lado igual sube o baja derecho, sin resbalar hacia los costados. Es el producto punto entre el movimiento del dedo y la normal.
  - Las cuentas se hacen en **píxeles** (`ancho`, `alto`) y no en 0..1: si la foto no es cuadrada, una dirección "perpendicular" en 0..1 no lo sería en la pantalla.
  - Si una de las dos esquinas llega al borde de la foto, el lado se detiene completo (se calcula cuánto puede avanzar cada esquina antes de salirse y se usa el menor). Así no se tuerce contra el borde.
- `girar(esquinas, horario)`: al girar la foto 90° a la derecha, un punto (x, y) pasa a (1 − y, x); a la izquierda, a (y, 1 − x). Además la lista se corre un lugar, porque la esquina que estaba abajo a la izquierda ahora queda arriba a la izquierda. Así la esquina 0 sigue siendo la de arriba a la izquierda, como espera `ProcesadorPagina`.

Con 8 fotos reales, el método 1 encontraba la hoja en 1. Con el método 2 también se encuentran la firma y la lista de las fotos de prueba y las dos firmas tomadas con el OPPO. Las 3 hojas sobre la tabla de apoyo, que se salen de la foto por arriba y por los lados, siguen con el rectángulo por defecto, igual que antes.

`Mat` vive en **memoria nativa** (C++), fuera del recolector de basura de Java; por eso cada `Mat` se libera con `release()` en un `finally`.

**`Iluminacion.kt`** — los dos primeros pasos de Fax, que también usa Mejorado. Se separaron en su propio archivo para no repetir código; hacen exactamente lo mismo que antes:
- `estimarFondo(gris)`: el "papel vacío" de la página (paso 1 de abajo).
- `normalizar(gris, fondo, normalizada)`: divide por ese fondo (paso 2).

**`BlancoYNegro.kt`** (filtro **Fax**) — convierte la página (en gris) a blanco y negro puro. Se ajustó con fotos reales del Moto g22 (papel blanco) y del OPPO A60 (papel reciclado, sombras y luz de noche):

0. **`agrandarSiEsPequena`:** si el lado mayor de la página mide menos de 2000 px (`LADO_MINIMO`), primero se agranda con `resize` e `INTER_CUBIC` hasta llegar a 2000. Pasa con las **imágenes importadas pequeñas**, como un JPG de WhatsApp o una captura de pantalla.
   - **Por qué:** en una imagen chica, una letra pequeña mide unos pocos píxeles; sus huecos (el centro de la "e" o la "a") miden 1 píxel y son grises. Al pasar a blanco y negro, cada píxel queda **todo** negro o **todo** blanco: los huecos se rellenaban y las letras salían empastadas y gruesas, con los bordes en escalones. La interpolación cúbica reparte cada píxel en varios, con un degradado suave en los bordes, y el corte en blanco y negro se hace sobre ese degradado.
   - **Resultado** con una cita médica de 440x600 px: antes, las etiquetas pequeñas eran manchas ilegibles; ahora se leen y los bordes salen lisos. Las letras quedan algo más gruesas que en el original, igual que en las fotos de la cámara.
   - Las fotos de la cámara (4000x3000) y su vista previa (2000x1500) ya pasan de 2000, así que **no cambian**. Se comprobó: el documento de prueba de 2600x3600 sale idéntico, píxel por píxel.
   - Si se agranda, `aplicar` devuelve la página agrandada (más grande que la que recibió). En el `finally` se libera la copia agrandada solo si es otra (`gris !== original`; `!==` compara si son el **mismo objeto**, como `!=` entre objetos en Java).
1. **`Iluminacion.estimarFondo`:** reduce la página a 256 px y aplica un **cierre morfológico 9x9** (`MORPH_CLOSE`, que es `dilate` y luego `erode`). El texto desaparece porque es más delgado que 9 px, pero el borde de una sombra queda en su sitio. Después aplica un `GaussianBlur` suave (σ=3). Además, el fondo nunca baja del 25% del brillo máximo (`PISO_FONDO`), para que una zona muy oscura, como la mesa o un gancho metálico, no se "aclare" hasta parecer papel.
2. **`Iluminacion.normalizar`:** `Core.divide(gris, fondo, 255)` divide cada píxel por su fondo, así el papel queda en ~255 en toda la hoja aunque tenga sombras.
3. **`GaussianBlur 3x3`:** suaviza un poco la textura del papel.
4. **`calcularCorteLocal`** (a media resolución, para que sea rápido):
   - `erode` → la tinta más oscura alrededor de cada punto (`minimo`).
   - `dilate` → el papel más claro alrededor (`maximo`).
   - **corte** = 70% del camino entre la tinta y el papel (`FRACCION_BORDE`).
   - **contraste** = `maximo - minimo`.
5. **`calcularUmbral`:** decide cuánto contraste se exige en cada zona.
   - Divide la página en bloques de ~1/40 del lado.
   - En cada bloque mide la **desviación estándar del brillo del papel**, sin contar lo que está cerca de tinta (`CONTRASTE_TINTA` = 60). Se calcula con sumas: `resize` con `INTER_AREA` promedia, y con el promedio de x y el de x² sale la varianza.
   - `ruidoPorBloque` divide ese valor por la **ganancia** (cuánto se aclaró el bloque al normalizar) y luego la vuelve a aplicar. Así una zona en sombra, que al aclararse multiplicó su grano, exige más contraste. Los bloques sin papel visible, como los párrafos densos, usan la mediana de los demás.
   - **umbral** = el mayor entre 20 (`CONTRASTE_MINIMO`) y 6 × ruido (`VECES_RUIDO`).
   - `ruidoPorBloque` también devuelve el **ruido de la página**: la mediana del ruido de todos los bloques con papel visible (se usa en el paso 9).
6. Un píxel es **texto** si es más oscuro que su corte **y** el contraste de la zona supera su umbral.
7. Un píxel es **zona oscura** si está por debajo del 70% del brillo del papel (`UMBRAL_OSCUROS`). Rellena barras, logos y grises medios.
8. Negro = texto **o** zona oscura.
9. **`conservarConNucleo`:** cada mancha negra (un grupo de píxeles conectados) se conserva solo si tiene un **núcleo oscuro**, es decir, al menos un píxel más oscuro que el papel en `max(20, 24 × ruido de la página)` niveles (`VECES_RUIDO_NUCLEO`). Si no lo tiene, se borra **completa**.
   - `findContours` (`RETR_LIST`) busca **todos** los núcleos, y desde un punto de cada uno se lanza un `floodFill` con `FLOODFILL_MASK_ONLY`: el relleno pinta en una máscara toda la mancha que está conectada a ese núcleo. Lo pintado es lo que se conserva. Si el punto ya está pintado (porque su mancha ya se rellenó desde otro núcleo), se salta.
   - **Por qué `RETR_LIST` y no `RETR_EXTERNAL`:** `RETR_EXTERNAL` solo devuelve los contornos **de afuera**. Lo que está **dentro de un recuadro cerrado** (las celdas de un formulario) queda "adentro" del contorno del recuadro y no se devolvía: esas letras se quedaban sin núcleo y se borraban, aunque fueran negras. `RETR_LIST` devuelve todos los contornos, sin importar si uno está dentro de otro.
   - Como se decide por mancha completa, las letras no se adelgazan: la parte tenue de un trazo se conserva porque está pegada a su parte oscura.
   - Los núcleos que caen en el **1% junto al filo** de la página no cuentan (`DIVISOR_MARGEN_NUCLEO`; se borran dibujando un `rectangle` negro grueso sobre el borde). Cuando el recorte alcanza a tomar unos píxeles de la mesa, esa franja oscura no "salva" el grano del papel que tiene pegado. Lo que entra más en la hoja, como un texto cortado por el borde o una barra, conserva su núcleo.
10. Al final, `medianBlur 3x3` quita puntos sueltos.

**¿Por qué un corte local y no un umbral fijo?** Cada letra se corta a la misma fracción entre *su* tinta y *su* papel. Una letra negra (tinta ~20% del brillo del papel) y un título gris claro (tinta ~70%) quedan los dos con su grosor real. Con un umbral único había que elegir: o el título gris se borraba, o el texto negro salía grueso.

**¿Por qué un umbral que depende del ruido?** En papel blanco con buena luz el ruido es bajo y el umbral queda en 20, como antes, así que el título gris claro se conserva. En papel reciclado (fibras y manchas) o en una sombra, las manchas tienen contraste de 20 a 30 y se volvían puntos negros por toda la hoja. Ahí el ruido medido es alto y el umbral sube a 40-60, mientras la tinta (contraste de 130 o más) pasa sin problema.

**¿Por qué además el núcleo oscuro?** En las fotos reales del OPPO las motas que quedaban son poros y fibras del papel, casi invisibles en la foto: le quitan al papel solo 30-50 niveles de brillo. Lo más tenue del título de Bancolombia ("PROTOC") le quita lo mismo, así que ninguna oscuridad fija separa los dos casos. Lo que sí los separa es el grano del papel donde están:
- Papel blanco liso: ruido de la página ~1,3, así que se exigen 31 niveles. El título gris se conserva.
- Papel kraft: ruido ~4-5, así que se exigen 100-125 niveles. Las motas desaparecen y la tinta (150 niveles o más) pasa.

Se usa el ruido de **toda la página** y no el de cada zona porque, cerca de la escritura, el ruido medido por bloque sube y se borraban palabras enteras.

Historia de los ajustes (probados siempre con las mismas fotos reales):

| Versión | Resultado |
|---|---|
| `adaptiveThreshold` gaussiano, C=15 | Texto bien, pero el título gris claro se borraba, las barras grises salían huecas (solo el borde) y tardaba **16,4 s por página** en el Moto g22 (vecindario de 113x113 px). |
| `adaptiveThreshold` por promedio, C=10 | 0,9 s por página, título completo y barras rellenas, pero **todo el texto salía grueso**: los bordes suaves de las letras también se volvían negros. |
| Corte local al 70% | Grosor normal, título completo, barras rellenas y velocidad similar. Pero en el OPPO, con papel reciclado y de noche, la hoja se llenaba de puntos negros. |
| Corte al 50% | Demasiado fino: se cortaban letras como la "y". |
| Contraste mínimo fijo 30-40 | Se volvía a borrar parte del título. |
| Fondo con `dilate` y desenfoque grande (σ=12) | Una sombra con borde marcado, como la del celular, quedaba como franja gris llena de puntos. Se reemplazó por el cierre morfológico. |
| **Umbral según el ruido, 6 veces (se mantiene)** | Papel reciclado y sombras limpios. En papel blanco, el mismo grosor que antes (negro del texto 10,53% contra 10,60%) y el título se conserva. |
| Umbral 8 veces el ruido | Se borraba parte del título gris. |
| Exigir bordes nítidos | Borraba "PROTOC", lo más tenue del título, y el ruido de las sombras también tiene bordes nítidos. Descartado. |
| Borrar manchas pequeñas por tamaño | Borraba los puntos de las íes y los puntos finales. Descartado. |
| Suavizar más antes del corte | Engrosaba el texto ~12%. Descartado. |
| Apagar el realce de bordes de la cámara (`EDGE_MODE_OFF` con Camera2) | El OPPO lo aceptó, pero las manchas casi no cambiaron (2.038 → 2.167): son textura real del papel. Descartado. |
| Exigir oscuridad mínima píxel por píxel | Adelgazaba las letras de las hojas ya aprobadas. Descartado. |
| Borrar manchas pequeñas, claras y de borde suave | Las manchas del OPPO bajaban un 60%, pero seguían viéndose y costaba 0,6–1,3 s por página. Reemplazado por el núcleo oscuro. |
| Núcleo oscuro fijo (60% del brillo del papel) | Limpiaba el kraft, pero borraba **todo** el título gris de Bancolombia y algunos puntos de las íes. Descartado. |
| Núcleo oscuro según el ruido de cada zona | Cerca de la escritura el ruido medido sube y se borraban palabras enteras de la lista. Descartado. |
| Margen sin núcleos del 2% del lado | Borraba partes reales junto al borde de las hojas de Bancolombia. Se dejó en 1%. |
| **Núcleo oscuro según el ruido de la página, sin núcleos en el 1% del borde (se mantiene)** | Firmas en kraft del OPPO: de 2.038 y 2.167 manchas a 50 y 51 (prácticamente solo la firma y el texto). Hoja blanca del OPPO con sombra abajo: de 1.338 a 23. Hojas de Bancolombia: iguales a la versión anterior, título incluido; solo se van motitas y algunas líneas sueltas del borde (~0,1% de la página). 0,2–0,7 s por página en el OPPO. |
| **Buscar los núcleos con `RETR_LIST` (actual)** | Un registro civil (todo hecho de recuadros) perdía casi todo su texto: con `RETR_EXTERNAL` nada de lo que estaba dentro de un recuadro tenía núcleo. Se reprodujo con un registro civil de prueba y una copia exacta de Fax en Python (0,005% de diferencia con la app). Con `RETR_LIST` vuelven el texto gris y el escrito a máquina. En papel reciclado simulado las manchas quedaron **iguales (116 → 116)**: la regla del núcleo no cambió, solo se arregló el error. Las firmas sobre kraft y las hojas de Bancolombia no tenían recuadros, por eso no se notaba. |

**`Mejorado.kt`** (filtro **Mejorado**) — papel blanco parejo **sin** forzar blanco o negro. Nació porque Fax borró mucho texto de un registro civil:
- **La causa en Fax:** sobre todo un error en el paso 9: todo lo que estaba dentro de un recuadro se borraba (ya corregido, ver `RETR_LIST` arriba). Con un documento de prueba (etiquetas en gris, datos a máquina, sombra y luz amarilla), antes de la corrección Fax dejaba en blanco el 100% de las etiquetas grises y los datos a máquina. Mejorado conservó el 100%.
- Aun corregido, en papel con **mucho grano** Fax exige un núcleo muy oscuro (es lo que quita los poros), y el texto gris claro no lo alcanza. Mejorado no decide blanco o negro, así que no tiene ese problema.
- **Pasos:**
  1. `Iluminacion.estimarFondo` + `Iluminacion.normalizar`: lo mismo que Fax. El papel queda en ~255 aunque tenga sombras o luz amarilla.
  2. **Nitidez** (máscara de enfoque): `resultado = normalizada + 0,6 × (normalizada − desenfocada)`, con `GaussianBlur` de σ = lado mayor / 2500 (σ ≈ 1,5 px en una foto de 12 MP). Los bordes de las letras quedan más definidos.
  3. **Niveles automáticos** con el histograma (`calcHist`):
     - **papel** = el valor que deja la mitad de los píxeles por debajo (la mayoría de una hoja es papel).
     - **ruido** = papel menos el valor del 25%.
     - **punto blanco** = papel − 2,5 × ruido: lo que esté por encima (papel con grano o con sombra suave) queda blanco puro.
     - **punto negro** = el valor del 0,5% más oscuro, como mucho 90: lo más oscuro de la página queda negro.
  4. **Curva** de `Core.LUT` (una tabla de 256 valores): entre los dos puntos aplica `avance^1,8`. Una gamma mayor que 1 oscurece los tonos medios, así el texto gris se ve más firme, pero sin volverse negro de golpe. Por eso los bordes de las letras quedan suaves, como en el filtro "Perfecto" de otras apps.
- **Fotos sin papel** (un teclado, un objeto, un paisaje):
  - **El problema:** con una foto de un teclado, Mejorado salía casi toda en blanco. Los pasos de arriba suponen que casi toda la imagen es papel.
    - El paso 1 toma una zona oscura grande (una tecla negra) como si fuera una sombra sobre papel, y la aclara.
    - En el paso 3, sin papel, la mitad de la imagen no es blanca y el "ruido" sale enorme: el punto blanco quedaba en **−14** con el teclado (y en −170 con una foto de noche). Todo lo que pasaba de ese número salía blanco, o sea, todo.
  - **El arreglo:** `curvaParaPapel` devuelve `null` si el punto blanco da menos de 200 (`BLANCO_MINIMO_PAPEL`). En ese caso, `aplicar` usa la foto **sin** corregir la luz: la misma nitidez y una curva recta (`curvaParaFoto`) que estira el contraste entre el 0,5% más oscuro y el 0,5% más claro. Queda como Escala, pero más nítida y con más contraste.
  - **Los documentos no cambian:** todos los de prueba dan un punto blanco entre 228 y 252, así que siguen el camino de siempre. Se comprobó en el emulador que el registro civil y el papel reciclado salen **idénticos píxel por píxel** a la versión anterior.
  - Si una imagen es pareja (una pared lisa), `curvaParaFoto` igual deja 40 niveles entre el negro y el blanco, para no dividir por cero ni dejarla negra.
- `curvaParaPapel(conteos)` y `curvaParaFoto(conteos)` no usan OpenCV (reciben el histograma y devuelven la tabla), así que se prueban en la PC con JUnit. Las dos usan `percentiles(conteos)`, que devuelve una **función**: se le pasa una fracción (0,5 para la mitad) y responde el valor del histograma.
- **Resultados con el documento de prueba:** papel de 194 a 255 de brillo (de 171 a 255 dentro de la sombra), etiquetas grises a ~140 (se leen), texto negro a ~3. En papel reciclado simulado, el grano queda como puntitos gris muy claro, no negros como en el antiguo B/N.
- **Peso:** ~1 MB por página (JPEG 90, igual que Color y Escala). Fax sigue siendo el más liviano.
- **Velocidad:** en el emulador fue más rápido que Fax; no usa manchas conectadas ni cortes locales, que es lo más costoso de Fax.

**`Filtros.kt`** — `miniaturas(imagen, esquinas)` arma las 4 miniaturas de la tira de la pantalla de filtros:
1. Endereza la foto **reducida** del recorte con `ProcesadorPagina.enderezar` (la misma cuenta que la página final, pero sobre ~2000 px en vez de 12 MP).
2. La reduce a 600 px (`INTER_AREA`) y la pasa a gris.
3. Le aplica cada filtro: Color tal cual, Escala en gris, Fax con `BlancoYNegro.aplicar()` y Mejorado con `Mejorado.aplicar()`, los mismos de la página final.
4. Cada resultado se reduce a 240 px y se convierte a Bitmap.
- `Filtro.entries.associateWith { ... }` arma un `Map<Filtro, Bitmap>`: recorre los 4 filtros y a cada uno le asocia lo que devuelve la lambda.
- `aMiniaturaYLiberar` libera el `Mat` del filtro apenas se convierte, aunque falle (`try`/`finally`).
- Tarda una fracción de segundo; la página grande es lo que más tarda, por eso se arma primero.

**`ProcesadorPagina.kt`**
- Todo se hace con `Mat` (memoria nativa) en vez de Bitmap, para no agotar la memoria de Java con 12 MP.
- `imread(..., IMREAD_COLOR o IMREAD_GRAYSCALE, or IMREAD_IGNORE_ORIENTATION)` + `girar()`: en Escala, Fax y Mejorado se lee directamente en gris (3 veces menos datos que en color); en Color, con sus 3 canales. Luego se gira "a mano" con la misma rotación de la vista previa (`Core.rotate`): la del EXIF más el `giro` que eligió el usuario con Rotar, `(exif + giro) % 360`.
- `enderezar()`:
  - Esquinas × tamaño real → `Point`.
  - Ancho de la página = el mayor entre lado superior e inferior; alto = el mayor entre izquierdo y derecho.
  - Es `internal` (visible en todo el módulo `app`, no solo en este archivo) porque también la usa `Filtros.miniaturas`.
  - `getPerspectiveTransform` (matriz 3x3) + `warpPerspective` con `BORDER_REPLICATE` y la interpolación según el filtro:
    - **Fax:** `INTER_LINEAR`. La cúbica es más lenta y, después de pasar a blanco y negro, la diferencia no se ve.
    - **Color, Escala y Mejorado:** `INTER_CUBIC`. Usa 16 píxeles vecinos en vez de 4 y deja los bordes de las letras más definidos: con fotos reales, el detalle medido (varianza del Laplaciano) sube entre 35% y 80%. Aquí sí se nota, porque la página se guarda tal cual.
- Con Fax, `BlancoYNegro.aplicar()`; con Mejorado, `Mejorado.aplicar()`; con Color y Escala, la página enderezada. Después, `imwrite` con `IMWRITE_JPEG_QUALITY`:
  - **Fax: 95** (`CALIDAD_BLANCO_NEGRO`). Una página en blanco y negro pesa ~0,3 MB aun con calidad alta.
  - **Color, Escala y Mejorado: 90** (`CALIDAD_FOTO`). Con 95 una página pesaba ~1,6 MB; con 90 pesa ~1 MB y la diferencia casi no se ve. Un documento de 10 páginas a color baja de ~16 MB a ~10 MB, más fácil de mandar por WhatsApp.
- Una imagen de 1 canal se guarda como JPEG en gris, que pesa menos. La página conserva la resolución completa de la foto (por ejemplo 2700x3600 px de una hoja que llena el cuadro).

**`GeneradorPdf.kt`**
- Cada página mide el **ancho de un A4** (595,28 puntos; 1 punto = 1/72 de pulgada) y el alto proporcional a la foto: una hoja carta, un recibo o una tarjeta conservan su forma.
- **No se usa `JPEGFactory`**: en PdfBox-Android tiene un `// TODO` y marca todo JPEG como RGB. Las páginas de Escala, Fax y Mejorado son JPEG de 1 canal y deben declararse `DeviceGray`. Por eso se crea `PDImageXObject` directamente con `COSName.DCT_DECODE` y el espacio de color según `enEscalaDeGrises`: `PDDeviceGray` o `PDDeviceRGB`.
- `MemoryUsageSetting.setupMixed(16 MB)` con `cacheDir`: hasta 16 MB en memoria; si el PDF crece más, PdfBox usa archivos temporales.
- Si algo falla se borra el PDF a medio escribir.

### 5.5 `viewmodel/`

**`EscanerViewModel.kt`** — estado del documento en curso. Se crea **fuera del NavHost**, así pertenece a la Activity y Cámara, Recorte y Revisión comparten la misma instancia.

| Propiedad | Qué es |
|---|---|
| `paginas` | `mutableStateListOf`: Compose se entera cuando se agrega o quita una página. |
| `nombreDocumento` | Lo edita el campo de texto de Revisión. |
| `vistaPrevia`, `esquinas` | Estado de la pantalla de recorte (foto reducida, sin filtro, y las 4 esquinas). |
| `sinRecortar` | `true` si las esquinas son las 4 puntas de la foto. No se guarda: se calcula cada vez que se lee (`get() = ...`) a partir de `esquinas`, así que Compose también se entera cuando cambia. |
| `filtro` | Filtro elegido; empieza en **Mejorado** y se conserva entre páginas. |
| `paginaFiltrada` | La página final con el filtro, cargada en grande para la pantalla de filtros. |
| `miniaturasFiltros` | `Map<Filtro, Bitmap>` con las 4 miniaturas de la tira; vacío mientras se calculan. |
| `ocupado` | `true` mientras corre una tarea; la UI desactiva botones y muestra un indicador de carga. |
| `mensajeError` | Se muestra como Toast desde `NavegacionApp`. |
| `pdfRecienCreado` | Para resaltar el PDF en Inicio. |
| `carpetaDestino` | La carpeta donde se guardará el PDF (`null` = Inicio). La pone `nuevoDocumento(carpeta)`, Revisión la muestra ("Se guardará en la carpeta «Cédulas»") y `crearPdf` la usa en `archivoParaNuevoPdf`. |
| `importacion` | `AvanceImportacion` mientras se recortan fotos importadas; `null` con fotos de la cámara. |
| `estadoPdf` | `ESPERANDO`, `CREANDO` o `LISTO`. Vuelve a `ESPERANDO` si falla la creación o al empezar un documento nuevo (`nuevoDocumento`). Se queda en `LISTO` al navegar a Inicio, para que la capa siga visible mientras Revisión se desvanece. |

- Las propiedades usan `by mutableStateOf(...)` con `private set`: las pantallas las leen, pero solo el ViewModel las cambia.
- `ejecutar(mensaje, trabajo)`: lanza una corrutina en `viewModelScope`, marca `ocupado` y convierte errores en `mensajeError`. Deja pasar `CancellationException`, porque la cancelación no es un error, y atrapa `OutOfMemoryError` con un mensaje claro.
- **Importar** (`importarFotos`):
  1. En un hilo de E/S copia todas las fotos con `ImportadorFotos`. Las que fallan se cuentan y se avisa en un Toast.
  2. Guarda las demás en una cola privada (`fotosImportadas`, una `ArrayDeque`).
  3. Llama a `alListo()` (navega al recorte) y carga la primera con `mostrarFoto`.
  - Todo pasa dentro del mismo `ejecutar`, así `ocupado` sigue en `true` hasta que la primera foto está lista y el recorte muestra el indicador de carga, no "La foto ya no está disponible".
- **Filtros:**
  - `prepararFiltros()` (al tocar Siguiente en el recorte) borra lo de la visita anterior y, en un solo `ejecutar`, arma la página con el filtro actual (`mostrarFiltro`) y después las miniaturas.
  - `mostrarFiltro` busca primero en `borradores` (un `Map<Filtro, PaginaEscaneada>`, privado). Si ese filtro no se procesó todavía, llama a `ProcesadorPagina.procesar` y guarda el resultado ahí. Después carga la página en grande con `cargarHasta(..., 4096)`.
  - `elegirFiltro(nuevo)` cambia `filtro` de inmediato (la miniatura se marca al instante) y procesa en el fondo; mientras tanto se sigue viendo la página anterior con el indicador de carga. Si falla, el `finally` devuelve `filtro` al que se está viendo (`filtroMostrado`), así lo marcado y lo que se ve nunca quedan distintos.
  - `volverAlRecorte()` ("atrás" en filtros) borra los borradores, porque al cambiar los puntos o el giro ya no sirven.
- `aceptarPagina(alTerminar, alSiguienteFoto)` toma el borrador del filtro que se está viendo (ya procesado: no hay que esperar otra vez), lo agrega a `paginas` y borra los demás borradores y la foto original. Si queda alguna foto en la cola, la carga con `mostrarFoto` y llama a `alSiguienteFoto()` (volver al recorte); si no, llama a `alTerminar()` (volver a la cámara o ir a Revisión).
- `omitirFoto` borra la foto actual y pasa a la siguiente; si no queda ninguna, vuelve a la cámara.
- `descartarFoto` (Repetir o "atrás" en el recorte) y `cargarFoto` (foto nueva de la cámara) **cancelan** la importación: borran las fotos que esperaban en la cola.
- `mostrarFoto(foto)` es una función `suspend` con lo que antes hacía `cargarFoto` por dentro (reducir y detectar bordes). La usan la cámara, la importación, "Siguiente foto" y Omitir. Al terminar revisa si el usuario ya descartó esa foto; si es así, ignora el resultado.
- `cargarParaVer(pagina)`: función `suspend` que carga la página a ~1500-3000 px para el visor con zoom (en un hilo de E/S).
- `init { ... }`: al crearse el ViewModel (cuando se abre la app) vacía `files/sesion` y `cache/capturas` en un hilo de E/S. Si Android cerró la app a mitad de un escaneo, las fotos de ese documento no quedan olvidadas en el celular.
- `crearPdf` mide el tiempo con `SystemClock.elapsedRealtime()` (un reloj que no cambia si el usuario ajusta la hora) y completa la espera mínima con `delay(...)`. Si el tiempo ya pasó, el número es negativo y `delay` no espera nada.
- `cambiarEsquinas(nuevas)` reemplaza la lista completa. El editor arma siempre una **lista nueva** (`toMutableList().also { ... }` o la que devuelve `moverLado`) en vez de modificar la actual, para que Compose detecte el cambio.
- **Rotar** (`girar(horario)`):
  - En un hilo de fondo gira la foto reducida (`vistaPrevia`). Si mientras tanto cambió la foto (`vistaPrevia !== original`), no hace nada.
  - Gira las esquinas con `GeometriaRecorte.girar` y suma los grados en `giro` (90 a la derecha, 270 a la izquierda, siempre `% 360`). `aceptarPagina` le pasa ese `giro` a `ProcesadorPagina`.
  - Al cargar otra foto, `giro` vuelve a 0.
- **Sin recortar** (`alternarSinRecortar`): guarda las esquinas actuales en `esquinasRecortadas` y pone `SIN_RECORTE`. Al tocar **Recortar** las devuelve (si no hay, usa el rectángulo por defecto). Rotar también gira las guardadas.

**`InicioViewModel.kt`** — `carpetaAbierta` (`null` en Inicio), `carpetas`, `documentos` (los de la carpeta abierta), `mensaje` (Snackbar), `refrescar`, `borrar`, `guardarEnDescargas` (atrapa `IOException` y `SecurityException`) y `uriCompartible`.
- **Carpetas:** `abrirCarpeta`, `cerrarCarpeta`, `crearCarpeta(nombre, documentoParaMover)` (si viene un PDF, lo mueve a la carpeta recién creada), `renombrarCarpeta`, `cambiarColor`, `borrarCarpeta`, `mover(documento, carpeta)` y `urisDeCarpeta`.
  - Todas pasan por `ejecutar { ... }`: corre el trabajo en `Dispatchers.IO`, pone en `mensaje` el texto que devuelve ("Se movió…") o el de la `IOException` si falló ("Ya existe una carpeta llamada…") y vuelve a cargar la lista. El trabajo devuelve `String?`: `cambiarColor` devuelve `null` (sin aviso), porque el cambio ya se ve en la tarjeta.
- `entrar(pdfResaltado)`: la primera vez que se entra, si el PDF recién creado quedó dentro de una carpeta, abre esa carpeta, para que el estudiante vea su PDF nuevo. `iniciado` evita que lo repita al volver de la cámara con "atrás".
- `refrescar` recuerda qué carpeta estaba abierta cuando empezó; si mientras leía los archivos el usuario cambió de carpeta, descarta el resultado (`if (carpeta != carpetaAbierta) return@launch`). Sin esto, una lista lenta podía aparecer en la carpeta equivocada.
- `val (listaCarpetas, listaDocumentos) = withContext(...) { ... carpetas to documentos }`: el bloque devuelve un `Pair` y se desarma en dos variables.
- Para las miniaturas: `refrescar` llama a `PortadasPdf.preparar` antes de publicar la lista; `portadaGuardada` da la que ya está en memoria (o `null`) y `portada` es una función `suspend` que la busca en disco o la dibuja, en `Dispatchers.IO`.

### 5.6 `ui/`

**`navegacion/NavegacionApp.kt`** — `NavHost` con 6 rutas: `bienvenida` (la primera, `startDestination`), `inicio`, `camara`, `recorte`, `filtros` y `revision`. La pila funciona como la de las Activities:

| Acción | Pila resultante |
|---|---|
| Termina la bienvenida | `navigate(inicio) { popUpTo(bienvenida) { inclusive = true } }` → `inicio` (la bienvenida sale de la pila: "atrás" en Inicio cierra la app y no vuelve a la animación) |
| Escanear | `inicio, camara`. Si hay una carpeta abierta, `escaner.nuevoDocumento(carpeta)` la recuerda para guardar ahí el PDF. |
| Tomar foto | `inicio, camara, recorte` |
| Importar | igual: `inicio, camara, recorte`. Se navega **después** de copiar las fotos, desde el `alListo` que recibe `importarFotos`. Mientras se copian, la cámara desactiva sus botones y "atrás" (`importando = escaner.ocupado`). |
| Siguiente (en el recorte) | `escaner.prepararFiltros()` + `navigate(filtros) { launchSingleTop = true }` → `inicio, camara, recorte, filtros` |
| Atrás en Filtros | `escaner.volverAlRecorte()` + `popBackStack()` → `inicio, camara, recorte` (los puntos siguen como estaban) |
| Siguiente foto (fotos importadas) | carga la siguiente y `popBackStack()` → vuelve a `recorte` con la foto nueva |
| Omitir (fotos importadas) | se queda en `recorte` y carga la siguiente foto |
| Repetir | `popBackStack()` → `inicio, camara` |
| Otra página | `popBackStack(camara, inclusive = false)` → `inicio, camara` (saca de la pila el recorte y los filtros) |
| Listo (`irARevision`) | `navigate(revision) { popUpTo(inicio) }` → `inicio, revision` |
| Agregar desde Revisión | `inicio, revision, camara` |
| Atrás en Cámara con páginas | va a Revisión (para no perderlas) |
| Crear PDF | `navigate(inicio) { popUpTo(inicio) { inclusive = true } }` → un `inicio` nuevo que recarga la lista |
| Descartar en Revisión | `popBackStack(inicio)` |

- La pila se guarda si Android recrea la Activity (por ejemplo, al cambiar el modo oscuro): la bienvenida solo se ve al abrir la app de cero.
- Entre pantallas, `NavHost` hace un fundido (*fade*) de 0,7 s por defecto. Por eso la bienvenida pasa a Inicio suavemente sin código extra.
- **Botón Cerrar** (`alCerrarApp`): `finishAndRemoveTask()` cierra la Activity y la quita de las apps recientes; luego `Process.killProcess(Process.myPid())` termina el proceso. Normalmente Android prefiere manejar el cierre él mismo, pero aquí se pidió que la app no quede en segundo plano.

**`bienvenida/PantallaBienvenida.kt`** — lo primero que se ve al abrir la app:
- Fondo `DegradadoAzulado` (`AzulBotonClaro` `#86B7FF` arriba → `AzulBotonOscuro` `#1F4FD8` abajo) y, detrás del logo, un resplandor blanco suave (`ResplandorLogo`: `Brush.radialGradient` de blanco al 75% a transparente). El usuario lo pidió más oscuro dos veces (empezó en `#DCE7FF` → `#86B7FF` y pasó por `#C3D6FF` → `#4C7DE6`), para que combine con el azul de las tarjetas de Inicio. El resplandor mantiene claro el centro, así el logo y el nombre (que son oscuros) se siguen leyendo. La capa "Creando tu PDF…" usa el mismo fondo y el mismo resplandor.
- **Velo de arranque** (`velo`, solo en Android 12 en adelante): encima del degradado hay un rectángulo del color sólido de la *splash* del sistema (`colorResource(R.color.fondo_bienvenida)`, `#5383EC`), que se desvanece en 0,6 s (`DURACION_VELO`). Así, el primer cuadro de la bienvenida es idéntico a la pantalla azul del sistema y el degradado "aparece" sobre ella, en vez de cambiar de golpe. El logo está encima del velo, así que su animación no cambia.
  - **Por qué:** desde Android 12, al tocar el ícono el sistema muestra su propia pantalla mientras la app arranca, y esa pantalla solo admite **un color sólido**, no un degradado (ver la sección 5.8). El velo es la forma de que se vea como una sola pantalla que se convierte en el degradado.
  - En Android 7 a 11 el velo empieza invisible (`Animatable(0f)`): ahí el sistema ya muestra el degradado (`fondo_bienvenida.xml`), y un velo sólido se vería como un parpadeo.
  - El color sale de `colors.xml` y no está repetido en el código: si se cambia el de la *splash*, el velo cambia solo.
- **Sonido del "+":** justo antes de que el "+" salte (`mas.animateTo`), `sonido.reproducirMas()` suena una vez: un "pop" corto que sube de tono y una campanita (0,55 s).
  - `remember { SonidoBienvenida(contexto) }` lo prepara al entrar a la pantalla y `DisposableEffect(sonido) { onDispose { sonido.liberar() } }` lo libera al salir. Es el equivalente de crear algo en `onCreate` y soltarlo en `onDestroy`.
  - Se prepara al principio porque cargar el sonido toma un momento; cuando llega el "+" (más o menos 1,2 s después) ya está listo.

**`bienvenida/SonidoBienvenida.kt`** — reproduce el sonido de la bienvenida:
- Usa `SoundPool`, la clase de Android para sonidos cortos (los carga en memoria y los reproduce sin demora). `MediaPlayer` sirve para música o audios largos y tarda más en empezar.
- `load(contexto, R.raw.sonido_mas, 1)` carga `res/raw/sonido_mas.wav`. La carga es asíncrona: `setOnLoadCompleteListener` avisa cuando terminó (`cargado = true`). Si todavía no cargó cuando llega el "+", simplemente no suena.
- **Respeta el modo silencio y vibración:** solo suena si `AudioManager.ringerMode` es `RINGER_MODE_NORMAL`. Así no suena en clase con el celular en silencio. Se comprobó en el emulador: en modo normal Android registró la reproducción; en vibración, no.
- `AudioAttributes` con `USAGE_MEDIA`: el volumen es el de multimedia (el mismo de los videos), que el usuario controla con los botones de volumen. No pide el foco de audio, así que no pausa la música que esté sonando: se mezcla encima.
- `VOLUMEN = 0.8f`: el sonido suena al 80% del volumen de multimedia.
- No necesita ningún permiso.
- **El archivo** `sonido_mas.wav` se generó con Python (numpy y el módulo `wave`): un barrido de 520 a 980 Hz con caída rápida (el "pop") y dos tonos, Mi6 (1318,5 Hz) y Si6 (1975,5 Hz), con caída suave (la campanita). Mono, 44,1 kHz, 16 bits, 48 KB. Como es propio, no hay licencia que revisar.
  - **Para cambiarlo:** reemplazar `res/raw/sonido_mas.wav` por otro sonido corto con el mismo nombre (WAV, OGG o MP3 sirven; con otra extensión, borrar el `.wav`). Si se baja de internet, revisar que su licencia permita usarlo en una app (por ejemplo, las de dominio público o CC0).
- Animación de unos 1,7 s, escrita como una secuencia dentro de `LaunchedEffect(Unit)`:
  1. El logo aparece (transparencia de 0 a 1) y crece de 85% a 100%.
  2. El nombre "EscanerPDF" aparece subiendo 16 dp.
  3. La línea roja baja desde arriba de la hoja hasta abajo (`linea.animateTo(1f)`) y regresa a su lugar (`LINEA_EN_REPOSO`): como un escáner.
  4. El "+" aparece con un rebote (`spring` con `DampingRatioMediumBouncy`).
  5. Una pausa corta y `alTerminar()` navega a Inicio.
- Cada valor animado es un `Animatable`. `animateTo` es una función `suspend`: la corrutina espera a que termine cada paso antes de seguir con el siguiente. Para que dos pasos vayan **al mismo tiempo**, se lanzan con `launch { }`.
- Los valores se leen dentro de `graphicsLayer { }`, no al componer. Así, en cada cuadro de la animación Compose solo redibuja; no vuelve a ejecutar la función completa.

**`inicio/PantallaInicio.kt`**
- **Inicio y carpetas en la misma pantalla:** no hay una ruta nueva de navegación. Si `carpetaAbierta` es `null` se ven "Añadir carpeta", las carpetas y los PDF sueltos; si no, solo los PDF de esa carpeta.
  - Con una carpeta abierta, la `TopAppBar` muestra su nombre (un `Text`, con `heading()` para TalkBack) en lugar del logo, y una flecha (`navigationIcon`) para volver.
  - `BackHandler(enabled = carpetaAbierta != null) { cerrarCarpeta() }`: el botón "atrás" del celular cierra la carpeta. En Inicio el `BackHandler` está apagado (`enabled = false`), así que "atrás" cierra la app como siempre.
  - **Por qué no otra pantalla:** así "Desliza para escanear", el fondo y los diálogos son los mismos, y el `InicioViewModel` (con las miniaturas en memoria) no se crea de nuevo.
- **Estados vacíos:** sin PDFs ni carpetas, la portada de siempre (`SinDocumentos`); dentro de una carpeta vacía, `CarpetaVacia` ("Esta carpeta está vacía" y cómo agregar PDFs).
- **La lista** (`LazyColumn`): en Inicio, primero un `item` con `FilaAnadirCarpeta`, después `items(carpetas)` con `TarjetaCarpeta` y al final `items(documentos)` con `TarjetaDocumento`. Cada elemento tiene una `key` distinta (`"añadir carpeta"`, `"carpeta/Cédulas"`, la ruta del PDF) para que Compose no confunda una carpeta con un PDF al animar o reciclar.
- **Menús:** `opcionesDe(documento)` y `opcionesDe(carpeta)` arman la lista de `OpcionMenu` de cada tarjeta. Son dos funciones con el mismo nombre y distinto tipo de parámetro (sobrecarga, igual que en Java).
  - PDF: Compartir, Descargar, **Mover a carpeta** y Borrar.
  - Carpeta: **Renombrar**, **Cambiar color** (abre `PanelColorCarpeta`), **Compartir** (lee las URIs en segundo plano con `rememberCoroutineScope().launch` y llama a `compartirPdfs`; si está vacía, avisa) y **Borrar**.
- **Diálogos:** cada uno se muestra mientras su estado no sea `null`: `documentoPorBorrar`, `documentoPorMover` (el panel "Mover a…"), `pedidoNombre` (crear o renombrar) y `carpetaPorBorrar`. En el panel, "Nueva carpeta" cierra el panel y abre el diálogo del nombre con `PedidoNombre.Nueva(documento)`, así la carpeta se crea y el PDF entra en ella de una vez.
- **Fondo:** un degradado vertical de blanco a gris claro (`FondoInicio`: blanco → `GrisFondoClaro` `#EEF0F5` → `GrisFondoOscuro` `#D6DAE4`), como el de la referencia que eligió el usuario. Se pinta con `Modifier.background(FondoInicio)` en el `Scaffold`, y el `Scaffold` y la `TopAppBar` quedan transparentes (`containerColor = Color.Transparent` y `TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)`): si no, cada uno pintaría su propio blanco encima. Como la tarjeta es transparente al 70%, a través de ella se nota el gris del fondo.
  - Con `containerColor` transparente, el `Scaffold` ya no sabe qué color de texto corresponde, así que se le da a mano: `contentColor = MaterialTheme.colorScheme.onBackground` (el gris oscuro de los textos de la portada sin documentos).
- `TopAppBar` con el botón **Cerrar** (`BotonCristal`, delgado) en `actions`.
- **El título es una imagen, no un texto:** `Image(painterResource(R.drawable.logo_nombre))`, el mismo "EscanerPDF" con la tipografía Galvitra del logo, de 20 dp de alto.
  - **Por qué:** un `Text` usa la tipografía del celular. Samsung, OPPO, Xiaomi y otros dejan que el usuario cambie la tipografía de todo el sistema, y entonces el título se veía distinto en cada celular. Una imagen vectorial se ve idéntica en todos.
  - Con la imagen no hace falta meter el archivo de la tipografía en la app. Así no hay que revisar si su licencia permite repartirla dentro de una app.
  - `contentDescription = "EscanerPDF"`: TalkBack lee el nombre como si fuera texto. `semantics { heading() }` lo anuncia como título de la pantalla.
  - Al ser una imagen, no cambia de tamaño si el usuario agranda la letra del celular. Para un logo es lo deseado.
- **Escanear** ya no es un botón: es `DeslizarParaEscanear`, puesto en el espacio `bottomBar` del `Scaffold`. El `Scaffold` le resta su alto al contenido, así la lista y la portada nunca quedan tapadas por la barra.
- **Portada sin documentos** (`SinDocumentos`), al estilo de las pantallas de bienvenida: ilustración, título en negrita ("Escanea tus hojas en segundos"), descripción en gris y una invitación en azul ("Desliza el botón de abajo para empezar"). La ilustración usa `Modifier.weight(1f, fill = false)`: ocupa como máximo el espacio que sobra después de los textos, así que en una pantalla pequeña se achica en vez de empujar el texto fuera de la pantalla.
- `LaunchedEffect(Unit) { entrar(pdfResaltado) }`: recarga la lista cada vez que se entra (y la primera vez abre la carpeta del PDF recién creado).
- `LaunchedEffect(mensaje)`: muestra el Snackbar cuando hay mensaje nuevo.
- Permiso de almacenamiento solo si `SDK_INT <= P` (Android 9); se recuerda qué documento se quería guardar (`documentoPorGuardar`) para continuar cuando el usuario responde.
- Diálogo de confirmación antes de borrar.

**`inicio/Tarjetas.kt`** — las tarjetas de Inicio. Estaban en `PantallaInicio.kt` y se pasaron aquí al crecer con las carpetas.
- `Modifier.estiloTarjeta(forma)`: **función de extensión**. Le agrega a `Modifier` una función nueva que aplica de una vez todo el estilo de vidrio (sombras, brillo, degradado, reflejo y borde, explicados abajo). La usan la tarjeta de PDF y la de carpeta, así las dos se ven iguales sin repetir nueve líneas. En Java no existe; se haría con un método estático `estiloTarjeta(modifier, forma)`.
- **Colores de las carpetas:** `ColorCarpeta.tonos` es una **propiedad de extensión**: le agrega a cada color del `enum` su par de tonos (oscuro y claro) con un `when (this)`, sin tocar la clase.
  - Azul (el de siempre): `AzulBotonOscuro` → `AzulBotonMedio` (`#1F4FD8` → `#4C7DE6`), más claro que el de los PDF (`#0E2A6E` → `#1F4FD8`), así las carpetas se distinguen de un vistazo.
  - Turquesa `#0A5A72` → `#1580A0`, verde `#0A6248` → `#178A64`, morado `#5B2BC4` → `#8458E8`, naranja `#9C4208` → `#C86418`, rojo `#B4234A` → `#E04A6E` y gris `#374151` → `#5B6576`.
  - Las carpetas van al 85% de opacidad (`OPACIDAD_CARPETA`) en vez del 70% de los PDF: sus colores son más claros, y con más transparencia el texto blanco se leería mal.
  - El verde, el naranja y el turquesa se oscurecieron hasta que el texto blanco quedara tan legible como en las tarjetas de PDF: entre 5,4:1 y 4,2:1 donde está el texto. Con los tonos más vivos que se probaron primero bajaban a 3,4:1.
  - `estiloTarjeta(forma, fondo, colorSombra)`: recibe el degradado y el color de la sombra (por defecto, los de los PDF). La carpeta pasa su propio degradado y su tono oscuro como sombra: una carpeta verde hace sombra verde.
- **Tarjeta de cada carpeta** (`TarjetaCarpeta`): mismo estilo y tamaño de letra que la de PDF, con el color de la carpeta. En lugar de la miniatura, un ícono de carpeta blanco sobre un cuadrado blanco al 18%; debajo del nombre, "3 PDF · 26 dic 2026" (o "Vacía"). Tocarla la abre (`onClickLabel = "Abrir carpeta"`).
- `FilaAnadirCarpeta`: el ícono de nueva carpeta en un cuadrado con el degradado de las tarjetas, y el texto "Añadir carpeta" en gris oscuro, sobre el fondo, como en la referencia del usuario.
- `textoCantidad`: "Vacía", "1 PDF" o "N PDF"; lo usan la tarjeta de carpeta y el panel "Mover a…".
- **Tarjeta de cada PDF** (`TarjetaDocumento`), una sola fila (`Row`) con esquinas de 20 dp:
  - **Izquierda:** la miniatura de la primera página (`Portada`), de 56x74 dp, blanca, con esquinas de 8 dp y una sombra pequeña (`Modifier.shadow`).
  - **Centro:** el nombre en blanco y en seminegrita (hasta 2 líneas, con `…` si es más largo), la fecha y luego "3 páginas · 393 kB", también en blanco pero con letra más chica. El PDF recién creado muestra una etiqueta **"Recién creado"** en lugar de la fecha: letra blanca sobre una píldora blanca al 22% (`background(..., CircleShape)` entre dos `padding`). Antes era texto azul claro, que sobre la tarjeta más transparente casi no se leía.
  - **Derecha:** el botón del menú (`MenuTarjeta`).
  - **Tocar la tarjeta abre el PDF** (`clickable` en toda la fila, con `onClickLabel = "Abrir"` para que TalkBack anuncie la acción "Abrir"). Ya no hay un botón Abrir aparte.
- **El fondo** (`FondoTarjeta`) es un degradado en diagonal (`Brush.linearGradient`, de la esquina superior izquierda a la inferior derecha) entre `AzulMarino` (`#0E2A6E`) y `AzulBotonOscuro` (`#1F4FD8`), los dos al **70%** (`OPACIDAD_TARJETA`): deja ver un poco lo que hay detrás, incluida la sombra, como un vidrio azul. Los efectos de luz y relieve están en el punto siguiente.
  - `listOf(AzulMarino, AzulBotonOscuro).map { it.copy(alpha = OPACIDAD_TARJETA) }`: `map` aplica la misma transparencia a cada color de la lista (como un `stream().map(...)` de Java).
  - Contraste del texto blanco (ya mezclado el azul con el fondo blanco): 5,4:1 a la izquierda, 4,3:1 en el centro y 3,7:1 donde terminan los nombres largos, cerca del botón del menú. El mínimo recomendado para texto pequeño es 4,5:1. Con el 92% de antes era más alto; si al sol se lee mal, subir `OPACIDAD_TARJETA` a 0,8 lo arregla.
  - **Dónde cambiar la transparencia:** `private const val OPACIDAD_TARJETA = 0.7f`, arriba en `PantallaInicio.kt`. Es la opacidad, no la transparencia: `1f` es azul sólido, `0.7f` deja pasar el 30% de lo de atrás y `0.5f` la mitad.
  - **Por qué casi no se nota:** detrás de la tarjeta solo hay un fondo liso casi blanco. Una tarjeta transparente sobre un fondo liso se ve igual que una tarjeta sólida de un azul más claro; la transparencia solo "se ve" cuando detrás hay algo con forma o color distinto (ondas, figuras, una foto).
- **Estilo moderno con relieve** (como la referencia del usuario, pero en azul): la idea es que la luz viene de **arriba a la izquierda**. Por eso ese lado de la tarjeta brilla y el de abajo a la derecha hace sombra, y la tarjeta parece levantada del fondo. Los colores del degradado no cambian; todo lo que se agrega es blanco o azul marino con transparencia.
  - **Por fuera** (`Modifier.dropShadow`, Compose 1.9 en adelante; se dibuja detrás de la tarjeta):
    - `BrilloExterior`: un resplandor **blanco** (16 dp de difuminado) corrido 6 dp hacia arriba y a la izquierda. Sobre el fondo gris de Inicio se ve como un halo de luz en ese lado; arriba, donde el fondo es casi blanco, casi no se nota.
    - `SombraLejana`: grande (22 dp de difuminado), corrida 4 dp a la derecha y 12 dp hacia abajo, **azul marino** al 60%. Una sombra del color de la tarjeta se ve más natural que una gris.
    - `SombraCercana`: pequeña (6 dp de difuminado, 3 dp hacia abajo), negra al 30% y pegada a la tarjeta.
    - Juntas imitan una sombra real: oscura junto al objeto y difusa lejos de él.
  - **Por dentro** (encima del degradado):
    - `Reflejo`: un segundo `background` blanco al 16% arriba que se desvanece a la mitad de la tarjeta (`Brush.verticalGradient(0f to ..., 0.55f to Color.Transparent)`; cada `posición to color` es una parada del degradado). Es el brillo de un vidrio iluminado desde arriba.
    - `Modifier.innerShadow`: como `dropShadow`, pero se dibuja **dentro** de la forma, pegada a sus bordes. `SombraInterior` (azul marino al 25%, corrida hacia arriba a la izquierda, así que aparece en los bordes de abajo y de la derecha) y `BrilloInterior` (blanco al 60%, corrido hacia abajo a la derecha, así que aparece en los bordes de arriba y de la izquierda). Juntas dan el bisel: el canto de arriba se ve iluminado y el de abajo en sombra.
    - `BordeBrillante`: el borde de 1 dp con un degradado blanco en diagonal, al 85% arriba a la izquierda, casi invisible en el medio y al 35% abajo a la derecha. Es el filo del vidrio que agarra la luz. `border` acepta un `Brush` igual que `background`.
  - Se probaron dos versiones en el emulador. En la primera la sombra interior era más fuerte (45%) y oscurecía los bordes, así que el azul se veía distinto; se dejó suave para que el degradado siga igual.
  - `innerShadow` se dibuja **encima** de lo que tiene adentro, pero solo cerca de los bordes (unos 8 a 16 dp). El texto y la miniatura empiezan a 12 dp del borde, así que casi no los toca.
  - **Por qué no `Modifier.shadow`:** usa la elevación de Android, que limita la opacidad desde el sistema. Por eso una sombra de 10 dp de elevación se veía clara.
  - La sombra de forma es `androidx.compose.ui.graphics.shadow.Shadow`. Hay otra clase `Shadow` en `androidx.compose.ui.graphics`, que es la sombra del **texto**; si algún día se usan las dos en el mismo archivo, una se importa con otro nombre (`import ...shadow.Shadow as SombraDifusa`).
  - La lista tiene 48 dp de margen abajo y 16 dp entre tarjetas, y ocupa todo el alto disponible (`fillMaxSize`), para que la sombra no se corte. Una `LazyColumn` recorta lo que se dibuja fuera de ella; si solo mide lo que ocupan las tarjetas, la sombra de la última quedaba cortada en una línea recta.
- **Cargar la miniatura** (en el `items` de la `LazyColumn`):
  - `produceState(initialValue = portadaGuardada(documento), documento) { value = portada(...) }`: un estado que se llena con una corrutina. Empieza con la miniatura de la memoria (gracias a `preparar`, casi siempre ya está, y la tarjeta aparece con ella desde el primer cuadro) y la corrutina la busca en disco o la dibuja si falta.
  - Como la `LazyColumn` solo compone las tarjetas visibles, solo se buscan las miniaturas que se ven.
  - El tamaño en píxeles sale de `LocalDensity` (`56.dp.roundToPx()`): en un celular de pantalla más densa, la miniatura se dibuja con más píxeles y se ve igual de nítida.
  - Mientras carga, o si el PDF no se puede leer, se ve el ícono de PDF en azul. `Crossfade` pasa del ícono a la miniatura con un fundido corto de 150 ms (`DURACION_FUNDIDO`; el de Compose dura 300 ms y hacía que la miniatura pareciera lenta). Si la miniatura ya estaba en memoria no hay fundido.
  - **Páginas verticales** (lo normal): `ContentScale.Crop` con `Alignment.TopCenter`, que llena el recuadro y muestra la parte de arriba de la hoja, donde está el título. Un recibo largo muestra su encabezado.
  - **Páginas horizontales** (una cédula, por ejemplo): `ContentScale.Fit`, que la muestra completa. Con `Crop` se cortaban los lados y la foto de la cédula no se veía.
- **El menú** (`MenuTarjeta`, el mismo para PDFs y carpetas; recibe una lista de `OpcionMenu` con ícono, texto, si es peligrosa y qué hace al tocarla):
  - El botón es `ic_menu_opciones`, el ícono que eligió el usuario (círculo azul petróleo con renglones y un visto bueno). Se dibuja con `Image` y no con `Icon`, porque `Icon` pinta todo de un solo color y se perdería el círculo oscuro con las líneas blancas. Va dentro de un `IconButton`, que da el área de toque de 48 dp y el efecto al tocar.
  - `DropdownMenu` es el menú que se despliega junto al botón. Se muestra mientras `abierto` sea `true`. `onDismissRequest` lo cierra al tocar fuera o con "atrás". Si no cabe hacia abajo (en la última tarjeta), Compose lo abre hacia arriba solo.
  - Fondo blanco con esquinas de 16 dp (`shape` y `containerColor`). Cada opción es un `DropdownMenuItem` con su ícono (`leadingIcon`). Las peligrosas (Borrar) van en rojo (`colorScheme.error`), como se acostumbra con las acciones que eliminan algo; igual pide confirmación.
  - Cada opción primero cierra el menú y después hace su acción.

**`inicio/DialogosCarpeta.kt`**
- `PedidoNombre`: una **interfaz sellada** (`sealed interface`) con dos casos, `Nueva(documentoParaMover)` y `Renombrar(carpeta)`. "Sellada" quiere decir que no puede haber otros casos fuera de este archivo, así que un `when (pedido)` con los dos casos está completo y no necesita `else`; si algún día se agrega un tercer caso, el compilador marca cada `when` que falte actualizar. En Java 17 es una `sealed interface` con `permits`.
- `DialogoNombreCarpeta`: `AlertDialog` con un `OutlinedTextField`.
  - El texto es un `TextFieldValue` (texto + selección). Al renombrar empieza con el nombre actual **seleccionado** (`TextRange(0, largo)`), así lo que se escribe lo reemplaza.
  - `FocusRequester` + `LaunchedEffect(Unit) { requestFocus() }`: el cursor entra solo al campo y se abre el teclado.
  - Primera letra en mayúscula (`KeyboardCapitalization.Sentences`); el ✓ del teclado (`ImeAction.Done`) confirma igual que el botón; no deja pasar de 80 caracteres; "Crear"/"Guardar" se desactiva si el nombre está vacío.
- `PanelMoverACarpeta`: `ModalBottomSheet`, el panel que sube desde abajo (como en la referencia). Arriba "Mover «nombre» a…" y una `LazyColumn` con "Nueva carpeta", "Inicio" (solo si el PDF está en una carpeta) y las demás carpetas (sin la actual). Cada fila es un `ListItem` (título, detalle e ícono).
  - `cerrarY(accion)`: primero baja el panel con su animación (`estado.hide()`) y, cuando termina (`invokeOnCompletion`), hace la acción. Si se quitara el panel de golpe, desaparecería sin animación.
  - `skipPartiallyExpanded = true`: se abre completo de una vez, sin quedar a media altura.
- `PanelColorCarpeta`: otro `ModalBottomSheet`, con "Color de «Cédulas»" y los 7 colores en círculos con su nombre debajo.
  - `FlowRow` los acomoda en filas: pone tantos como quepan y pasa los demás a la fila siguiente. En un celular angosto quedan 4 arriba y 3 abajo, sin cortarse.
  - Cada círculo (`OpcionColor`) es `selectable` con `Role.RadioButton` dentro de un `selectableGroup`, como la tira de filtros: TalkBack dice "Verde, botón de opción, no seleccionado".
  - El color actual lleva un anillo oscuro y un ✓ blanco. Al tocar otro, el panel baja con su animación y después se guarda el color.
- `DialogoBorrarCarpeta`: dice cuántos PDF se van a borrar ("Se borrarán la carpeta «Cédulas» y los 3 PDF que tiene adentro"), o que está vacía, y recuerda que las copias en Descargas no se borran.

**`inicio/AccionesPdf.kt`**
- `abrirPdf`: `ACTION_VIEW` + `FLAG_GRANT_READ_URI_PERMISSION`. Si no hay visor de PDF, atrapa `ActivityNotFoundException` y avisa.
- `compartirPdf`: `ACTION_SEND` con `EXTRA_STREAM`, `EXTRA_SUBJECT` (asunto en Gmail) y `ClipData` (hace llegar el permiso a la app elegida y muestra la vista previa del archivo en Android 10+), dentro de `Intent.createChooser`.
- `compartirPdfs`: lo mismo con varios PDF (para compartir una carpeta): `ACTION_SEND_MULTIPLE`, la lista de URIs en `putParcelableArrayListExtra(EXTRA_STREAM, ...)` y un `ClipData` con un ítem por PDF, para que el permiso de lectura llegue a todos.

**`camara/PantallaCamara.kt`**
- Permiso: `LaunchedEffect` lo pide al entrar; `LifecycleResumeEffect` lo revisa otra vez al volver de Ajustes; si fue rechazado, se muestran "Dar permiso", "Abrir ajustes", **"Importar de la galería"** y "Volver". Así, quien no quiera dar permiso de cámara igual puede escanear fotos que ya tiene.
- **Importar:** `rememberLauncherForActivityResult(PickMultipleVisualMedia(20))` abre el **selector de fotos del sistema** con `PickVisualMediaRequest(ImageOnly)` (solo imágenes, sin videos).
  - El selector muestra "EscanerPDF solo tendrá acceso a las fotos que elijas": la app nunca ve la galería completa y no pide `READ_MEDIA_IMAGES`, así que no cambia nada en los permisos ni en el formulario de Play Store.
  - En celulares sin el selector nuevo, AndroidX usa automáticamente el selector de documentos de siempre.
  - El botón (`BotonImportar`) va a la izquierda del disparador, en la fila de tres espacios iguales: Importar | disparador | Listo (n).
- `crearControladorCamara()` configura `LifecycleCameraController`:
  - Cámara trasera, solo `IMAGE_CAPTURE`.
  - `isAutoRotationEnabled = false`: la foto siempre sale vertical como la pantalla. Con la rotación automática (activada por defecto), el celular acostado sobre la hoja producía fotos de lado.
  - `CAPTURE_MODE_MAXIMIZE_QUALITY`.
  - `ResolutionStrategy(Size(4000, 3000), FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)` + relación 4:3.
  - `setAllowedResolutionMode(PREFER_HIGHER_RESOLUTION_OVER_CAPTURE_RATE)`: en celulares con la capacidad `BURST_CAPTURE`, Android esconde las resoluciones que no alcanzan 20 fotos por segundo en una lista aparte (`getHighResolutionOutputSizes`). CameraX solo la usa si se le pide con este modo. **Caso real:** en el Moto g22, 4080x3072 tarda 66 ms por cuadro (15 fps); sin este modo, la app tomaba fotos de 3264x2448 (8 MP).
  - Enfoque automático continuo y tocar para enfocar vienen activados por defecto.
- `DisposableEffect` hace `bindToLifecycle` al entrar y `unbind` al salir. CameraX apaga la cámara sola si la app pasa a segundo plano.
- `PreviewView` (vista clásica) dentro de `AndroidView`, con `FIT_CENTER` para ver la foto completa sin recortes. Ahora va en una caja de proporción 3:4 (`aspectRatio(3f / 4f)`) centrada: se ve igual que antes, pero la vista mide **exactamente** lo que muestra la cámara, sin franjas negras. Así una esquina en (0,5; 0,5) de la imagen cae en la mitad de la caja, y el área azul se dibuja directo encima.
- La `PreviewView` se crea una sola vez con `remember { PreviewView(contexto) }` y `AndroidView(factory = { vistaPrevia })`, para poder pedirle cuadros desde la búsqueda de la hoja.
- **Hoja en vivo:**
  - **Cómo se ve la imagen:** 80 ms después de cada búsqueda (`INTERVALO_DETECCION`) se le pide a la vista previa una copia de lo que muestra (`vistaPrevia.bitmap`, que es `PreviewView.getBitmap()`). Se busca la hoja con `DetectorHojaClara.buscar(cuadro, 320)` en un hilo de fondo (`Dispatchers.Default`), y después se recicla la copia.
    - Primero se usaba `DetectorBordes.buscar` (el del recorte, a 600 px). En el OPPO el área tardaba en aparecer y a veces marcaba otra cosa, por eso se cambió por la búsqueda de la hoja clara, mucho más rápida. Si un cuadro falla, se cuenta como "no hay hoja"; la cámara nunca se cae por eso.
  - **Por qué así y no con `ImageAnalysis`:** `ImageAnalysis` es la forma habitual, pero agrega un **tercer flujo** a la cámara (vista previa + foto + análisis). En algunos celulares la cámara no puede mantener tres flujos con la foto en máxima resolución y baja la calidad de la foto, como pasó con el Moto g22 y los 8 MP (ver arriba). Copiar lo que ya muestra la vista previa no cambia nada de la cámara: las fotos salen exactamente igual que antes.
  - **Cuándo busca:** dentro de `repeatOnLifecycle(RESUMED)`, o sea, solo con la app en pantalla. `LaunchedEffect(buscarHoja)` se reinicia cuando cambia `buscarHoja`: mientras se toma la foto o se importa, no busca, para no competir por el procesador. Como espera 80 ms **después** de cada búsqueda, en un celular lento simplemente busca menos veces por segundo.
  - `SeguimientoHoja` suaviza el resultado. `hoja` guarda las últimas esquinas y `hojaVisible` dice si se muestran.
  - **`ContornoHoja`:** un `Canvas` encima de la vista previa dibuja el cuadrilátero con relleno azul translúcido (`AzulBotonMedio` al 30%) y borde azul claro de 3 dp (`AzulBotonClaro`).
    - Las 8 coordenadas son `Animatable`: cada nueva posición se recorre en 120 ms (`animateTo` con `LinearEasing`), así el área se desliza en vez de saltar.
    - La primera vez que aparece, `snapTo` la pone en su lugar sin recorrido.
    - Aparece y desaparece con un fundido (`animateFloatAsState` de la opacidad).
  - **"Mantén la cámara fija"** aparece arriba de la vista previa, con `AnimatedVisibility`, mientras se ve el área azul.
  - La foto se sigue tomando igual. Al tocar el disparador se guarda si el área azul se veía (`hojaEnVivo`), y el recorte busca la hoja sobre la foto real con `DetectorHojaClara.detectarParaRecorte`. Así las esquinas que propone el recorte coinciden con lo que se vio en azul.
- Otro `DisposableEffect` pone claros los íconos de la barra de estado (fondo negro) y los restaura al salir.
- `tomarFoto()`: `takePicture` con `OutputFileOptions` y un `OnImageSavedCallback`.

**`recorte/PantallaRecorte.kt`**
- Tres estados: imagen cargada (editor), cargando (indicador de carga) y "La foto ya no está disponible" (falló la carga o Android cerró la app en segundo plano).
- **Con fotos importadas** (`escaner.importacion != null`):
  - El título dice "Foto n de N".
  - "Repetir" se cambia por **Omitir** (no tiene sentido "repetir" una foto de la galería).
- `BackHandler` ignora "atrás" mientras se procesa, para no perder la página.
- Abajo, una sola fila como en la referencia: **Rotar a la izquierda**, **Rotar a la derecha**, **Sin recortar / Recortar** (`HerramientaRecorte`: ícono arriba y texto abajo, cada una con `Modifier.weight(1f)` y el texto en hasta dos renglones) y el botón **Siguiente**, que ocupa lo que necesita su texto. Se ven más claras y no responden mientras se procesa.
- Ya no tiene filtros ni "Otra página"/"Listo": eso pasó a la pantalla de filtros.

**`filtros/PantallaFiltros.kt`** — se elige el filtro mirando la página final:
- **Arriba:** "Elige un filtro" (o "Foto n de N" con fotos importadas) y la flecha para volver al recorte.
- **Centro:** `ImagenConZoom` con `escaner.paginaFiltrada`, sobre un fondo gris azulado con esquinas redondeadas, para que se vea el borde de una hoja blanca. Mientras se procesa, el indicador de carga se dibuja **encima** de la página anterior. El zoom no se reinicia al cambiar de filtro: se puede comparar el mismo pedazo ampliado con cada filtro.
- **Tira de filtros** (`TiraFiltros` y `OpcionFiltro`): 4 miniaturas del mismo ancho (`weight(1f)`), recortadas desde arriba (`ContentScale.Crop` + `Alignment.TopCenter`) para que se vea el título de la hoja. La elegida tiene un borde azul más grueso y el nombre en azul.
  - `selectable(role = Role.RadioButton)` dentro de un `selectableGroup()`: TalkBack las lee como opciones de las que se elige una, igual que botones de radio.
- **Botones:** **Otra página** y **Listo**, o solo **Siguiente foto** si quedan fotos importadas (`return@Row` sale del bloque de la fila antes de dibujar los otros dos). Se activan cuando la página ya está lista.
- `BackHandler` ignora "atrás" mientras se procesa.

**`recorte/EditorEsquinas.kt`**
- **Truco del `aspectRatio`:** la caja tiene la misma proporción que la foto, así la imagen la llena exactamente y las coordenadas de la caja coinciden con las de la foto.
- **`rememberUpdatedState`:** `pointerInput(Unit)` se configura una sola vez y sus lambdas recuerdan los valores de ese momento. `rememberUpdatedState` les da siempre el valor más reciente de `esquinas`, `alCambiarEsquinas` y `habilitado`.
- **8 puntos:** del 0 al 3 son las esquinas y del 4 al 7 la mitad de cada lado (`puntosEditables`). El punto del medio de un lado **más corto que 56 dp** no se muestra (`null`): quedaría casi encima de las esquinas.
- **Gesto propio en vez de `detectDragGestures`:** `detectDragGestures` espera a que el dedo recorra unos milímetros (touch slop) y avisa desde *ese* punto, no desde donde se tocó; la esquina quedaba siempre un poco atrás del dedo. Con `awaitEachGesture` + `awaitFirstDown` + `drag`:
  1. Al tocar se elige el punto más cercano de los 8 (radio de 48 dp). Si hay empate gana la esquina, porque `minBy` se queda con el primero y las esquinas van primero.
  2. Se guardan las esquinas del inicio (`inicio`) y el `desfase` entre el dedo y el punto.
  3. En cada movimiento:
     - **Esquina:** `esquina = posición del dedo + desfase`, limitada a 0..1.
     - **Punto del medio:** `GeometriaRecorte.moverLado` con el movimiento total del dedo desde que tocó. El lado avanza paralelo y de frente.
     - Siempre se parte de la posición del inicio, no de la anterior: así no se acumulan errores.
- **Lupa:** `Modifier.magnifier` (Android 9+) con zoom 2,5x, arriba del dedo (o abajo si el dedo está muy arriba). Muestra el punto que se arrastra (con un lado, su mitad). Con `Offset.Unspecified` se oculta.
- `Canvas` dibuja el cuadrilátero (relleno translúcido + borde de 2 dp) en **naranja** y los 8 círculos (8 dp de radio; 11 dp el que se arrastra). Los círculos son solo el dibujo: el área para tocarlos sigue siendo de 48 dp, así que achicarlos no cambia la precisión.

**`revision/PantallaRevision.kt`**
- El `Scaffold` está dentro de un `Box` junto con la capa de espera. Como la capa va **después**, se dibuja encima de todo: barra superior, botones de abajo y barras del sistema.
- `AnimatedVisibility(visible = estadoPdf != ESPERANDO, enter = fadeIn(), exit = fadeOut())`: la capa aparece y desaparece con un fundido en vez de golpe.
- `LazyVerticalGrid` de 2 columnas con `TarjetaPagina` (miniatura + botón borrar). La tarjeta es un `Card(onClick = ...)`: al tocarla abre `VisorPagina`.
- Confirmación antes de borrar una página y antes de descartar el documento ("atrás" con páginas).
- El botón dice "Agregar" porque "Agregar página" no cabe en una línea en celulares angostos.

**`revision/CapaCreandoPdf.kt`** — la pantalla de espera de Crear PDF:
- Mismo fondo azulado que la bienvenida, con el mismo resplandor blanco detrás (`.background(DegradadoAzulado).background(ResplandorLogo)`: dos fondos, uno encima del otro), para que el texto gris oscuro se lea sobre el azul. El logo con la línea roja subiendo y bajando sin parar (`rememberInfiniteTransition` con `RepeatMode.Reverse`, 0,9 s por recorrido), el título y una barra de progreso.
- Mientras se crea: "Creando tu PDF…", "Uniendo N páginas" y una barra **indeterminada** (va y viene, porque no se sabe cuánto falta: casi todo el tiempo se va en `documento.save()`, que es un solo paso).
- Al terminar: "¡PDF listo!", "Abriendo tus documentos", la línea roja quieta en su lugar y la barra llena.
- `semantics { liveRegion = LiveRegionMode.Polite }`: TalkBack lee los cambios de texto sin que el usuario toque nada.

**`revision/VisorPagina.kt`** — la página en pantalla completa para revisar si quedó bien:
- `Dialog` con `usePlatformDefaultWidth = false` (ocupa toda la pantalla); "atrás" lo cierra.
- `produceState`: carga la imagen en segundo plano (`escaner.cargarParaVer`) y mientras tanto muestra un indicador de carga.
- El zoom es `ImagenConZoom` (en `componentes/`), el mismo de la pantalla de filtros.

**`componentes/ImagenConZoom.kt`** — imagen que se agranda:
- **Zoom:** `detectTransformGestures` entrega el centro del pellizco, el desplazamiento y el factor de zoom. La imagen se dibuja con `graphicsLayer` (`scaleX/scaleY` + `translationX/Y`, origen arriba a la izquierda). La fórmula `desplazamiento = (desp + centro / escalaAnterior) - (centro / escalaNueva + paneo / escalaAnterior)` mantiene fijo el punto bajo los dedos.
- **Doble toque** (`detectTapGestures`): acerca 3x en el punto tocado o vuelve a 1x.
- `limitar()` impide arrastrar la imagen fuera de la pantalla. Zoom máximo: 6x.

**`componentes/Botones.kt`** — los botones de la app:
- `BotonDegradado`: acción principal (Listo, Crear PDF, Dar permiso, "Listo (n)" en la cámara). Degradado azul de arriba hacia abajo (`DegradadoBoton`: `AzulPrincipalClaro` `#6A9CF5` → `AzulPrincipalMedio` `#3866DE` → `AzulPrincipalOscuro` `#1A45C4`), letra blanca y sombra azulada (`shadow(..., spotColor = AzulBotonOscuro)`). Se oscureció un poco a pedido del usuario (antes iba de `#86B7FF` a `#1F4FD8`): conserva el brillo arriba, pero combina mejor con las tarjetas y el botón Cerrar.
- `BotonSuave`: acción secundaria (Repetir, Otra página, Agregar, Abrir ajustes, Volver). Degradado azul muy claro, letra azul y un borde fino. Así se distingue cuál es el botón importante cuando hay dos juntos.
- `BotonCristal`: el botón **Cerrar** de Inicio, con el mismo degradado de las tarjetas (`DegradadoTarjeta`: `AzulMarino` → `AzulBotonOscuro`, en diagonal, pero sin transparencia), borde blanco al 30% y solo 32 dp de alto. Antes era celeste (`#A8CCFF` → `#3C72DD`).
- `DegradadoTarjeta` es público porque también lo usa la perilla de "Desliza para escanear".
- Los tres comparten `BotonConFondo`, que **no** usa el `Button` de Material sino una `Row` con los modificadores en este orden:
  1. `minimumInteractiveComponentSize()`: el área que se puede tocar mide al menos 48 dp, aunque el botón se vea más delgado.
  2. `alpha`: al 50% si está desactivado.
  3. `shadow` → `clip(CircleShape)` → `background(degradado)` → `border`: el dibujo del botón, con forma de píldora.
  4. `clickable(role = Role.Button)`: el efecto al tocar y la accesibilidad (TalkBack lo anuncia como botón).
  5. `defaultMinSize` y `padding`: el tamaño mínimo visible y el espacio interno.
- **Por qué no `Button`:** `Button` solo acepta un color sólido, no un degradado. Además, Material agranda su área a 48 dp y el fondo se dibujaba sobre esa área, así que el botón Cerrar no podía verse más delgado. Con la `Row` propia, `minimumInteractiveComponentSize()` va primero (área para tocar) y el degradado se dibuja después, solo en la parte visible.
- `LocalContentColor` y `ProvideTextStyle(labelLarge)` dan a los íconos y al texto de adentro el color y la letra de un botón normal.

**`componentes/DeslizarParaEscanear.kt`** — la barra "Desliza para escanear" de Inicio, al estilo de los botones de "deslizar para confirmar":
- **Pista:** píldora de 64 dp de alto, color `#DCE8F4`, con el texto "Desliza para escanear" que late suavemente (`rememberInfiniteTransition` cambia su transparencia de 45% a 100% y vuelve, en 0,9 s) para invitar a usarla.
- **Perilla:** círculo con el degradado de las tarjetas (`DegradadoTarjeta`), un borde blanco semitransparente y el ícono de la cámara.
- **La perilla** tiene el degradado de las tarjetas (`DegradadoTarjeta`) y un borde blanco al 30%, igual que el botón Cerrar. Los dos botones de Inicio y las tarjetas quedan del mismo azul.
- **Gesto:** `Modifier.draggable(Orientation.Horizontal)` en la perilla. Cada movimiento suma el desplazamiento del dedo, limitado entre 0 y el final de la pista (`coerceIn`), y `Modifier.offset` mueve la perilla. El texto se desvanece a medida que la perilla avanza.
- **Al soltar** (`onDragStopped`): si la perilla pasó el 80% del recorrido (`FRACCION_PARA_COMPLETAR`), se anima hasta el final, el celular vibra (`performHapticFeedback`) y se abre la cámara. Si no, regresa al inicio con una animación (`animate`). Así un toque accidental no abre la cámara.
- `BoxWithConstraints` da el ancho real de la pista (`maxWidth`) para calcular hasta dónde puede llegar la perilla en cualquier pantalla.
- **Accesibilidad:** con TalkBack, deslizar es difícil, por eso la pista declara `semantics { role = Role.Button; onClick(label = "Escanear") }`: un doble toque con TalkBack también abre la cámara.

**`componentes/LogoAnimado.kt`** — el logo armado con tres capas del mismo tamaño, una encima de otra:
1. `logo_base`: la hoja, los renglones, el doblez turquesa y la bandeja.
2. `logo_linea`: la línea roja. `graphicsLayer { translationY = ... }` la mueve hacia arriba o abajo.
3. `logo_mas`: el "+". `graphicsLayer { scaleX/scaleY }` lo agranda o achica desde su propio centro (`transformOrigin`).
- Las tres usan la misma cuadrícula (292x326), así que quedan alineadas sin cálculos.
- `posicionLinea` va de `0f` (arriba de la hoja) a `1f` (abajo). `LINEA_EN_REPOSO` (≈0,53) es donde está la línea en el diseño original.
- Recibe **funciones** (`() -> Float`) en vez de números: quien llama pasa `{ linea.value }` y el valor se lee recién al dibujar (ver `graphicsLayer` en la sección 7).
- `DegradadoAzulado` y `ResplandorLogo` (el fondo de la bienvenida y de la capa de espera) están en este archivo porque siempre acompañan al logo.

**`theme/Color.kt` y `theme/Theme.kt`** — los colores de la app:

| Color | Valor | Dónde se usa |
|---|---|---|
| `PistaDeslizador` | `#DCE8F4` | Pista de la barra "Desliza para escanear" y fondo de la página y de las miniaturas en Filtros. |
| `AzulPrincipalClaro` → `AzulPrincipalMedio` → `AzulPrincipalOscuro` | `#6A9CF5` → `#3866DE` → `#1A45C4` | `DegradadoBoton`, el de `BotonDegradado` (Siguiente, Listo, Crear PDF…). |
| `AzulBotonClaro`, `AzulBotonMedio`, `AzulBotonOscuro` | `#86B7FF`, `#4C7DE6`, `#1F4FD8` | El área azul de la hoja en vivo en la cámara (borde y relleno). `AzulBotonClaro` → `AzulBotonOscuro` es el degradado de la bienvenida. `AzulBotonOscuro` es el `primary` del tema (filtro elegido, textos de los diálogos, indicadores de carga), el color de las sombras azuladas y parte del degradado de las tarjetas. |
| Blanco → `GrisFondoClaro` → `GrisFondoOscuro` | `#FFFFFF` → `#EEF0F5` → `#D6DAE4` | Fondo de Inicio. |
| `AzulSuaveClaro` → `AzulSuaveOscuro` | `#F3F7FF` → `#DCE7FF` | Degradado de `BotonSuave`. `AzulSuaveOscuro` también es el `secondaryContainer` del tema. |
| `Naranja` | `#E67E22` | Marco y puntos de la pantalla de recorte. |
| Colores de carpeta (`ColorCarpeta.tonos`) | Azul `#1F4FD8` → `#4C7DE6` (por defecto) y 6 más (ver `Tarjetas.kt` en 5.6) | Tarjetas de carpeta al 85%, una por color elegido. |
| `AzulMarino` → `AzulBotonOscuro` | `#0E2A6E` → `#1F4FD8` | Degradado de las tarjetas de PDF en Inicio (al 70%) y, sin transparencia, del botón Cerrar y de la perilla para deslizar (`DegradadoTarjeta`). `AzulMarino` también da el color de la sombra de las tarjetas. |
| `TextoPrincipal`, `TextoSecundario` | `#1F2937`, `#64748B` | Títulos y textos grises. |

- **Siempre fondo blanco:** el tema tiene un solo esquema de colores (`lightColorScheme`) y ya no mira `isSystemInDarkTheme()`, así que la app se ve igual con el modo oscuro del celular activado. Los fondos (`background`, `surface` y los `surfaceContainer*`, que usan los diálogos y las barras) son blancos o grises muy claros, sin el tinte lila que trae Material por defecto. La excepción es Inicio, que pinta su propio degradado de blanco a gris claro.
- Se quitó el **color dinámico** de la plantilla (Android 12+ toma los colores del fondo de pantalla del celular). Con él, cada celular mostraba la app con colores distintos; ahora siempre se ve con los colores elegidos.

### 5.7 `MainActivity.kt`

Con Compose no hay un layout XML por pantalla: la Activity llama a `enableEdgeToEdge()` (dibujar detrás de las barras del sistema; cada pantalla deja su margen) y `setContent { EscanerPDFTheme { NavegacionApp() } }`.

`enableEdgeToEdge` recibe `SystemBarStyle.light(...)` para la barra de estado y la de navegación: íconos **oscuros** siempre. Sin esto, con el modo oscuro del celular los íconos (hora, batería) salían blancos sobre el fondo blanco de la app y no se veían. En Android 7, que no puede poner oscuros los íconos de la barra de navegación, se usa un fondo gris semitransparente para que se sigan viendo.

### 5.8 Ícono de la app, pantalla de inicio e íconos (`res/`)

**El logo viene de Illustrator.** El archivo `logo del escaner.ai` del Escritorio es por dentro un PDF, así que se pudo leer con Python (PyMuPDF): cada figura (hoja, renglones, línea roja, "+", bandeja) se convirtió a un `<path>` de `VectorDrawable`, y las letras de "EscanerPDF" (tipografía Galvitra) a figuras también. Por eso:
- La app **no** incluye el archivo de la tipografía: el nombre es un dibujo, igual que hace Illustrator con *Texto → Crear contornos*.
- Todo es vectorial: se ve nítido en cualquier pantalla y pesa pocos KB.
- `logo_nombre` se usa en la bienvenida y como título de Inicio.
- Se quitó el relleno blanco de la bandeja: sobre fondo blanco no se notaba, pero sobre el fondo azulado parecía una caja blanca. La hoja sí conserva su blanco.

**Ícono adaptable (Android 8+)** — `mipmap-anydpi-v26/ic_launcher.xml` y `ic_launcher_round.xml` tienen tres capas de 108x108 dp:

| Capa | Archivo | Qué es |
|---|---|---|
| `background` | `drawable/ic_launcher_background.xml` | Degradado de `#86B7FF` a `#1F4FD8`, el mismo de la bienvenida. Antes iba de `#DCE7FF` a `#86B7FF`; el usuario lo pidió más oscuro dos veces. |
| `foreground` | `drawable/ic_launcher_foreground.xml` | El logo a color, centrado. |
| `monochrome` | `drawable/ic_launcher_monochrome.xml` | El logo en un solo color y sin rellenos blancos, para los **íconos temáticos** de Android 13 (el sistema lo pinta con los colores del fondo de pantalla). |

- Cada celular recorta el ícono con su propia forma: cuadrado redondeado (como el OPPO), círculo, gota… Por eso el logo debe quedar dentro del **círculo seguro de 66 dp** del centro: nunca se recorta, sea cual sea la forma.
- El logo usa 1,7 veces su tamaño de Illustrator: su punto más lejano (la punta del "+") queda a 33 dp del centro.
- Android 7 (API 24 y 25) no tiene íconos adaptables y usa las imágenes `mipmap-*dpi/ic_launcher.webp` (cuadrado redondeado) e `ic_launcher_round.webp` (círculo), de 48 a 192 px según la densidad de la pantalla.
  - Estas imágenes tienen el fondo pintado adentro, así que al cambiar el color del fondo hay que generarlas de nuevo. Se hizo con Python (PyMuPDF y PIL): se dibujan las dos capas (`ic_launcher_background` y `ic_launcher_foreground`) en su lienzo de 108x108, se escala el lienzo completo al tamaño de cada densidad y se recorta con la misma forma (la transparencia) de la imagen anterior.
  - Antes de escribirlas se comprobó el método regenerando las imágenes con los colores **viejos**: salieron prácticamente iguales a las originales (diferencia media de 0,2 a 0,6 sobre 255 por color).
  - Se guardan como WebP sin pérdida.
- Se borró el ícono anterior (`scanner_paper`).

**Cómo cambiar el ícono en el futuro desde Android Studio:**
1. En Illustrator: mesa de trabajo **cuadrada**, logo centrado y con margen (que ocupe más o menos el 60% del ancho), texto convertido en contornos (*Texto → Crear contornos*). Exportar como **SVG** (*Archivo → Exportar → Exportar como… → SVG*).
2. En Android Studio: clic derecho en `res` → *New → Image Asset*.
3. *Icon Type*: **Launcher Icons (Adaptive and Legacy)**. *Name*: `ic_launcher`.
4. Pestaña *Foreground Layer*: *Source Asset → Path* = el SVG. Ajustar *Resize* hasta que el logo quede dentro del círculo guía.
5. Pestaña *Background Layer*: un color o una imagen.
6. *Next → Finish*. Android Studio reemplaza los archivos `ic_launcher*`.
7. Desinstalar y volver a instalar la app en el celular: algunos launchers guardan el ícono viejo en caché.

**Pantalla de inicio (*splash*):**
- Android muestra una ventana desde que se toca el ícono hasta que la app dibuja su primera pantalla.
- **Android 12 en adelante:** esa ventana es la *splash screen* del sistema, configurada en `values-v31/themes.xml` (la carpeta `-v31` solo se usa en Android 12+). Solo admite un **color sólido**, no un degradado:
  - `windowSplashScreenBackground` = `#5383EC`, el color de la mitad del degradado (`fondo_bienvenida` en `colors.xml`).
  - `windowSplashScreenAnimatedIcon` = transparente. Si se mostrara el ícono, saltaría de tamaño y lugar al pasar al logo de la bienvenida. Así se ve un instante azul y luego aparece el logo con su animación.
- **Android 7 a 11:** se ve el `windowBackground` del tema (`values/themes.xml`), que aquí es `drawable/fondo_bienvenida.xml`: un `<shape>` con `<gradient android:angle="270">` (de arriba hacia abajo), el mismo degradado de la bienvenida (`fondo_bienvenida_arriba` `#86B7FF` y `fondo_bienvenida_abajo` `#1F4FD8`). Si se cambia el degradado en `LogoAnimado.kt`, hay que cambiar también estos tres colores y el fondo del ícono (`ic_launcher_background.xml`, y regenerar los `.webp` de Android 7). El paso a la app no se nota.
- `windowLightStatusBar` y `windowLightNavigationBar`: íconos oscuros en las barras del sistema mientras se ve esa ventana (el fondo es claro).
- El degradado y la animación los hace `PantallaBienvenida` en Compose, porque la *splash* del sistema no los permite.
- **No se puede poner un degradado en la *splash* de Android 12 o más.** La dibuja el sistema antes de que arranque la app y solo acepta un color (`windowSplashScreenBackground`). Aunque el `windowBackground` del tema sea un degradado, la *splash* no lo dibuja como degradado. El ícono que permite (`windowSplashScreenAnimatedIcon`) va recortado en un círculo en el centro, así que tampoco sirve para cubrir la pantalla. Lo que se hizo:
  - el color sólido es el de la mitad del degradado (`#5383EC`);
  - la bienvenida empieza con un velo de ese mismo color que se desvanece (ver `PantallaBienvenida.kt`), así el paso al degradado es suave;
  - esa pantalla dura lo que tarda la app en dibujar su primer cuadro. En la versión debug (la que se instala desde Android Studio) es más lenta que en la de Play Store, porque la versión debug no está optimizada.

**Íconos de los botones (`res/drawable`)**

Trazados copiados de Material Icons (los mismos que genera *Vector Asset* en Android Studio):

| Archivo | Material Icon |
|---|---|
| `ic_camara` | photo_camera |
| `ic_compartir` | share (contorno) |
| `ic_borrar` | delete |
| `ic_borrar_contorno` | delete (contorno), en el menú de la tarjeta de PDF |
| `ic_descargar` | file_download (contorno) |
| `ic_agregar` | add |
| `ic_check` | check |
| `ic_atras` | arrow_back |
| `ic_cerrar` | close |
| `ic_galeria` | photo_library (contorno), botón Importar |
| `ic_siguiente` | arrow_forward, botón Siguiente (`autoMirrored`: se voltea en idiomas de derecha a izquierda) |
| `ic_repetir` | refresh |
| `ic_rotar_izquierda` | rotate_left, Rotar a la izquierda |
| `ic_rotar_derecha` | rotate_right, Rotar a la derecha |
| `ic_sin_recortar` | crop_free, Sin recortar |
| `ic_recortar` | crop, Recortar (vuelve a los puntos de antes) |
| `ic_pdf` | picture_as_pdf |
| `ic_carpeta` | folder, tarjeta de carpeta y panel "Mover a…" |
| `ic_carpeta_nueva` | create_new_folder (contorno), "Añadir carpeta" y "Nueva carpeta" |
| `ic_mover` | drive_file_move (contorno), "Mover a carpeta" |
| `ic_renombrar` | edit (contorno), "Renombrar" |
| `ic_inicio` | home (contorno), "Inicio" en el panel "Mover a…" |
| `ic_paleta` | palette (contorno), "Cambiar color" |

**`ic_menu_opciones.xml`** — el botón del menú de las tarjetas. No es de Material Icons: se dibujó a mano copiando el ícono que eligió el usuario.
- Un círculo azul petróleo (`#0B2A34`, el color de la imagen original) que llena la cuadrícula de 24x24.
- Encima, en blanco, dos renglones cortos, un renglón largo abajo y un visto bueno. Son **trazos** (`strokeColor`, `strokeWidth="1.9"`, `strokeLineCap="round"` para las puntas redondas), no figuras rellenas: así cada línea se escribe con dos puntos (`M6.6,8.4L10.8,8.4`).
- Se comparó con la imagen original dibujando los dos lado a lado con Python (PyMuPDF), hasta que coincidieron.

**`ilustracion_escanear.xml`** — la ilustración de la portada: una hoja con texto y firma, un celular que la escanea (con el marco naranja de la app y una línea de escaneo azul), una insignia azul con un visto bueno y destellos decorativos. Es un `VectorDrawable` hecho a mano (no viene de Material Icons):
- Se dibuja sobre una cuadrícula de 320x260 (`viewportWidth/Height`), y Android la escala a cualquier tamaño sin perder nitidez.
- La hoja y el celular están en un `<group>` con `android:rotation` para que se vean inclinados.
- Los degradados (barra azul de la hoja, cuerpo del celular, línea de escaneo, insignia) usan `<aapt:attr name="android:fillColor">` con un `<gradient>` adentro. Funcionan desde Android 7 (API 24), el mínimo de la app.

### 5.9 Pruebas

**`LogicaPuraTest.kt`** — corre en la PC con JUnit (no necesita celular):
- `ordenarEsquinas` con puntos desordenados y con una hoja girada 30°.
- `DetectorHojaClara.elegirParaRecorte`: si los dos detectores coinciden, usa el de siempre; si no coinciden, la hoja clara; sin hoja clara, queda como antes.
- `SeguimientoHoja`: la hoja aparece con la primera detección; se suaviza a la mitad del camino y se oculta después de 3 fallos; una detección suelta lejos se ignora y, si se repite, el área salta ahí.
- `GeometriaRecorte`:
  - `moverLado` solo avanza de frente al lado (lo que el dedo se mueve de costado no cuenta);
  - contra el borde de la foto, el lado se detiene sin torcerse;
  - `puntoMedio` cae en la mitad del lado;
  - `girar` deja las esquinas en el mismo orden que `ordenarEsquinas`, y girar a la derecha y luego a la izquierda (o 4 veces a la derecha) deja todo como estaba.
- `Mejorado.curvaParaPapel`: el papel queda blanco, lo más oscuro queda negro, los grises quedan en medio y la curva nunca baja; una página sin texto no rompe el cálculo; y una foto sin papel (histograma parejo) devuelve `null`.
- `Mejorado.curvaParaFoto`: estira el contraste sin quemar (el 40 queda negro, el 180 blanco y el 110 en la mitad), y una imagen pareja no sale negra.
- `ImportadorFotos.muestreoPara`: una foto de 12 o 16 MP no se reduce; una de 50 MP se reduce a la mitad y una de 108 MP a la cuarta parte.
- `limpiarNombre` con caracteres prohibidos, con nombre vacío, con caracteres invisibles o de control y con puntos al inicio.

**`OrganizadorCarpetasTest.kt`** — las carpetas, con archivos de verdad en una carpeta temporal:
- `@get:Rule val temporal = TemporaryFolder()`: JUnit crea una carpeta vacía antes de cada prueba y la borra después. `@Before` arma ahí la carpeta `pdfs` y el `OrganizadorCarpetas`. Los PDF de prueba son archivos de texto que empiezan con `%PDF` (para estas pruebas basta con la extensión).
- Crear: limpia el nombre ("Tareas/2026" → "Tareas_2026"), no deja repetir aunque cambien las mayúsculas y usa "Carpeta" si el nombre está vacío.
- Mover a una carpeta y de vuelta a Inicio; con nombre repetido en el destino queda "Taller (2).pdf".
- Renombrar conserva los PDF de adentro, funciona cambiando solo mayúsculas y falla si el nombre ya existe.
- Borrar una carpeta borra sus PDF y deja los de Inicio.
- `listarCarpetas` cuenta solo los `.pdf` y ordena sin fijarse en tildes ni mayúsculas.
- `listarTodos` incluye los de las carpetas; `listar(null)` solo los de Inicio.
- Un PDF nuevo para una carpeta que ya no existe se guarda en Inicio.
- `carpetaDelArchivo` distingue Inicio de una carpeta.
- Color: por defecto es azul (también si `.color` trae un valor desconocido); el elegido se guarda y sigue a la carpeta al renombrarla; el archivo `.color` no cuenta como PDF ni cambia la fecha de la carpeta.

---

## 6. Kotlin para quien viene de Java

| Concepto | Kotlin | En Java sería | Dónde verlo |
|---|---|---|---|
| Inmutable / mutable | `val x = 1` / `var y = 2` | `final int x = 1;` / `int y = 2;` | Todo el proyecto |
| Clase de datos | `data class Punto(val x: Float, val y: Float)` | Clase con campos, constructor, `equals`, `hashCode`, `toString` (o un `record`) | `Modelos.kt` |
| Singleton | `object Carpetas { ... }` | Clase con métodos `static` o patrón singleton | `Carpetas.kt`, `procesamiento/*` |
| Miembros estáticos | `companion object { const val MIME_PDF = "..." }` | `static final String MIME_PDF` | `RepositorioDocumentos.kt` |
| Constructor primario | `class Repo(private val contexto: Context)` | Campo + constructor + asignación (3 líneas) | `RepositorioDocumentos.kt` |
| Tipos nulos | `File?` puede ser null; `File` nunca | Cualquier objeto puede ser null | `fotoActual: File?` |
| Llamada segura | `blancoYNegro?.release()` | `if (blancoYNegro != null) blancoYNegro.release();` | `ProcesadorPagina.kt` |
| Elvis | `val foto = fotoActual ?: return` | `if (foto == null) return;` | `EscanerViewModel.kt` |
| Bloque si no es null | `documentoPorBorrar?.let { doc -> ... }` | `if (d != null) { ... }` | `PantallaInicio.kt` |
| `when` | `when (grados) { 90 -> ...; 180 -> ...; else -> ... }` | `switch`, pero devuelve un valor | `ProcesadorPagina.girar` |
| `if`/`try` como expresión | `mensaje = try { ... } catch (...) { "error" }` | Variable + asignar en cada rama | `InicioViewModel.kt` |
| Plantillas de texto | `"Página ${indice + 1}"` | `"Página " + (indice + 1)` | UI |
| Lambdas y tipos función | `alCapturar: (File) -> Unit` | Interfaz funcional (`Consumer<File>`) | Parámetros de las pantallas |
| Lambda al final | `ejecutar("msg") { ... }` | `ejecutar("msg", () -> { ... })` | `EscanerViewModel.kt` |
| Referencia a función | `escaner::cambiarEsquinas` | `escaner::cambiarEsquinas` (igual que Java 8) | `PantallaRecorte.kt` |
| Desestructurar en un `for` | `for ((posicion, direccion, limite) in lista)` sobre `Triple` | Variable + `getFirst()`, `getSecond()`, `getThird()` | `GeometriaRecorte.moverLado` |
| `takeIf` | `punto.takeIf { largo >= ladoMinimo }` da el punto o `null` | `largo >= ladoMinimo ? punto : null` | `EditorEsquinas.puntosEditables` |
| Propiedad calculada | `val sinRecortar get() = esquinas == SIN_RECORTE` | Método `isSinRecortar()` | `EscanerViewModel.kt` |
| Desestructuración | `val (supIzq, supDer, infDer, infIzq) = lista` | 4 líneas con `lista.get(i)` | `ProcesadorPagina.kt` |
| Pares | `imagen to esquinas` → `Pair` | Clase propia o `Map.Entry` | `EscanerViewModel.cargarFoto` |
| Funciones de alcance | `apply { }`, `also { }`, `let { }` | Varias líneas repitiendo la variable | `Carpetas.kt`, `CargadorImagen.kt` |
| `use` | `stream.use { ... }` | try-with-resources | `RepositorioDocumentos.kt`, `GeneradorPdf.kt`, `PortadasPdf.kt` (tres anidados) |
| Elvis encadenado | `leerDeDisco(archivo) ?: dibujar(...) ?: return null` prueba uno, si da `null` el siguiente, y si todos dan `null` sale | Varios `if (x == null)` seguidos | `PortadasPdf.leer` |
| Propiedades delegadas | `val cargado by lazy { ... }`, `var x by mutableStateOf(...)` | Getter con inicialización perezosa / observable | `OpenCv.kt`, ViewModels |
| `private set` | `var ocupado ... private set` | Getter público sin setter público | ViewModels |
| Función de extensión | `private fun Modifier.estiloTarjeta(forma: Shape): Modifier = this.dropShadow(...)...` y luego `Modifier.fillMaxWidth().estiloTarjeta(forma)` | Método estático `estiloTarjeta(modifier, forma)` | `Tarjetas.kt` |
| Propiedad de extensión | `val ColorCarpeta.tonos: List<Color> get() = when (this) { ... }` y luego `carpeta.color.tonos` | Método estático `tonosDe(color)` | `Tarjetas.kt` |
| Interfaz sellada | `sealed interface PedidoNombre { data class Nueva(...) : PedidoNombre; data class Renombrar(...) : PedidoNombre }` y un `when` sin `else` | `sealed interface ... permits ...` (Java 17) | `DialogosCarpeta.kt` |
| Conversión segura | `(pedido as? PedidoNombre.Renombrar)?.carpeta?.nombre.orEmpty()`: `as?` da `null` si no es de ese tipo | `instanceof` + cast + `if` | `DialogoNombreCarpeta` |
| `lateinit var` | `private lateinit var organizador: OrganizadorCarpetas`, se asigna en `@Before` | Campo sin valor inicial (`null` hasta asignarlo) | `OrganizadorCarpetasTest.kt` |
| Clase anónima | `object : ImageCapture.OnImageSavedCallback { ... }` | `new OnImageSavedCallback() { ... }` | `PantallaCamara.kt` |
| Spread de vararg | `MatOfPoint2f(*arreglo)` | Pasar el arreglo directamente | `DetectorBordes.kt` |
| Igualdad | `==` compara contenido, `===` compara referencia | `equals()` / `==` | `vistaPrevia !== original` |
| `associateWith` | `Filtro.entries.associateWith { ... }` arma un `Map` con cada elemento como clave | Un `HashMap` y un `for` que hace `put` | `Filtros.miniaturas` |
| Sin conversión numérica implícita | `Float * Double` da `Double`; hay que convertir a mano | `float` se convierte a `double` solo | `DetectorBordes.kt` (`areaMinima: Double`) |
| Parámetro sin usar | `{ _, pagina -> ... }` | Darle un nombre cualquiera | `PantallaRevision.kt` |
| Retorno con etiqueta | `return@ejecutar` | Sale solo de la lambda, no de la función | `EscanerViewModel.kt` |
| Función que devuelve una función | `fun percentiles(conteos): (Double) -> Int` y luego `percentil(0.5)` | Devolver una `Function<Double, Integer>` y llamar `.apply(0.5)` | `Mejorado.kt` |
| Tipo que puede ser nulo como respuesta | `fun curvaParaPapel(...): ByteArray?` devuelve `null` si no hay papel | Devolver `null` sin que el compilador obligue a revisarlo | `Mejorado.kt` |
| Funciones de nivel superior | `fun abrirPdf(...)` fuera de una clase | Método `static` en una clase utilitaria | `AccionesPdf.kt` |
| `internal` | Visible solo dentro del módulo | Más amplio que package-private | `OpenCv.kt` |

### Corrutinas (tareas asíncronas)

| Pieza | Qué hace |
|---|---|
| `suspend fun` | Función que puede pausarse sin bloquear el hilo. Solo se llama desde otra corrutina. |
| `viewModelScope.launch { }` | Lanza una corrutina que se cancela sola si el ViewModel se destruye. |
| `withContext(Dispatchers.Default) { }` | Ejecuta el bloque en un hilo para cálculos pesados (OpenCV) y vuelve con el resultado. |
| `Dispatchers.IO` | Hilos para leer y escribir archivos. |
| `CancellationException` | Así se cancela una corrutina. Nunca hay que "tragársela" en un `catch (e: Exception)`. |

En Java esto sería un `ExecutorService` + `Handler(Looper.getMainLooper())` para volver al hilo principal.

---

## 7. Conceptos de Jetpack Compose usados

| Concepto | Para qué | Dónde |
|---|---|---|
| `@Composable` | Función que describe cómo se ve la pantalla según el estado. Cuando el estado cambia, Compose la vuelve a ejecutar (recomposición). | Todas las pantallas |
| `mutableStateOf` / `mutableStateListOf` | Estado observable: al cambiar, se redibuja lo que lo lee. | ViewModels, pantallas |
| `remember { }` | Conserva un valor entre recomposiciones. | `estadoSnackbar`, diálogos |
| `rememberSaveable` | Como `remember`, pero sobrevive a que Android recree la Activity. | `permisoRechazado` |
| `LaunchedEffect(clave)` | Corrutina que corre al entrar a la pantalla o cuando cambia la clave. | Refrescar lista, Snackbar, pedir permiso |
| `DisposableEffect` | Código al entrar y limpieza (`onDispose`) al salir. | Encender y apagar la cámara, barra de estado |
| `LifecycleResumeEffect` | Código cada vez que la pantalla vuelve a primer plano. | Revisar el permiso al volver de Ajustes |
| `rememberUpdatedState` | Valor siempre actualizado dentro de lambdas de larga vida. | `EditorEsquinas` |
| `rememberLauncherForActivityResult` | Pedir permisos (reemplaza `onRequestPermissionsResult`). | Cámara, Descargas |
| `BackHandler` | Interceptar el botón "atrás"; con `enabled` se enciende solo cuando hace falta. | Cámara, Recorte, Revisión, Inicio (cerrar una carpeta) |
| `Modifier` | Cadena de tamaño, márgenes, clics, etc. **El orden importa** (`padding` antes o después de `background` da resultados distintos). | Todo |
| `Scaffold` | Esqueleto con barra superior, botón flotante, barra inferior y Snackbar. | Inicio, Recorte, Revisión |
| `LazyColumn` / `LazyVerticalGrid` | Listas que solo dibujan lo visible (como `RecyclerView`). | Inicio, Revisión |
| `AndroidView` | Insertar una vista clásica (`PreviewView`) en Compose. | Cámara |
| `Canvas` + `pointerInput` | Dibujo libre y gestos táctiles. | `EditorEsquinas` |
| `viewModel()` | Obtiene el ViewModel del dueño actual (Activity o destino de navegación). | `NavegacionApp`, `PantallaInicio` |
| `produceState` | Estado que se llena con una corrutina (por ejemplo, cargar una imagen). | `VisorPagina`, miniaturas de `PantallaInicio` |
| `FlowRow` | Como `Row`, pero cuando no caben más elementos sigue en una fila nueva. | Colores de carpeta |
| `ModalBottomSheet` | Panel que sube desde abajo sobre la pantalla; `rememberModalBottomSheetState` controla si está abierto y `hide()` lo baja con animación. | "Mover a…" en `DialogosCarpeta.kt` |
| `FocusRequester` | Pone el foco (y el teclado) en un campo de texto desde el código. | Diálogo del nombre de carpeta |
| `rememberCoroutineScope` | Lanza una corrutina desde un clic (fuera de la composición) que se cancela si la pantalla desaparece. | Compartir una carpeta, cerrar el panel |
| `DropdownMenu` + `DropdownMenuItem` | Menú que se despliega junto a un botón; se muestra mientras su estado `expanded` sea `true`. | Menú de las tarjetas de `PantallaInicio` |
| `Crossfade` | Cambia de un contenido a otro con un fundido cuando cambia su valor. | Miniatura de las tarjetas de `PantallaInicio` |
| `dropShadow` / `innerShadow` | Sombras con forma, color, difuminado y desplazamiento propios: `dropShadow` por fuera (detrás) e `innerShadow` por dentro (pegada a los bordes). Con color blanco sirven como brillo. | Tarjetas de `PantallaInicio` |
| `Dialog` | Ventana encima de la pantalla actual; con `usePlatformDefaultWidth = false` ocupa toda la pantalla. | `VisorPagina` |
| `detectTransformGestures` / `detectTapGestures` | Pellizcar, arrastrar y doble toque. | `ImagenConZoom` |
| `selectable` + `selectableGroup` | Opciones de las que se elige una (como botones de radio), con su significado para TalkBack. | `PantallaFiltros` |
| `graphicsLayer` | Escala, mueve y cambia la transparencia de lo dibujado sin volver a medir la pantalla (rápido para zoom y animaciones). Si el valor se lee **dentro** de su bloque `{ }`, un cambio solo vuelve a dibujar, sin recomponer. | `ImagenConZoom`, `LogoAnimado`, `PantallaBienvenida` |
| `Animatable` | Un valor que se anima con `animateTo(...)`, una función `suspend`; varias llamadas seguidas forman una secuencia. | `PantallaBienvenida` |
| `rememberInfiniteTransition` | Animación que se repite sin fin (ida y vuelta con `RepeatMode.Reverse`). | `DeslizarParaEscanear`, `CapaCreandoPdf` |
| `AnimatedVisibility` | Mostrar u ocultar algo con animación (`fadeIn`, `fadeOut`). | `PantallaRevision`, `PantallaCamara` |
| `Animatable` | Un número que se anima hacia un destino con `animateTo` o salta con `snapTo`, desde una corrutina. | `PantallaCamara` (`ContornoHoja`) |
| `repeatOnLifecycle` | Corre un bloque solo mientras la pantalla está en cierto estado (aquí `RESUMED`) y lo cancela al salir. | `PantallaCamara` |

---

## 8. Compilar, instalar y probar

Desde Android Studio basta con **Run**. Desde la terminal (PowerShell o Git Bash) hay que usar el Java que trae Android Studio:

```bash
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"   # Git Bash
./gradlew assembleDebug        # APK en app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # pruebas de LogicaPuraTest
./gradlew lintDebug            # reporte en app/build/reports/lint-results-debug.html
```

En PowerShell: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` y luego `.\gradlew assembleDebug`.

Si el APK sale más grande de lo normal (~44 MB), conviene `./gradlew clean assembleDebug`: el empaquetado incremental puede dejar espacio libre al reemplazar librerías.

### Probar en un celular (por ejemplo Motorola)

1. **Ajustes → Acerca del teléfono →** tocar 7 veces **Número de compilación** (activa las Opciones de desarrollador).
2. **Ajustes → Sistema → Opciones de desarrollador → Depuración por USB:** activar.
3. Conectar por USB y aceptar el diálogo "¿Permitir depuración USB?".
4. Comprobar la conexión y luego instalar y abrir:
   ```bash
   adb devices
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell am start -n com.fabio.escanerpdf/.MainActivity
   ```
5. Errores en vivo: `adb logcat -b crash` o, en Android Studio, la ventana **Logcat** filtrando por `com.fabio.escanerpdf`.

`adb` está en `C:\Users\<usuario>\AppData\Local\Android\Sdk\platform-tools\`.

**Qué revisar en el celular real:**
- La foto sale de ~12 MP: en Logcat buscar `ImageCapture` → `resolution=`.
- Tiempo de "Listo" (enderezar 12 MP) en el celular más básico.
- Detección de bordes con una hoja sobre una mesa oscura.
- Hoja horizontal con el celular acostado: debe salir derecha.
- Compartir por WhatsApp y abrir en el visor de PDF.

---

## 9. Seguridad y privacidad

La app maneja fotos de documentos de estudiantes (tareas, carnés, notas), así que se revisó qué datos salen del celular y qué puede tocar otra app.

### Lo que protege a los estudiantes

| Tema | Cómo está |
|---|---|
| **Internet** | La app no tiene el permiso `INTERNET` (`tools:node="remove"` lo borra aunque una librería lo pida). Android no le deja abrir ninguna conexión: nada sale del celular por la app. |
| **Permisos** | Solo `CAMERA`, pedido al entrar a la cámara. El sonido de la bienvenida no necesita permisos. `WRITE_EXTERNAL_STORAGE` solo existe en Android 9 o menos, para "Descargar". Sin ubicación, contactos, micrófono ni archivos del usuario. **Importar** usa el selector de fotos del sistema: la app solo recibe las fotos que el estudiante elige, sin permiso de galería. |
| **Dónde quedan los archivos** | En la carpeta privada de la app (`files/` y `cache/`): otras apps no pueden leerla. |
| **Compartir y Abrir** | El `FileProvider` solo expone `files/pdfs/`, nunca las fotos. Cada vez da permiso de **solo lectura** de **un** PDF a la app que el usuario elige (`FLAG_GRANT_READ_URI_PERMISSION`), y no está exportado (`exported="false"`): ninguna app puede pedirle archivos por su cuenta. |
| **Datos ocultos en el PDF** | Revisado en un PDF real del OPPO: sin autor, sin fechas, sin programa creador, sin archivos adjuntos ni JavaScript. La foto de adentro **no tiene EXIF**: ni ubicación GPS ni modelo del celular (OpenCV guarda un JPEG limpio). La cámara tampoco guarda la ubicación (no se usa `setLocation`). |
| **Copia de seguridad** | Apagada hacia Google Drive. La portada promete "tus documentos se quedan en tu celular, sin internet", y la copia automática de Android los habría subido a la nube. Solo se copian los PDFs al pasar los datos a un celular nuevo. |
| **Fotos olvidadas** | Las fotos y páginas a medio escanear se borran al empezar otro documento y al abrir la app. Las fotos importadas son copias en `cache/capturas` que se borran al procesarlas, omitirlas o cancelar; la foto original de la galería no se toca. Su EXIF (que puede traer la ubicación GPS) no llega al PDF, porque la página se guarda con OpenCV, sin EXIF. |
| **Nombres de archivo** | `limpiarNombre` impide salir de la carpeta (`/`), disfrazar la extensión con caracteres invisibles y crear archivos ocultos. Los nombres de las carpetas pasan por la misma limpieza. |
| **Pantallas expuestas** | En la versión de Play Store (release) solo `MainActivity` está exportada (tiene que estarlo para abrirse desde el ícono) y no lee datos de quien la abre. Las pantallas de prueba de Compose (`PreviewActivity`) solo existen en la versión debug (`debugImplementation`). |
| **Registros (logs)** | La app no escribe nada en el registro del sistema, así que no filtra nombres de documentos. |

### BouncyCastle, quitado

PdfBox trae BouncyCastle 1.72, una librería de cifrado de 2022:
- Tiene fallas de seguridad públicas (CVE) corregidas en versiones posteriores.
- Incluye un `TrustManager` que acepta cualquier certificado (el aviso de lint `TrustAllX509TrustManager`). Google Play revisa los APK buscando eso y puede rechazar la app o bloquear actualizaciones.
- Como la app no tiene internet, nada de eso se podía aprovechar. Pero tampoco se usaba: en PdfBox solo dos clases la necesitan, `PublicKeySecurityHandler` y `SecurityProvider`, y son para **cifrar PDFs con certificados**, cosa que la app nunca hace.
- Por eso `app/build.gradle.kts` la excluye (`exclude(group = "org.bouncycastle")`). Se comprobó en el emulador que crear PDFs en Color y en Fax (B/N) sigue funcionando, y el APK pesa ~700 KB menos.

### Lo que depende del usuario

- **"Descargar"** copia el PDF a la carpeta pública `Download/EscanerPDF`: ahí lo ven el explorador de archivos y la computadora al conectar el celular. Borrarlo en la app no borra esa copia.
- **Compartir** envía el PDF a la app elegida (WhatsApp, Gmail, Drive…). Desde ese momento lo cuida esa app.

### Antes de subir a Play Store

1. **Firma:** *Build → Generate Signed App Bundle / APK → Android App Bundle* (Play pide `.aab`). Android Studio crea una **llave de subida** (`.jks`):
   - Guárdala fuera del proyecto, con copia de respaldo y la contraseña anotada en un lugar seguro.
   - `.gitignore` ya ignora `*.jks`, `*.keystore` y `keystore.properties`: **nunca** debe llegar a GitHub. Con esa llave cualquiera podría publicar una versión falsa de la app.
   - Activa **Play App Signing** (viene por defecto): Google guarda la llave final, y si pierdes la de subida se puede reemplazar.
2. **Política de privacidad:** Play pide un enlace público. Puede ser corta: la app usa la cámara solo para escanear; las fotos y PDFs se guardan en el celular; no hay internet, cuentas, anuncios ni rastreo; nada se envía al desarrollador.
3. **Formulario "Seguridad de los datos"** (*Data safety*): la app **no recopila** ni **comparte** datos. Lo que el usuario comparte por su cuenta con el botón Compartir no cuenta como "compartir" del desarrollador.
4. **Público objetivo:** si la app es para menores de 13 años, aplica la política de Familias de Google Play (la app ya la cumple: sin anuncios, sin cuentas y sin recolección de datos).
5. **Versión:** subir `versionCode` en cada publicación.

---

## 10. Limitaciones conocidas

### targetSdk 36

`targetSdk` le dice a Android "esta app conoce y acepta los cambios de comportamiento hasta esta versión". Con 36 (Android 16), en un celular con Android 17 el sistema aplica modos de compatibilidad para los cambios que trajo la 17. Como los celulares objetivo llegan hasta Android 16, 36 es el valor correcto. Lint avisa *"Not targeting the latest versions"* solo porque ya existe el SDK 37; subirlo exigiría revisar los cambios de Android 17 y probar en un celular con esa versión.

### Fax (blanco y negro): equilibrios

> **Texto dentro de recuadros** (formularios, registros civiles): Fax lo borraba por un error al buscar los núcleos oscuros; ya está corregido (sección 5.4, `RETR_LIST`).
>
> **Texto impreso en gris sobre papel con mucho grano** (kraft, reciclado): Fax todavía puede borrarlo, porque ahí exige un núcleo tan oscuro como el que quita los poros. Para esos documentos está **Mejorado**, que viene marcado por defecto. La regla del núcleo no se tocó para no traer de vuelta las manchas.

El corte local compara cada píxel con la tinta y el papel de su alrededor. Con texto funciona muy bien, pero dentro de una zona oscura **más grande que ese alrededor** no hay papel cerca, el contraste es bajo y el centro quedaría blanco (solo se verían los contornos). Por eso `BlancoYNegro` agrega una regla para "zonas oscuras" (sección 5.4). Lo que todavía puede pasar:

- **Grises decorativos** (curvas, sombreados) pueden salir rellenos con algunos puntitos blancos, o con manchas si quedan detrás del texto.
- **Texto muy claro** (lápiz suave, impresión gris muy tenue) puede salir con trazos cortados. Bajar `CONTRASTE_MINIMO` lo recupera a cambio de más ruido; subir `FRACCION_BORDE` engruesa el texto.
- **Lápiz muy suave sobre papel con mucho grano** (kraft): ahí se exige un núcleo más oscuro, y un trazo muy claro puede borrarse completo. Bajar `VECES_RUIDO_NUCLEO` lo recupera a cambio de más motas.
- **Motas realmente oscuras** (una fibra negra, una gota de tinta) se conservan, porque son tan oscuras como la tinta.
- **Fotos o dibujos** dentro de la hoja se ven como alto contraste, no como fotografía.
- **Imágenes importadas pequeñas** (por ejemplo, un JPG de WhatsApp): Fax las agranda antes de pasar a blanco y negro, así que se leen bien, pero no puede recuperar el detalle que la imagen no tiene. Las letras salen algo más gruesas que en el original. Para documentos digitales, **Mejorado** o **Escala** los dejan más parecidos al original.

### Velocidad en el Moto g22

Procesar una página de 12 MP en el Moto g22 (gama baja) tardaba 16,4 s con el umbral gaussiano y la interpolación cúbica. Con el umbral por promedio y la interpolación lineal bajó a 0,9 s; el corte local tiene un costo parecido, y el umbral según el ruido agrega poco porque se calcula a media resolución y por bloques. `conservarConNucleo` hace un `floodFill` por mancha; en el OPPO A60 el blanco y negro completo tarda 0,2–0,7 s por página (ver sección 5.4).

### Otras

- **Detección automática:** necesita que la hoja se distinga del fondo, en brillo o en color, y ocupe al menos el 15% de la foto. Si la hoja se sale de la foto por varios lados, aparece el rectángulo por defecto y se ajusta a mano.
- **Área azul en vivo:** busca la hoja como la mancha **clara** más grande. Una hoja blanca sobre una mesa blanca, o una hoja oscura sobre un fondo claro, no se distingue; el área no aparece, pero igual se puede tomar la foto y ajustar los puntos. Cada vuelta (copiar la vista previa, buscar y esperar 80 ms) es corta; lo más lento es copiar la vista previa, que se hace en el hilo principal. En el emulador cada búsqueda tarda segundos, porque OpenCV corre traducido; ahí no sirve para juzgar la velocidad.
- **La sesión vive en memoria:** si Android cierra la app en segundo plano a mitad de un escaneo, las páginas no terminadas se pierden (Recorte muestra "La foto ya no está disponible").
- **Emulador:** su cámara virtual da solo 1280x960 y OpenCV corre traducido de ARM a x86 (lento). Sirve para probar el flujo, no la calidad.
- **Tamaño del APK (~44 MB):** OpenCV ocupa ~17 MB comprimido (dos arquitecturas).
- **Tipografía del celular:** el resto de los textos (botones, mensajes, nombres de los PDF) usa la tipografía del sistema. Si el usuario la cambia en su celular, esos textos cambian también. Es lo normal en Android y ayuda a quien eligió una letra más legible. Solo el nombre de la app es fijo, porque es parte del logo.
- **Avisos de lint que quedan, y por qué no importan:**

  | Aviso | Por qué |
  |---|---|
  | Versiones nuevas de librerías | Informativo. |
  | `ChromeOsAbiSupport` | No apuntamos a Chromebooks. |
  | Colores sin usar en `colors.xml` | Vienen de la plantilla. |

---

## 11. Pendientes e ideas

- [x] **Ícono de la app** con el logo de Illustrator, pantalla de bienvenida animada y espera al crear el PDF (ver 5.8).
- [x] **Probar en Motorola** (Moto g22, Android 12): foto vertical, 12 MP, B/N y zoom.
- [x] **Revisión de seguridad y privacidad** (ver sección 9).
- [ ] **Publicar en Play Store:** firmar un `.aab`, política de privacidad y formulario de seguridad de los datos (ver sección 9).
- [x] **B/N mejorado:** normalización del fondo + corte local entre tinta y papel + umbral para zonas oscuras.
- [x] **Papel reciclado, sombras y poca luz** (OPPO A60): umbral según el ruido, núcleo oscuro y detección de bordes por regiones.
- [x] **Filtros Color y Gris de vuelta**, en resolución completa e interpolación cúbica.
- [x] **Filtro Mejorado** (corrige la luz sin borrar el texto gris), por defecto. Nombres nuevos: Color, Escala, Fax y Mejorado.
- [x] **Importar fotos desde la galería** (hasta 20, sin permisos; HEIC, PNG y fotos enormes incluidas).
- [x] **Fax con imágenes pequeñas:** se agrandan antes de pasar a blanco y negro, para que las letras no salgan empastadas.
- [x] **8 puntos de ajuste** en el recorte (esquinas y lados), **Rotar** a la izquierda y a la derecha y **Sin recortar**.
- [x] **Pantalla de filtros aparte**, con la página final en resolución real, zoom y miniaturas de los 4 filtros.
- [ ] Deslizadores de brillo y contraste en la pantalla de filtros (opcional, como en la referencia).
- [x] **Detección de la hoja en vivo** en la cámara (área azul y "Mantén la cámara fija").
- [x] **Versión 1.2** (`versionCode` 3).
- [x] **Tarjetas nuevas en Inicio:** miniatura de la primera página (guardada en disco para que salga al instante), azul oscuro al 70% con sombra y menú con Compartir, Descargar y Borrar. Cerrar y la perilla con el mismo degradado, la bienvenida más oscura, los botones principales un poco más oscuros, el fondo de Inicio en degradado de blanco a gris claro, sombra de las tarjetas más marcada, ícono de la app y bienvenida más oscuros, paso suave de la pantalla del sistema a la bienvenida y sonido al aparecer el "+". Tarjetas con estilo de vidrio en relieve: brillo arriba a la izquierda, sombra abajo a la derecha y bisel por dentro.
- [x] **Carpetas** para ordenar los PDF: crear, abrir, renombrar, cambiar de color (7 colores), compartir y borrar; mover PDFs entre carpetas; escanear dentro de una carpeta; Descargar respeta la carpeta.
- [ ] Seleccionar varios PDF a la vez para moverlos, compartirlos o borrarlos juntos.
- [ ] Elegir el orden de la lista ("Más nuevos primero", por nombre…).
- [ ] Girar una página 90° desde Revisión.
- [ ] Reordenar páginas.
- [ ] Botón de flash o linterna para aulas con poca luz.
- [ ] Tipografía propia para toda la app (un archivo `.ttf` con licencia libre en `res/font`, por ejemplo Inter o Nunito), si se quiere que ningún texto cambie con la tipografía del celular.
- [ ] Release con R8 (`isMinifyEnabled = true`) para reducir el APK (requiere reglas `-keep` para OpenCV y PdfBox).
