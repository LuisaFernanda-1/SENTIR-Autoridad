# SENTIR – Módulo Autoridad / Organización

App móvil para que la autoridad (alcaldía, CMGRD) consulte la información consolidada de las
emergencias de Ocaña, vea las zonas afectadas en un mapa, entienda **por qué** cada una tiene
gravedad alta, media o baja y genere reportes en PDF o CSV.

**Integrantes:** Luisa Fernanda Ovallos Carrascal · Geily Nathalia Duran Torrado

> **API en uso:** la app consume la API del equipo SOA desplegada en Vercel:
> `https://sentir-tawny.vercel.app/` (documentación en `/docs`). La carpeta `sentir-api` es la **API de pruebas**
> con los mismos endpoints, para desarrollar sin internet: para usarla, cambiar `URL_BASE` en
> `datos/SentirApi.kt` por `http://10.0.2.2:8000/`.

El proyecto tiene dos partes:

| Carpeta | Qué es | Tecnologías |
|---|---|---|
| `sentir-api/` | La API REST (backend) | Python, FastAPI, SQLAlchemy, SQLite o PostgreSQL, fpdf2 |
| `sentir-app/` | La app Android (frontend) | Kotlin, Jetpack Compose, Material 3, Retrofit, osmdroid |

```
App Android  ──HTTP + JSON──►  API FastAPI  ──SQL──►  Base de datos
 (Retrofit)   ◄──────────────   (valida token,        (SQLite / PostgreSQL)
                                 calcula gravedad)
```

---

## 1. Correr la API

Requisitos: Python 3.10 o superior.

```bash
cd sentir-api
pip install -r requirements.txt
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

- La primera vez crea la base de datos `sentir.db` con datos de ejemplo.
- Documentación interactiva (para probar los endpoints): http://localhost:8000/docs
- Usuario de prueba: `gestion.riesgo@ocana.gov.co` / `sentir2026`

**Usar PostgreSQL en vez de SQLite:** crear la base `sentir` y antes de correr uvicorn:

```bash
# Windows (PowerShell)
$env:DATABASE_URL="postgresql://postgres:TU_CLAVE@localhost:5432/sentir"
# Linux / Mac
export DATABASE_URL="postgresql://postgres:TU_CLAVE@localhost:5432/sentir"
```

### Endpoints

| Método | Ruta | Para qué |
|---|---|---|
| POST | `/auth/login` | Inicia sesión y devuelve el token |
| GET | `/inicio` | Número de emergencias activas y reportes |
| GET | `/emergencias?gravedad=&buscar=` | Lista de emergencias activas (más graves primero) — **endpoint de la guía** |
| POST | `/emergencias` | Registra una emergencia nueva con su ubicación — **endpoint de la guía** |
| GET | `/emergencias/{id}/ubicacion` | Emergencia con su ubicación y sus zonas — **endpoint de la guía** |
| GET | `/emergencias/{id}/resumen` | Panorama consolidado con los motivos de la gravedad |
| GET | `/zonas?emergenciaId=&gravedad=` | Zonas con coordenadas (lista y mapa) |
| GET | `/zonas/{id}` | Detalle de una zona |
| GET | `/gravedad/criterios` | Tabla del criterio de gravedad |
| POST | `/reportes` | Genera un reporte (PDF o CSV) |
| GET | `/reportes?emergenciaId=` | Reportes anteriores |
| GET | `/reportes/{id}/archivo` | Descarga el archivo del reporte |

Todos, menos el login y los criterios, piden el encabezado `Authorization: Bearer <token>`.

---

## 2. Correr la app

1. En Android Studio: **New Project → Empty Activity**.
   - Name: `SENTIR`
   - Package name: `com.ufpso.sentir` (importante, así no hay que cambiar nada)
   - Minimum SDK: API 24
2. Abrir `app/build.gradle.kts` y pegar dentro de `dependencies { }` las líneas de
   `sentir-app/app/DEPENDENCIAS_build.gradle.kts.txt`. Clic en **Sync Now**.
3. Reemplazar `app/src/main/AndroidManifest.xml` por el de esta carpeta
   (si el tema del proyecto no se llama `Theme.SENTIR`, dejar el nombre que traía).
4. Copiar `res/drawable/ic_marcador.xml` en la carpeta `res/drawable` del proyecto.
5. Borrar el `MainActivity.kt` y la carpeta `ui/theme` que creó Android Studio y copiar
   todo lo que hay en `sentir-app/app/src/main/java/com/ufpso/sentir/`.
6. En `app/build.gradle.kts` dejar **`targetSdk = 36`**. Con `targetSdk = 37` (Android 17) el sistema
   bloquea por defecto el acceso a la red local y la app no puede llegar a la API en `10.0.2.2`.
7. Con la API corriendo, ejecutar la app en el emulador (▶ Run).

> La app se conecta a `http://10.0.2.2:8000/`, que es el computador visto desde el emulador.
> En un celular real hay que cambiar `URL_BASE` en `datos/SentirApi.kt` por la IP del
> computador (por ejemplo `http://192.168.1.10:8000/`) y estar en la misma red Wi-Fi.

