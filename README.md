# Cincuentazo (50zo)

[![CI](https://github.com/juansebastiansanclemente-svg/50zo/actions/workflows/ci.yml/badge.svg)](https://github.com/juansebastiansanclemente-svg/50zo/actions/workflows/ci.yml)

Juego de cartas **Cincuentazo** implementado en Java 17 con JavaFX 17 y Maven.
El objetivo es sumar 50 puntos en la mesa sin pasarse: las figuras (J, Q, K) restan 10,
el 9 vale 0 y el As puede valer 1 o 10.

## Requisitos

- JDK 17 o superior
- No hace falta instalar Maven: el proyecto incluye el wrapper (`mvnw` / `mvnw.cmd`)

## Compilar y ejecutar

```bash
# Compilar
./mvnw compile

# Ejecutar la aplicacion
./mvnw javafx:run

# Ejecutar las pruebas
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
para que el juego siga siendo jugable.

## Reglas implementadas

- Cada jugador recibe 4 cartas y empieza el jugador humano.
- En cada turno se juega una carta y luego se roba una del mazo.
- Si el mazo se queda sin cartas, se reciclan las jugadas dejando la carta superior en la mesa.
- Un jugador que no tenga ninguna jugada valida queda eliminado y sus cartas vuelven al mazo.
- Gana el ultimo jugador que quede en la partida.
