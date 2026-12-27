# Changelog

Todos los cambios notables de este proyecto se documentan en este archivo.

El formato sigue (aproximadamente) [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). El versionado **no** es SemVer estricto: `versionName` sigue un esquema aproximado `MAJOR.MINOR.PATCH` a criterio del mantenedor, y `versionCode` es un entero secuencial que sube en 1 en cada release — ambos se bumpean manualmente en `gradle/libs.versions.toml` (`projectVersionName`/`projectVersionCode`). No hay automatización de versionado todavía (ver `README.md` → sección Versionado).

## [Unreleased]

## [1.4.0] - 2026-12-27 (versionCode 14)

### Added
- **Compartir resultado**: al aprobar un simulacro, un botón comparte la categoría y el puntaje con un enlace que abre la tienda de quien lo recibe, App Store en iPhone y Google Play en Android (`https://nekodojo.app/apps/mtcquiz/download`).

### Changed
- **Moto y mototaxi usan el balotario que el MTC aprobó en 2020** (Resolución Directoral 004-2020-MTC/18) en lugar del de 2017: B-IIA y B-IIB pasan de 204 a 200 preguntas, y B-IIC de 244 a 208, con sus señales y su PDF. B-IIA y B-IIB tienen las mismas preguntas porque el MTC aprobó un solo balotario para las dos. El historial se conserva; "Errores frecuentes" ya no lista preguntas que salieron de su banco.
- La app se llama **Simulacro MTC** bajo el ícono (antes "Examen Brevete Perú") y en Inicio (antes "Examen Brevete"), que es como la busca la gente.
- El pedido de valoración aparece desde el primer simulacro aprobado; antes esperaba al segundo. Sigue siendo como máximo una vez cada 120 días.

### Fixed
- "Compartir app" enviaba siempre el enlace de Google Play, que no le sirve a quien tiene iPhone.

## [1.3.0] - 2026-12-09 (versionCode 13)

Rediseño de la navegación y de las pantallas principales, igual que en iOS.

### Added
- **Barra de pestañas Inicio · Progreso · Ajustes** en lugar del menú de configuración. Progreso junta Estadísticas, Historial y Errores frecuentes en un selector segmentado.
- Inicio: tarjeta "Continuar" con el último simulacro, racha de días practicando y categorías agrupadas por clase.
- Detalle: fichas con las preguntas, la duración y el porcentaje para aprobar del simulacro. El ícono de la barra superior abre Personalización, y al volver las fichas muestran los valores nuevos.
- Resultado: tres acciones (Revisar respuestas, Otro simulacro, Volver al inicio), hoja con cada respuesta y la correcta, y el banner de AdMob abajo (oculto para premium).
- **Pedido de valoración en Google Play** (In-App Review API) en la pantalla de resultado: solo tras un simulacro aprobado, desde la segunda aprobación y como máximo una vez cada 120 días. Mismas reglas que iOS.

### Changed
- Simulacro: las opciones muestran con borde y color si son la elegida, la correcta o la incorrecta, y salir pide confirmación.
- "Errores frecuentes" (antes "Revisar errores") explica sobre la lista qué preguntas aparecen y que se descartan deslizando.

### Fixed
- El verde de "Aprobado" se lee bien sobre fondos claros.

## [1.2.7] - 2026-11-23 (versionCode 12)

### Changed
- Términos y condiciones y la política de privacidad se abren en el nuevo dominio: `https://nekodojo.app/apps/mtcquiz/terms` y `https://nekodojo.app/apps/mtcquiz/privacy` (antes `gonzalo-lozg.me`).
- Solo debug: `./gradlew installDebug -Pmtc.showAds=false` oculta todos los anuncios, para pruebas internas y capturas de tienda. Release siempre muestra anuncios.
- Crashlytics y Analytics solo reportan desde builds release, como en iOS: los fallos y eventos de los builds debug (desarrollo y pruebas) ya no llegan a Firebase.

### Fixed
- Estadísticas: una categoría con una sola evaluación dice "1 evaluación" en singular.
- Inicio: "Prepárate para tu evaluación" con tilde.

## [1.2.6] - 2026-11-16 (versionCode 11)