### Estructura

```
com.ufpso.sentir
├── MainActivity.kt            Navegación entre pantallas (NavHost)
├── datos/
│   ├── Modelos.kt             Clases con los datos que llegan de la API
│   ├── SentirApi.kt           Endpoints con Retrofit, token y mensajes de error
│   ├── SentirRepositorio.kt   Repository: único punto de acceso a los datos
│   └── Descargas.kt           Descarga de reportes con DownloadManager
└── ui/
    ├── tema/Tema.kt           Colores
    ├── componentes/
    │   ├── Componentes.kt     Chip de gravedad, barras, hoja "¿Qué significa?"
    │   ├── Estados.kt         Cargando / Sin conexión / Sin datos
    │   └── Mapa.kt            Mapas de OpenStreetMap (ver zonas y elegir un punto)
    ├── viewmodel/             Un ViewModel por pantalla (estado y lógica)
    └── pantallas/             Login, Inicio, Emergencias, Registrar, Ubicación, Panorama,
                               Mapa, Zonas, Detalle de zona, Reportes, Reporte generado

Arquitectura MVVM: Pantalla (Compose) → ViewModel → Repository → Retrofit → API
```

---

## 3. Flujo de la app

1. **Iniciar sesión** → *Ingresar*
2. **Inicio** → *Ver emergencias activas*, *Registrar emergencia* o *Ver mapa general*
3. **Emergencias activas** (buscar y filtrar por gravedad) → tocar una emergencia, o *Registrar (+)*
   - **Registrar emergencia** (formulario + tocar el mapa) → **Ubicación de la emergencia**
4. **Panorama consolidado**
   - *¿Qué significa?* → tabla del criterio de gravedad
   - *Ver ubicación de la emergencia* → **Ubicación**
   - *Ver mapa completo* → **Mapa general** → tocar marcador → *Ver detalle de la zona*
   - *Ver todas las zonas afectadas* → **Zonas afectadas** → tocar una zona
   - *Generar reporte de esta emergencia* → **Reportes**
5. **Detalle de zona** → *Volver al panorama*
6. **Reportes** (pasos 1 a 4) → *Generar reporte* → **Reporte generado** → *Descargar*
7. **Reportes anteriores** → *Descargar*

Cualquier pantalla que consulta la API muestra **Cargando**, **Sin conexión (Reintentar)** o
**Sin datos** según el caso.

---

## 4. ¿Cómo se calcula la gravedad?

La calcula la API, no la app, y siempre devuelve los motivos.

| Criterio | Alta | Media | Baja |
|---|---|---|---|
| Personas afectadas | Más de 100 | De 21 a 100 | 20 o menos |
| Heridos, desaparecidos o fallecidos | Hay desaparecidos o fallecidos | Solo hay heridos | Ninguno |
| Recursos cubiertos | Menos del 50 % | Del 50 % al 80 % | Más del 80 % |

- La **zona** toma el nivel más alto que cumpla en cualquiera de los tres criterios.
- La **emergencia** toma el nivel de su zona más grave.

Ejemplo: La Vega es **alta** porque tiene 482 personas afectadas, 3 desaparecidos y solo el
40 % de los recursos cubiertos.
