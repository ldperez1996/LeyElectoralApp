# Ley Electoral Cuba (APK)

Aplicación Android escrita en Kotlin + Jetpack Compose que permite:

- Consultar el Artículo 211 de la Constitución cubana (contenido cargado desde `assets/articulo_211.txt`).
- Leer el texto íntegro de la Ley No. 127 “Ley Electoral” mediante un visor PDF embebido (archivo `assets/ley-electoral.pdf`).

## Requisitos previos

- Android Studio Giraffe o superior.
- JDK 17.
- Archivo oficial `ley-electoral.pdf` y texto del Artículo 211.

## Pasos rápidos

1. Copia el PDF oficial en `app/src/main/assets/ley-electoral.pdf`.
2. Sustituye el contenido de `app/src/main/assets/articulo_211.txt` con el texto íntegro del artículo.
3. Abre el proyecto en Android Studio y sincroniza Gradle.
4. Ejecuta la app en un dispositivo o emulador con Android 7.0 (API 24) o superior.

## Funcionalidades

- **Buscador de texto:** filtra los párrafos del Artículo 211 mientras escribes.
- **Visor PDF offline:** permite navegar página a página por la Ley 127 sin conexión.
- **Indicadores de progreso:** muestra la página actual y total dentro del PDF.

## Fuentes

- Ley No. 127 “Ley Electoral”. Gaceta Oficial de la República de Cuba, edición ordinaria del 19 de agosto de 2019. `file://ley-electoral.pdf`

## Próximos pasos sugeridos

- Añadir marcadores o etiquetas por títulos/capítulos.
- Implementar modo sin conexión para otros artículos constitucionales relevantes.
- Incorporar resaltado de coincidencias dentro del PDF.