### Added
- **Interruptor remoto de la oferta Premium** con Firebase Remote Config (parámetro booleano `premium_enabled`, `true` por defecto). En `false` se ocultan el ícono premium de la Home, la fila "Hazte Premium" de Configuración, el diálogo de upsell después de un anuncio (Detail y PDF) y el paywall, que se cierra solo si ya estaba abierto. Solo apaga la oferta: quien ya pagó sigue siendo premium, sin anuncios y con su fila "Premium ✓". Sin red o antes del primer fetch rige el valor por defecto local. La app consulta Remote Config al iniciar (en release, como máximo una vez por hora), así que el cambio llega en el siguiente arranque.
- **Consentimiento de anuncios con UMP** (User Messaging Platform de Google, `user-messaging-platform` 3.2.0): al abrir la app se pide el consentimiento donde la ley lo exige (EEA, Reino Unido, Suiza) y el SDK de AdMob arranca solo cuando UMP permite pedir anuncios; antes arrancaba en `Application.onCreate()` sin consentimiento. Banners e intersticiales no se cargan hasta entonces. En esas regiones, Configuración muestra "Privacidad de anuncios" para cambiar la elección. Para probarlo fuera de Europa: `./gradlew installDebug -PumpDebugGeography=EEA` (solo debug).
- **Banner en la pantalla de Estudio**, intercalado cada 10 preguntas. El intervalo se cambia desde Firebase Remote Config con el parámetro numérico `study_banner_interval` (0 lo apaga; menos de 5 sube a 5). No aparece para usuarios premium ni mientras se busca, reserva su alto antes de cargar para que la lista no salte, y cada banner se pide una sola vez por visita aunque se haga scroll de ida y vuelta. El contador "x/N" sigue contando solo preguntas. Usa la misma unidad de AdMob que los demás banners (`ADMOB_STUDY_BANNER_ID`) hasta que tenga una propia.
- **Descarga de PDF con anuncio de recompensa**: al tocar Descargar aparece "Descarga gratis con un anuncio" (ver anuncio, ir a Premium si la oferta está activa, o cancelar). Se descarga al ganar la recompensa; si el usuario cierra el anuncio antes, no se descarga y se le avisa. Si no hay anuncio listo (premium, sin consentimiento, sin red o sin inventario) se descarga directo: un PDF nunca queda bloqueado.

### Changed
- La descarga de PDF ya no muestra un intersticial cada 3 descargas: lo reemplaza el anuncio de recompensa en cada descarga. Se eliminó el contador de descargas que usaba esa regla.

## [1.2.5] - 2026-11-13 (versionCode 10)

### Changed
- **Upgrade del build a Gradle 9.9.1 y AGP 9.5.1** con el Kotlin integrado de AGP (KSP 2.3.13, Hilt 2.60.1, ktlint 1.x con estilo `android_studio`). Sin cambios visibles para el usuario; R8 pasa a su modo estricto de reglas de keep, y Firebase necesitó reglas propias para conservar los constructores de sus `ComponentRegistrar` (sin ellas el release se cerraba al abrir).

### Fixed
- B-IIA, B-IIB y B-IIC, preguntas 13 a 15 (señales en imagen): las opciones decían el tipo de cada señal —"(informativa de ruta)", "(reguladora)", "preventiva"—, justo lo que la pregunta evalúa. El PDF solo trae las imágenes; ahora el texto describe lo que se ve en cada señal sin clasificarla. Las respuestas no cambian.
- La pantalla de Estudio de A-IIIB y A-IIIC podía cerrarse sola al buscar: esos bancos repiten ids (el PDF reinicia la numeración en su segunda tabla) y la lista usaba el id como clave, así que dos resultados con el mismo id en pantalla —buscar "asiento" en A-IIIB— rompían la lista. Ahora la clave es la posición de la pregunta en el banco.
- "Revisar errores" mezclaba preguntas distintas que compartían número: la 5 de A-I con la 5 de B-IIC, o las dos 63 de A-IIIB. Sumaba sus fallos en una sola entrada y, al descartarla, ocultaba esa pregunta en todos los bancos. Ahora cada error se identifica por banco, número y texto. Los descartes hechos antes de esta versión dejan de aplicarse (no se podía saber a qué pregunta se referían).
- Una respuesta verificada se perdía si el tiempo se acababa antes de pulsar "Siguiente": ahora se registra al pulsar "Verificar", como en iOS.
- Textos alineados con iOS: "Términos y condiciones" (antes "Términos & Condiciones") y el diálogo de tiempo agotado ("Tiempo finalizado", "La evaluación se ha finalizado").
- Las pantallas de Términos y de Política de privacidad ahora muestran su título.
- Etiquetas de accesibilidad: el ícono de menú de Detail decía "Add Task" y el botón de descarga del PDF "Download".

