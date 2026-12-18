# Street Fighter JavaFX

Joc de lluita 1 contra 1 fet amb **Java 21 + JavaFX 21**, **Gradle (Kotlin DSL)**,
**FXML** i **CSS**. La lògica de la partida viu al paquet `domain` (Java pur,
sense cap import de `javafx.*`) i la interfície es declara a `FPrincipal.fxml`
i es dibuixa sobre un `Canvas`

![streetFighter_FX.png](images/streetFighter_FX.png)

## Característiques

- Dos lluitadors amb **100 punts de vida**; cada colp de puny encertat en resta **10**.
- Moviment horitzontal amb límits d'arena, salt amb gravetat i bloqueig.
- Cada colp té duració, refredament i només pot encertar una vegada.
- Barres de vida, missatge d'estat i botó **Reiniciar**.
- Final de partida amb guanyador o `Empat!`.
- Lògica separada de la vista i coberta amb proves JUnit 5.

## Controls

| Acció | Jugador 1 | Jugador 2 |
|---|---|---|
| Moure's | `A` / `D` | `←` / `→` |
| Saltar | `W` | `↑` |
| Bloquejar | `S` | `↓` |
| Colpejar | `F` | `Enter` |
| Reiniciar | `R` | `R` |

El bloqueig impedeix el dany i el moviment mentre es manté la tecla premuda.

## Estructura

```
streetFighterJavaFX/
├── settings.gradle.kts
├── build.gradle.kts                  Java 21, JavaFX 21 (plugin), JUnit 5
├── gradlew / gradlew.bat             Wrapper de Gradle 9
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── application/
│   │   │   │   ├── Launcher.java            Llançador per a la distribució
│   │   │   │   └── Main.java                Carrega l'FXML i el CSS
│   │   │   ├── controller/CPrincipal.java   Controlador: teclat, bucle i dibuix
│   │   │   └── domain/
│   │   │       ├── Fighter.java             Estat i física d'un lluitador
│   │   │       └── Match.java               Partida: cops, final i empat
│   │   └── resources/
│   │       ├── fxml/FPrincipal.fxml         Pantalla (compatible SceneBuilder)
│   │       └── styles/principal.css         Full d'estils
│   └── test/java/domain/
│       ├── FighterTest.java
│       └── MatchTest.java
├── images/
│   └── streetFighter_FX.png       Captura de pantalla del joc
└── README.md
```

## Requisits

- **JDK 21 o superior** (el projecte compila amb `sourceCompatibility` 21).
- No cal instal·lar Gradle: el projecte inclou el wrapper.

## Compilar, provar i executar

```bash
# Windows
gradlew.bat test
gradlew.bat run

# Linux / macOS
./gradlew test
./gradlew run
```

`test` executa les proves de `Fighter` i `Match` sense obrir cap finestra;
`run` arranca el joc carregant `application.Launcher`.

## Distribució

Gradle pot generar una distribució autònoma (scripts + JARs de JavaFX a `lib/`):

```bash
gradlew.bat installDist     # ./gradlew installDist en Linux/macOS
```

L'executable queda a `build/install/street-fighter-javafx/bin/`:

```bash
street-fighter-javafx.bat   # Windows
./street-fighter-javafx     # Linux / macOS
```

La classe principal és `application.Launcher`, no `application.Main`. El motiu
és que el llançador de Java rebutja arrancar directament una classe que hereta
de `javafx.application.Application` si JavaFX no és al *module path* (missatge
«JavaFX runtime components are missing»). Com que la distribució posa JavaFX al
*classpath*, `Launcher` fa de pont i crida `Main`; així el joc arranca sense
haver de configurar mòduls. És normal veure l'avís
`Unsupported JavaFX configuration: classes were loaded from 'unnamed module'`,
que no afecta el funcionament.

## Decisions de disseny

- **Java 21 estrictament**: sense `var`, `record`, blocs de text ni lambdas;
  els esdeveniments es connecten des de l'FXML (`onAction="#handleReplayAction"`)
  i els gestors de teclat es creen amb classes anònimes (`EventHandler`).
- **Classpath, no module path**: no hi ha `module-info.java`; JavaFX entra com a
  dependència del plugin `org.openjfx.javafxplugin`.
- **Convenció de noms F/C**: `FPrincipal.fxml` ↔ `CPrincipal.java`, i els `fx:id`
  amb prefix + PascalCase (`CVArena`, `LBGameState`, `PBHealth1`).
- **Controlador en tres seccions** (`FXML COMPONENTS`, `GLOBAL VARIABLES`,
  `METHODS`) delimitades amb `editor-fold`.
- **Codi en anglès; Javadoc i textos de pantalla en català.**
- **Estils només al CSS**: cap `setStyle` ni atribut `style` inline.
- **Lògica al `domain`**: `Fighter` i `Match` no depenen de JavaFX i es proven
  amb JUnit 5.
- Finestra mínima **1024×768**; el contingut s'adapta amb contenidors de layout
  reals (`BorderPane`, `HBox`, `VBox`, `StackPane`).

## Mètodes clau

- `Fighter.move(int sense)` — límits de l'arena i canvi de direcció.
- `Fighter.jump()` — només des del terra i sense bloquejar.
- `Fighter.punch()` — duració del colp i refredament.
- `Fighter.takeDamage(int damage)` — el bloqueig evita el dany.
- `Fighter.update()` — temporitzadors, gravetat i contacte amb el terra.
- `Match.checkPunch(...)` — superposició de la hitbox amb el rival.
- `CPrincipal.drawFighter(...)` — dibuix del lluitador segons el seu estat.

