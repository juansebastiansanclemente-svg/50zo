# Cincuentazo (50zo)

## Miniproyecto 3 FPOE - Cincuentazo - Java 

[![CI](https://github.com/juansebastiansanclemente-svg/50zo/actions/workflows/ci.yml/badge.svg)](https://github.com/juansebastiansanclemente-svg/50zo/actions/workflows/ci.yml)

Juego de cartas **Cincuentazo** implementado en Java 17 con JavaFX 17 y Maven.
El objetivo es sumar 50 puntos en la mesa sin pasarse: las figuras (J, Q, K) restan 10,
el 9 vale 0 y el As puede valer 1 o 10.

## Integrantes:
* Juan David Silva Restrepo - 2535562
* Juan Sebastian Sanclemente - 2535873
* Eduardo Andrés Ruales David - 2538441
* FPOE Grupo #80 2026-II

## Tecnologías Utilizadas

* Lenguaje: JAVA
* Librería gráfica: JavaFX
* Diseño de interfaz: Scene Builder y FXML
* Patrón arquitectónico: Modelo-Vista-Controlador (MVC)
* Concurrencia: Hilos en Java (`Thread` y `Platform.runLater`)
* Pruebas unitarias: JUnit 5
* Gestor de dependencias: Maven
* IDE: IntelliJ IDEA
* Documentación: Javadoc

## Requisitos

- JDK 17 o superior
- No hace falta instalar Maven: el proyecto incluye el wrapper (`mvnw` / `mvnw.cmd`)

## Compilar y ejecutar

```bash
# Clonar el repositorio 
git clone [https://github.com/juansebastiansanclemente-svg/50zo.git](https://github.com/juansebastiansanclemente-svg/50zo.git)
cd 50zo

# Compilar
./mvnw compile

# Ejecutar la aplicacion
./mvnw javafx:run

# Ejecutar las pruebas unitarias
./mvnw test
```

En Windows usa `mvnw.cmd` en lugar de `./mvnw`.

## Estructura

```
src/main/java/co/edu/univalle/
├── Main.java                        # Punto de entrada JavaFX
└── cincuentazo/
    ├── model/                       # Cartas, baraja, mesa, jugadores y partida
    │   └── exception/               # Excepciones propias del dominio
    ├── view/                        # Componentes y cargadores de las vistas
    │   ├── MenuView.java            # Carga menu-view.fxml
    │   ├── GameView.java            # Carga game-view.fxml
    │   ├── CardView.java            # Componente visual de una carta
    │   └── HandView.java            # Render de la mano de un jugador
    └── controller/                  # Controladores de las vistas FXML
src/main/resources/
├── fxml/                            # menu-view.fxml y game-view.fxml
├── css/                             # Estilos de la interfaz
└── images/cards/                    # (opcional) PNG de las cartas y BACK.png
```

Si no existen las imagenes de las cartas, la interfaz dibuja las cartas con texto
para que el juego siga siendo funcional.

## Reglas y funcionalidades implementadas

- **Configuración de partida**: Permite elegir entre 1, 2 o 3 oponentes máquina, validando el rango mediante InvalidMachineCountException.


- **Turnos y robo de cartas**: Cada jugador recibe 4 cartas e inicia el jugador humano. En cada turno se juega una carta válida (validada mediante InvalidMoveException) y se roba una del mazo.


- **Reciclaje del mazo**: Si el mazo principal se queda sin cartas, se barajan las cartas jugadas dejando únicamente la carta superior en la mesa sin alterar la suma acumulada.


- **Concurrencia con hilos**: Mientras el hilo de JavaFX mantiene fluida la interfaz gráfica, un hilo secundario independiente gestiona los turnos de las máquinas con pausas de 2 a 4 segundos.


- **Eliminación y victoria**: Un jugador sin jugadas válidas queda eliminado automáticamente, sus cartas regresan al final del mazo y gana el último jugador que permanezca en la partida.

## Decisiones de diseño (UX)
El diseño de la interfaz se guió por heurísticas de Nielsen:
1. **Visibilidad del estado del sistema**: El tablero muestra en tiempo real la suma acumulada de la mesa, la carta superior jugada, el estado del mazo y mensajes claros sobre el turno activo o eliminaciones.
2. **Coincidencia entre el sistema y el mundo real**: Se emplean cartas visuales tradicionales, mazos boca arriba/boca abajo y controles directos e intuitivos tanto por clic como por teclado.
3. **Prevención de errores**: Durante el turno de las máquinas o mientras se elige el valor de un As (1 o 10), los controles del jugador humano se deshabilitan temporalmente para evitar jugadas fuera de turno.
4. **Consistencia y estándares**: Los estilos visuales se centralizaron en hojas de estilo CSS manteniendo uniformidad entre la pantalla de menú y el tablero de juego.

## Estado del proyecto
- [x] Interfaz gráfica interactiva desarrollada en JavaFX y FXML.
- [x] Arquitectura Modelo-Vista-Controlador (MVC) implementada.
- [x] Manejo de excepciones marcadas, no marcadas y propias (`InvalidMoveException`, `InvalidMachineCountException`).
- [x] Ejecución concurrente mediante dos hilos (hilo de interfaz JavaFX e hilo de turnos de máquina).
- [x] Pruebas unitarias implementadas con JUnit 5 (`CardTest`, `GameTest`, `MachinePlayerTest`, `TableTest`).
- [x] Documentación Javadoc en el código fuente.

## Capturas de pantalla

- **Menú principal:**
  ![Menú principal](screenshots/menu.png)

- **Tablero de juego:**
  ![Tablero de juego](screenshots/table.png)

- **Selección de valor del As (`1` o `10`):**
  ![Selección de valor del As](screenshots/ace_card.png)

- **Pantalla de victoria:**
  ![Pantalla de victoria](screenshots/victory.png)

- **Pantalla de eliminación / derrota:**
  ![Pantalla de derrota](screenshots/lose.png)