## [1.2.4] - 2026-08-07 (versionCode 9)

### Added
- 39 preguntas nuevas en el banco B-IIC (ids 205–243). `CLASE_B_IIC.pdf` trae dos tablas numeradas y solo se había extraído la primera, así que faltaba entera la sección de materias específicas. La fila Nº28 de esa tabla queda fuera a propósito: en el PDF no tiene cuarta opción ni respuesta.
- `audit_questions.py`: audita los nueve bancos contra su balotario — estructura, presencia de cada título y opción en el PDF, y la letra de respuesta leída directamente de la columna RESPUESTA. No reutiliza los scripts de extracción, para que un fallo del extractor no pueda esconderse en su propia auditoría.
- `audit_images.py`: comprueba píxel a píxel que cada `.webp` sea la imagen que imprime su fila del PDF, y no la de otra pregunta.

### Fixed
- 111 campos de los bancos que no coincidían con su balotario. B-IIA concentra la mayoría: 13 respuestas que contradecían al PDF —"No respetar los límites de velocidad" estaba marcada como falta Grave cuando el balotario dice Muy Grave, y el límite en caminos rurales como 40 km/h cuando dice 60—, más 56 opciones y 5 títulos.
- Opciones truncadas en A-IIB y A-IIIA: a la opción c de la 85 le faltaba la segunda mitad ("para los asientos posteriores no hay restricción"), y a la a de la 90 y la 159 el final de la frase.
- Opción d de la pregunta 8 en B-IIB y B-IIC: arrastraba pegado el texto de la opción c de otra pregunta.
- Opción d de la 148 en B-IIA: decía que los elementos añadidos a la placa deben ser "del mismo color", cuando el balotario dice justo lo contrario.

## [1.2.3] - 2026-09-06 (versionCode 8)

### Added
- Cobertura de tests para el flujo completo de compra premium (`PremiumRepositoryImpl`: `loadAvailablePlans`, `launchSubscription`, listener de compras, restauración) y para `ConfigurationScreenViewModel`/`MainViewModel`, que no tenían tests.
- `ktlintCheck` corriendo por primera vez en CI (el plugin estaba declarado pero nunca aplicado a ningún módulo).
- Cache de Gradle y badge de estado de CI en el README.
- Workflow de deploy manual a Google Play (Internal Testing) — `workflow_dispatch` únicamente, con spec y plan de implementación documentados.
- Snackbar con acción "Abrir" al descargar el PDF del temario, para abrirlo directamente en un visor externo.
- Zoom básico (pellizcar) en el visor de PDF, por página, con doble tap para resetear.
- Opción "Compartir app" en Configuración (comparte el link de la ficha de Play Store).
- Opción "Política de privacidad" en Configuración, con pantalla WebView propia (`PrivacyScreen`).
- Informe de cobertura HTML unificado con Kover, que agrega los 27 módulos en `app` (`./gradlew :app:koverHtmlReport`). Es informativo: no hay umbral mínimo que rompa el build.
- Firebase Performance Monitoring en release y LeakCanary en debug, para detectar regresiones de arranque y fugas de memoria.
- El APK debug de cada corrida de CI se publica como artefacto (`app-debug`, 14 días de retención), para poder probar un PR sin compilarlo localmente.

