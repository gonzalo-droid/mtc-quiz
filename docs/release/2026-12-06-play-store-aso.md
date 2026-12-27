# Ficha de Google Play y ASO — Simulacro MTC (2026-12-06, actualizada el 2026-12-27)

Contraparte Android del plan de iOS (`mtc-quiz-ios`: `docs/release/2026-12-06-aso-plan.md`).
Objetivo: subir en las búsquedas de Google Play Perú ("examen mtc", "simulacro brevete",
"balotario", "licencia de conducir") y en el ranking de Educación.

El texto actual de la ficha de Play no está en el repo; esta propuesta parte de la ficha de iOS
ajustada a lo que Android sí tiene (Premium con suscripción, "Calificar la app").

## En qué se diferencia Google Play de App Store

- **No hay campo de palabras clave.** Play indexa el **título**, la **descripción corta** y la
  **descripción completa**. Las palabras que importan tienen que estar escritas en esos textos,
  varias veces y de forma natural.
- Las **valoraciones y la tasa de desinstalación** pesan mucho en el ranking.
- Política de metadatos de Play: nada de "gratis", "mejor", "#1", "top", emojis ni mayúsculas
  de adorno en el **título**; tampoco afirmaciones de ranking en la descripción corta.
- La ficha se cambia sin publicar versión (Play Console → Presencia en la tienda → Ficha
  principal) y Google la revisa en horas.

## Título (30)

| Antes | Enviado el 2026-12-27 | Largo |
|---|---|---|
| Examen Brevete MTC Perú 2026 | **Simulacro MTC Brevete 2027** | 26/30 |

"Simulacro MTC" es lo que la gente escribe, y lo que llevan en el nombre las apps que salen primero
incluso al buscar "examen mtc". "Brevete" conserva las búsquedas donde ya salimos bien. Cada enero
cambia el año, si los balotarios de la app siguen vigentes. El nombre bajo el ícono (`app_name`) y
el título de Inicio son "Simulacro MTC", sin año, desde la 1.4.0.

## Descripción corta (80)

```
Simulacro y balotario MTC: practica el examen de reglas de tránsito del brevete
```

79/80. Lleva simulacro, balotario, MTC, examen, reglas de tránsito y brevete.

## Descripción completa (≤ 4000)

```
Prepárate para el examen de reglas de tránsito del MTC y saca tu brevete a la primera. Practica con las preguntas del balotario de tu categoría, haz simulacros con tiempo como en el examen real y repasa tus errores hasta dominarlos.

MTCQuiz es una app independiente y no está afiliada al Ministerio de Transportes y Comunicaciones (MTC) del Perú.

BALOTARIO DE TU LICENCIA DE CONDUCIR
Las nueve categorías del examen MTC, cada una con su balotario:
• Clase A: A-I, A-IIa, A-IIb, A-IIIa, A-IIIb y A-IIIc (auto, taxi, bus, camión).
• Clase B: B-IIa, B-IIb y B-IIc (moto y mototaxi), con el balotario que el MTC aprobó en 2020.
Las preguntas y las señales de tránsito vienen tal como en el balotario oficial en PDF.

SIMULACRO DEL EXAMEN MTC
• Preguntas al azar y tiempo límite, como en el examen de manejo.
• Elige cuántas preguntas, cuántos minutos y qué nota necesitas para aprobar.
• Al terminar ves tu nota, tus aciertos y si apruebas.

ESTUDIA Y REPASA
• Modo Estudiar: todas las preguntas del balotario con la respuesta correcta y búsqueda por palabra.
• Errores frecuentes: practica las preguntas que más fallas.
• Historial y estadísticas de tus simulacros y racha de estudio.
• PDF del balotario MTC para leerlo o descargarlo.

SIN CUENTA Y SIN INTERNET
No necesitas registrarte. Las preguntas vienen dentro de la app y tus resultados se guardan solo en tu teléfono. Funciona sin conexión.

Gratis con anuncios. Premium opcional para estudiar sin anuncios.

Fuente oficial del trámite de la licencia de conducir: https://www.gob.pe/196-obtener-licencia-de-conducir-brevete-por-primera-vez-rendir-examen-de-reglas-de-transito-para-obtener-licencia-de-conducir-brevete
```

> La línea de la clase B va con la 1.4.0, la primera versión con ese balotario: no la publiques antes.

> ⚠️ Antes de publicar, confirma que cada afirmación sigue siendo cierta en la versión de Play:
> "Funciona sin conexión" (los anuncios no cargan, pero el contenido sí) y "Premium opcional"
> (si `premium_enabled` está en `false` en Remote Config, quita esa línea).

Palabras que la descripción repite a propósito: examen (MTC, de manejo), brevete, licencia de
conducir, balotario, simulacro, reglas de tránsito, señales, categorías, moto, mototaxi.

## Novedades de la 1.4.0 (≤ 500)

```
• Moto y mototaxi con el balotario que el MTC aprobó en 2020: 200 preguntas para B-IIa y B-IIb, y 208 para B-IIc, con sus señales y su PDF.
• Comparte tu resultado cuando apruebes un simulacro.
• La app ahora se llama Simulacro MTC.
```

## Gráficos

- **Capturas**: portada con "Gratis, sin cuenta y sin internet. Las 9 categorías." (cambiado
  en `docs/tienda/guion.json`, igual que en iOS). Regenerar y subir.
- **Gráfico destacado** (1024 × 500): desde 2026-12-27 el titular es "Simulacro MTC" (antes
  "Examen Brevete MTC"). Falta regenerarlo y subirlo.
- Video de YouTube opcional (30 s recorriendo un simulacro): sube la conversión.

## Valoraciones (hecho en código)

`ReviewPrompter` (`evaluation/presentation/.../summary/`) lanza la In-App Review API de Play en
la pantalla de resultado, con las mismas reglas que iOS: solo tras **Aprobado**, desde la
**primera** aprobación (la segunda, hasta la 1.3.0), como máximo **una vez cada 120 días**, 2 s
después de abrir el resultado.
Estado en `SharedPreferences` (`review_prompt`), fuera del DataStore de ajustes.

En debug, la API de Play no muestra nada salvo que la app venga de Play: para probarlo usa
**Internal app sharing** o la pista interna, o `FakeReviewManager` en un test.

## Otros puntos de Play Console

- **Responder reseñas**, sobre todo las negativas: Play muestra las respuestas y cuenta para la
  conversión.
- **Experimentos de ficha de Play Store**: probar el título con y sin el año, o dos portadas,
  con el 50 % del tráfico cada una.
- **Fichas personalizadas por país**: no hace falta, la app es solo para Perú.
- **Google Ads (App campaigns)**: equivalente a Apple Ads; empezar con poco presupuesto, Perú,
  objetivo instalaciones.

## Orden de ejecución

| # | Qué | Dónde | Cuándo |
|---|---|---|---|
| 1 | Título, descripción corta y completa | Play Console | ya, no necesita versión |
| 2 | Portada y gráfico destacado | Play Console | al regenerar las láminas |
| 3 | Pedir valoración tras aprobar | código, esta rama | con la próxima versión (1.2.8) |
| 4 | Experimento de ficha | Play Console | tras 1–2 semanas con la ficha nueva |
