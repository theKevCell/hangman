# Hangman

Juego del ahorcado de escritorio hecho en **Java 17** con interfaz en **JavaFX 21** (FXML + CSS). Las palabras se leen de un archivo de texto y el resultado de cada partida se guarda en un historial, también en texto.


## Características

- 6 intentos por partida y palabra secreta tomada al azar de `palabras.txt`.
- Se juega con el teclado; no distingue mayúsculas de minúsculas.
- Mensajes de ayuda por jugada: acierto (y cuántas veces aparece la letra), error, letra repetida y entrada inválida.
- Al terminar (victoria o derrota) la partida se agrega a `historial.txt`.
- Pantalla de historial con tabla (jugador, palabra, resultado, errores), de la más reciente a la más antigua.
- Pantalla de instrucciones.
- Errores de archivos y de entrada manejados con mensajes en pantalla.

## Requisitos

- JDK 17 o superior.
- Maven (se incluye el wrapper `mvnw` / `mvnw.cmd`).
- Las dependencias (JavaFX 21.0.6, ControlsFX, BootstrapFX) se descargan con Maven.

## Cómo ejecutar

Desde la **carpeta raíz del proyecto** (donde están `pom.xml` y `palabras.txt`):

```bash
# Linux / macOS
./mvnw javafx:run

# Windows
mvnw.cmd javafx:run
```

También se puede abrir el proyecto en IntelliJ IDEA y ejecutar la clase `com.hangman.Launcher`.

> **Importante:** `palabras.txt` y `historial.txt` se buscan en el directorio desde el que se ejecuta el programa. Ejecútalo desde la raíz del proyecto; el historial se crea y se actualiza ahí.

## Cómo se juega

1. En el menú principal pulsa **Nueva Partida**.
2. Escribe tu nombre (no puede estar vacío ni contener comas) y pulsa **Comenzar** o Enter.
3. Pulsa letras en el teclado para adivinar la palabra. Cada letra incorrecta descuenta un intento.
4. Ganas al descubrir toda la palabra y pierdes al agotar los 6 intentos. El resultado se guarda solo.
5. Desde el menú, **Historial** muestra las partidas guardadas e **Instrucciones** explica las reglas.

## Estructura del proyecto

```
hangman/
├── palabras.txt                 palabras disponibles (una por línea)
├── historial.txt                partidas guardadas (se crea al jugar)
├── pom.xml
└── src/main
    ├── java/com/hangman
    │   ├── Launcher.java, MainClass.java     arranque de la aplicación
    │   ├── model/                            lógica del juego
    │   │   ├── HangmanGame.java
    │   │   ├── HistoryEntry.java
    │   │   ├── GameResult.java
    │   │   └── GuessStatus.java
    │   ├── persistence/                      lectura y escritura de archivos
    │   │   ├── WordFileRepository.java
    │   │   └── HistoryFileRepository.java
    │   └── controller/                       conectan la vista con el modelo
    │       ├── MenuController.java
    │       ├── GameController.java
    │       └── HistoryController.java
    └── resources/com/hangman
        ├── view/    menu, partida, historial e instrucciones (.fxml)
        ├── style/   hojas de estilo (.css)
        ├── image/   fondos e icono
        └── font/    Fredoka y Nunito
```

### Capas

- **Modelo (`model`)**: reglas del juego, independientes de JavaFX. `HangmanGame` guarda el estado de la partida y `guessLetter` devuelve un `GuessStatus` que la vista traduce en mensajes.
- **Persistencia (`persistence`)**: lee y escribe texto con `java.nio.file` (`Files`, `Path`, `StandardOpenOption`) en UTF-8.
- **Controladores (`controller`)**: reciben los eventos de la interfaz, llaman al modelo y actualizan la pantalla.
- **Vistas (`resources`)**: pantallas FXML con sus estilos.

## Formato de los archivos

**`palabras.txt`**: una palabra por línea. Para que el juego funcione bien deben ser palabras formadas solo por letras y de **máximo 7 letras** (el tablero tiene 7 casillas; si sale una más larga, el juego sortea otra).

**`historial.txt`**: una partida por línea, con campos separados por coma:

```
jugador, palabra, resultado, errores
Kevin, escuela, Victoria, 2
Juan, hormiga, Derrota, 6
```

Por eso el nombre del jugador no puede llevar comas.

## Manejo de errores

| Situación | Comportamiento |
|---|---|
| Nombre vacío o con comas | Mensaje en pantalla; la partida no inicia |
| `palabras.txt` ausente, vacío o ilegible | Alerta de error al iniciar |
| No se puede escribir el historial | Advertencia; el resultado de la partida sigue visible |
| No se puede leer el historial | Alerta de error en la pantalla del historial |
| Línea mal formada en el historial | Alerta "Historial corrupto" |

## Pruebas

Las pruebas funcionales se documentan en el anexo del informe (matriz de pruebas y registros de corrección). El proyecto incluye JUnit 5 en el `pom.xml`, pero todavía no tiene pruebas automáticas en el repositorio.

## Posibles mejoras

- Pruebas automáticas con JUnit para el modelo y los repositorios.
- Dibujo del muñeco que aparezca con cada error.
- Tablero con número de casillas dinámico según la palabra.
- Categorías de palabras, niveles de dificultad y estadísticas por jugador.