### Changed
- Google Play Billing Library `7.1.1` → `9.1.0` (requisito de Google Play, deadline 2026-08-30). `BillingClient` ahora se inyecta vía `BillingClientFactory`/Hilt en vez de construirse inline, habilitando los tests de compra.
- CI simplificado: de `fastlane android beta` (nunca había pasado, requería credenciales inexistentes) a `ktlintCheck` + `test` + `assembleDebug` directo con Gradle — sin necesidad de ningún GitHub Secret.
- "Calificar app" ya no dispara el In-App Review API de Google desde el menú de Configuración — redirige directo a la ficha de Play Store. Google desaconseja disparar ese API desde un botón de menú, y el diálogo no se mostraba casi nunca por límite de cuota.
- Descarga del PDF migrada a `MediaStore` en Android 10+ (antes usaba `File` directo a la carpeta pública de Descargas, lo que fallaba con `EACCES` bajo scoped storage).
- URL de "Términos y condiciones" corregida (apuntaba a un placeholder). Los links legales de la pantalla Premium ahora abren las mismas pantallas WebView internas de Configuración en vez de un navegador externo — antes ambos links de Premium apuntaban por error a la misma URL placeholder.
- Etiqueta "Personaliza tu configuración y sigue estudiando" reemplazada por "Ajustes de evaluación", que describe la pantalla en vez de acompañar.
- Las preguntas de una evaluación ahora se barajan (`QuizRepositoryImpl`, `shuffled()`) antes de recortar al número configurado. Antes siempre salían las primeras N del banco y en el mismo orden, así que repetir una categoría daba exactamente el mismo examen.
- CI: `test` y `assembleDebug` corren en una sola invocación de Gradle en vez de dos pasos separados — cada `./gradlew` reconfigura los ~27 módulos, así que dividirlos pagaba esa fase dos veces. Además se activaron `org.gradle.parallel` y `org.gradle.caching`.

### Fixed
- Botón "Saltar" del onboarding no respondía al toque — el `HorizontalPager` quedaba encima del botón en el z-order de Compose y absorbía el tap.
- Buscador de texto dentro del visor de PDF removido (solo funcionaba en API 35+ y complicaba el visor sin aportar mucho).
- Banner de AdMob renderizado detrás de la barra de navegación del sistema en dispositivos con navegación de 3 botones (`BannerAdSlot` no consumía `WindowInsets.navigationBars`).
- Botón "Nosotros" en Configuración ocultado — navegaba a una pantalla ("About") que nunca se implementó.
- `.gitignore`: `/build` estaba anclado a la raíz y no excluía los `build/` de cada módulo.
- La evaluación numeraba cada pregunta con su `id` del banco de la categoría, que se veía desordenado desde que las preguntas se barajan; ahora usa la posición dentro de la evaluación.
- El pipeline fallaba con `null cannot be cast to non-null type kotlin.String` al quitar las credenciales de firma de `gradle.properties`: el bloque `signingConfigs` se evalúa en la fase de configuración de *cualquier* tarea (ktlint y tests incluidos), y las leía como no-nulas. Ahora la config de firma release solo se crea si están las cuatro.

### Removed
- Credenciales de firma release (`MTC_KEYSTORE_PATH`, `MTC_KEYSTORE_PASSWORD`, `MTC_KEY_ALIAS`, `MTC_KEY_PASSWORD`) fuera de `gradle.properties`, que está versionado en un repo público. Ahora se leen de `~/.gradle/gradle.properties` o de variables de entorno.

## [1.2.2] - 2026-08-07 (versionCode 7)

### Added
- Ícono de la app actualizado.

### Changed
- Imágenes de categoría redimensionadas.

### Fixed
- `PremiumRepository.isPremiumFlow` tipado explícitamente como `StateFlow<Boolean>` (no `Flow`), eliminando un cast inseguro en `AdsManagerImpl`.

## [1.2.1] - 2026-08-06 (versionCode 6)

### Added
- Suscripción **mensual** (además de la anual existente), con precios reales de Play Console mostrados en `PremiumScreen`.
- `AnalyticsManager` para eventos del funnel de compra premium (paywall visto, suscripción iniciada, compra completada/cancelada/fallida, restauración).
- `QuestionAnswerCard`/`AnswerOptionRow` — nueva superficie unificada de pregunta+respuestas, con estados conscientes del tema.
- `BannerAdSlot` extraído como componente compartido; banner también visible en Detail (antes solo Home).
- Lista de categorías en Home rediseñada: de carrusel horizontal (`HorizontalPager`, una tarjeta visible a la vez) a lista vertical scrolleable con las 9 categorías visibles.
- Código de colores por categoría según clase de licencia.

### Changed
- **Arquitectura de billing**: `BillingManager` reemplazado por `PremiumRepository` (estado) + `BillingLauncher` (lanzar compra) — separación para que consumidores de solo-lectura (ad-gating) no dependan de la superficie completa de `BillingManager`.
- `CoroutineScope` inyectado en `PremiumRepositoryImpl` en vez de construirse internamente, habilitando tests con `TestScope`.
- `QuestionsScreen` y `EvaluationScreen` migradas a `QuestionAnswerCard`.

### Fixed
- Botón de suscripción quedaba inactivo cuando la lista de planes llegaba vacía; condición de carrera en el mensaje de restauración de compra.
- Prefijos de letra duplicados en opciones de preguntas de las categorías B2B/B2C.
- `contentDescription`s de respuesta correcta/incorrecta traducidos a español.
- Parpadeo de un frame en el tinte de `QuestionImage`.
- Import roto de `TestDataModule` que bloqueaba la compilación de `androidTest`.

### Removed
- `CardAnswer`, `CardQuestion` — superseded por `QuestionAnswerCard`/`AnswerOptionRow`.

## [1.2.0] - 2026-08-05 (versionCode 5)

### Added
- **Upgrade a Android 16 (API 36)** — `compileSdk`/`targetSdk` 36, Robolectric 4.16.1.
- Pipeline de extracción automatizada del banco de preguntas desde los PDFs del balotario oficial del MTC (parser de layout por columnas/bandas, extracción de categorías B2B/B2C).
- Imágenes reales por categoría en Home y Detail, e imágenes de preguntas renderizadas vía Coil en `CardQuestion`.
- Manejo de estado offline con reintento en pantallas WebView.

### Fixed
- Numerosas correcciones de datos del banco de preguntas: opciones en blanco, texto de opción no coincidente con su imagen de señal, fugas de texto (título/fundamento) entre preguntas contiguas, orden incorrecto de imágenes a/b/c/d.
- Categoría B-I (no implementada) removida del flujo; `pathJson` de categorías de licencia B corregido.

### Removed
- `Category.image`, `CardTypeEnum` y sus drawables huérfanos — reemplazados por el enfoque de imágenes vía Coil.

## [1.1.0] - 2026-04-16 (versionCode 3–4)

### Added
- Integración de Google AdMob: banner en Home, intersticiales antes de evaluación y antes de descargar PDF (límite 1-de-cada-3).
- Pantalla de suscripción Premium (UI con gradiente, selector de plan, ad-gating).
- Pantalla de estadísticas de progreso, con desglose por categoría.
- Racha diaria de estudio (streak) con badge visual en Home.
- Historial de evaluaciones, con preguntas falladas persistidas por evaluación.
- Pantalla de trámites/tarifas asociadas (WebView).
- In-App Review API con fallback a la ficha de Play Store.
- Toggle de modo oscuro/claro persistido.
- Rediseño de paleta de colores y tipografía.

### Changed
- Configuración reorganizada: Estadísticas e Historial movidos de Home a la sección Configuración.

## [1.0.1] - 2025-12-30 (versionCode 2)

### Added
- Descarga de PDF del temario por categoría.
- Ícono de la app.

### Changed
- Flujo de login deshabilitado temporalmente (acceso libre a la app, sin autenticación obligatoria).
- Dependencias de autenticación movidas al módulo `core`.

### Fixed
- Reglas de ProGuard para el build de release.

## [1.0.0] - 2025-06-08 (versionCode 1)

Versión inicial: arquitectura multi-módulo Clean Architecture, plugins de convención Gradle, autenticación con Google Sign-In, design system y capa de presentación compartida (`presentation-ui`).

> Desarrollo previo a este release (scaffolding inicial del proyecto) no está desglosado aquí — ver `git log` para el historial completo.
