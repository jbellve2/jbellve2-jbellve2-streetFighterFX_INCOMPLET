package controller;

import domain.Fighter;
import domain.Match;
import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/**
 * Controlador de la pantalla principal del joc de lluita. Tradueix les tecles
 * en accions dels lluitadors, executa el bucle d'animació i actualitza la
 * interfície (barres de vida, estat de la partida i arena).
 */
public class CPrincipal {

    //<editor-fold desc="FXML COMPONENTS">
    @FXML
    private Canvas CVArena;

    @FXML
    private Label LBGameState;

    @FXML
    private ProgressBar PBHealth1;

    @FXML
    private ProgressBar PBHealth2;
    //</editor-fold>

    //<editor-fold desc="GLOBAL VARIABLES">
    // Canvas palette
    private static final Color COLOR_SKY_TOP = Color.web("#14213d");
    private static final Color COLOR_SKY_BOTTOM = Color.web("#4a5785");
    private static final Color COLOR_SUN = Color.web("#fca311");
    private static final Color COLOR_BUILDING = Color.web("#1f2a44");
    private static final Color COLOR_GROUND = Color.web("#2b2d42");
    private static final Color COLOR_GROUND_EDGE = Color.web("#8d99ae");
    private static final Color COLOR_SKIN = Color.web("#f2c48d");
    private static final Color COLOR_LEGS = Color.web("#22223b");
    private static final Color COLOR_DARK = Color.web("#1b1b1b");
    private static final Color COLOR_SHIELD = Color.rgb(143, 211, 255, 0.55);
    private static final Color COLOR_PLAYER_1 = Color.web("#d62839");
    private static final Color COLOR_PLAYER_2 = Color.web("#1d6fe0");
    private static final Color COLOR_SHADOW = Color.rgb(0, 0, 0, 0.30);
    private static final LinearGradient SKY_GRADIENT = new LinearGradient(
            0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, COLOR_SKY_TOP), new Stop(1, COLOR_SKY_BOTTOM));

    private static final String STATE_PLAYING = "En joc";
    private static final String STATE_DRAW = "Empat! Prem R per tornar a jugar";
    private static final String STATE_P1 = "Guanyador: Jugador 1 · Prem R per tornar a jugar";
    private static final String STATE_P2 = "Guanyador: Jugador 2 · Prem R per tornar a jugar";

    private Match match;
    private boolean player1Left;
    private boolean player1Right;
    private boolean player2Left;
    private boolean player2Right;
    private AnimationTimer gameLoop;

    // Last values pushed to the HUD, to avoid touching JavaFX nodes every frame.
    private int shownHealth1 = -1;
    private int shownHealth2 = -1;
    private String shownState;
    private boolean shownFinished;

    // Snapshot of the fighter state used for the previous draw, to skip
    // redrawing the canvas when nothing visible has changed.
    private String lastDrawState;

    // Fixed simulation step (60 Hz) decoupled from the display refresh rate.
    private static final double NANOS_PER_STEP = 1_000_000_000.0 / 60.0;
    private static final int MAX_STEPS_PER_FRAME = 5;
    private long lastFrameNanos;
    private double accumulatedNanos;
    //</editor-fold>

    //<editor-fold desc="METHODS">
    @FXML
    private void initialize() {
        match = new Match();
        gameLoop = createGameLoop();
        refreshHud();
        redrawArena();
    }

    @FXML
    private void handleReplayAction() {
        restartMatch();
    }

    /**
     * Instal·la els gestors de teclat de l'escena. Els gestors són filtres
     * perquè les tecles del joc tinguen prioritat sobre el focus dels controls.
     *
     * @param scene escena on s'escolten les tecles
     */
    public void attachScene(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                KeyCode code = event.getCode();
                if (isGameKey(code)) {
                    handleKeyPressed(code);
                    event.consume();
                }
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                KeyCode code = event.getCode();
                if (isGameKey(code)) {
                    handleKeyReleased(code);
                    event.consume();
                }
            }
        });
    }

    /** Arranca el bucle d'animació del joc. */
    public void startGame() {
        gameLoop.start();
    }

    /** Diu si la tecla forma part dels controls del joc. */
    private boolean isGameKey(KeyCode key) {
        if (key == KeyCode.A || key == KeyCode.D || key == KeyCode.W
                || key == KeyCode.S || key == KeyCode.F) {
            return true;
        }
        if (key == KeyCode.LEFT || key == KeyCode.RIGHT || key == KeyCode.UP
                || key == KeyCode.DOWN) {
            return true;
        }
        if (key == KeyCode.ENTER || key == KeyCode.R) {
            return true;
        }
        return false;
    }

    /** Gestiona una tecla que s'acaba de prémer. */
    private void handleKeyPressed(KeyCode key) {


            // mètode a desenvolupar



    }

    /** Gestiona una tecla que s'acaba de deixar anar. */
    private void handleKeyReleased(KeyCode key) {
        if (key == KeyCode.A) {
            player1Left = false;
        } else if (key == KeyCode.D) {
            player1Right = false;
        } else if (key == KeyCode.S) {
            match.getPlayer1().stopBlock();
        } else if (key == KeyCode.LEFT) {
            player2Left = false;
        } else if (key == KeyCode.RIGHT) {
            player2Right = false;
        } else if (key == KeyCode.DOWN) {
            match.getPlayer2().stopBlock();
        }
    }

    /** Reinicia la partida i els estats de les tecles. */
    private void restartMatch() {
        match.restart();
        player1Left = false;
        player1Right = false;
        player2Left = false;
        player2Right = false;
        lastDrawState = null;
        refreshHud();
        redrawArena();
    }

    /** Aplica el moviment horitzontal mantingut a un lluitador. */
    private void applyMovement(Fighter fighter, boolean left, boolean right) {
        if (left && !right) {
            fighter.move(-1);
        }
        if (right && !left) {
            fighter.move(1);
        }
    }

    /**
     * Crea el bucle que es repeteix a cada fotograma del joc. La simulació
     * avança a passos fixos de 60 Hz encara que el refresc de pantalla
     * (vsync) siga més lent o irregular.
     */
    private AnimationTimer createGameLoop() {
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void start() {
                lastFrameNanos = 0;
                accumulatedNanos = 0;
                super.start();
            }

            @Override
            public void handle(long now) {
                updateGame(now);
            }
        };
        return timer;
    }

    /** Executa els passos de simulació deguts segons el temps transcorregut. */
    private void updateGame(long now) {
        if (lastFrameNanos == 0) {
            lastFrameNanos = now;
            refreshHud();
            redrawArenaIfChanged();
            return;
        }
        double elapsed = now - lastFrameNanos;
        lastFrameNanos = now;
        // Avoid a huge burst after the window has been paused or hidden.
        accumulatedNanos += Math.min(elapsed, NANOS_PER_STEP * MAX_STEPS_PER_FRAME);

        int steps = 0;
        while (accumulatedNanos >= NANOS_PER_STEP && steps < MAX_STEPS_PER_FRAME) {
            stepGame();
            accumulatedNanos -= NANOS_PER_STEP;
            steps++;
        }
        if (steps == MAX_STEPS_PER_FRAME) {
            accumulatedNanos = 0;
        }
        refreshHud();
        redrawArenaIfChanged();
    }

    /** Avança la partida un pas de simulació fix. */
    private void stepGame() {
        if (!match.isFinished()) {
            applyMovement(match.getPlayer1(), player1Left, player1Right);
            applyMovement(match.getPlayer2(), player2Left, player2Right);
            match.update();
        }
    }

    /**
     * Actualitza les barres de vida i el missatge d'estat de la partida.
     * Només toca els nodes de JavaFX si el valor realment ha canviat.
     */
    private void refreshHud() {
        Fighter player1 = match.getPlayer1();
        Fighter player2 = match.getPlayer2();
        int health1 = player1.getHealth();
        int health2 = player2.getHealth();
        if (health1 != shownHealth1) {
            PBHealth1.setProgress(health1 / (double) Fighter.INITIAL_HEALTH);
            shownHealth1 = health1;
        }
        if (health2 != shownHealth2) {
            PBHealth2.setProgress(health2 / (double) Fighter.INITIAL_HEALTH);
            shownHealth2 = health2;
        }

        String state;
        boolean finished;
        if (!match.isFinished()) {
            state = STATE_PLAYING;
            finished = false;
        } else if (match.isDraw()) {
            state = STATE_DRAW;
            finished = true;
        } else if (match.getWinner() == player1) {
            state = STATE_P1;
            finished = true;
        } else {
            state = STATE_P2;
            finished = true;
        }
        if (!state.equals(shownState) || finished != shownFinished) {
            showState(state, finished);
            shownState = state;
            shownFinished = finished;
        }
    }

    /** Mostra el missatge d'estat amb l'estil adequat segons si la partida ha acabat. */
    private void showState(String text, boolean finished) {
        LBGameState.setText(text);
        if (finished) {
            if (!LBGameState.getStyleClass().contains("state-won")) {
                LBGameState.getStyleClass().add("state-won");
            }
        } else {
            LBGameState.getStyleClass().remove("state-won");
        }
    }

    /** Redibuixa el Canvas només si algun lluitador ha canviat d'aspecte o posició. */
    private void redrawArenaIfChanged() {
        String current = describeVisibleState();
        if (!current.equals(lastDrawState)) {
            redrawArena();
            lastDrawState = current;
        }
    }

    /** Resumeix tot el que afecta el dibuix dels lluitadors en una cadena comparable. */
    private String describeVisibleState() {
        return describeFighter(match.getPlayer1()) + "|" + describeFighter(match.getPlayer2());
    }

    private String describeFighter(Fighter fighter) {
        return fighter.getX() + "," + fighter.getY() + "," + fighter.getDirection()
                + "," + fighter.isPunching() + "," + fighter.isBlocking();
    }

    /** Redibuixa el fons de l'arena i els dos lluitadors. */
    private void redrawArena() {
        GraphicsContext gc = CVArena.getGraphicsContext2D();
        drawBackground(gc);
        drawFighter(gc, match.getPlayer1(), COLOR_PLAYER_1);
        drawFighter(gc, match.getPlayer2(), COLOR_PLAYER_2);
    }

    /** Dibuixa el cel, el sol, els edificis i el terra de l'arena. */
    private void drawBackground(GraphicsContext gc) {
        double width = CVArena.getWidth();
        double height = CVArena.getHeight();

        gc.setFill(SKY_GRADIENT);
        gc.fillRect(0, 0, width, height);

        gc.setFill(COLOR_SUN);
        gc.fillOval(650, 40, 130, 130);

        gc.setFill(COLOR_BUILDING);
        gc.fillRect(30, 190, 80, 160);
        gc.fillRect(130, 150, 60, 200);
        gc.fillRect(210, 210, 100, 140);
        gc.fillRect(420, 170, 70, 180);
        gc.fillRect(510, 130, 90, 220);
        gc.fillRect(620, 200, 110, 150);
        gc.fillRect(750, 160, 90, 190);

        gc.setFill(COLOR_GROUND);
        gc.fillRect(0, Fighter.GROUND_Y, width, height - Fighter.GROUND_Y);
        gc.setFill(COLOR_GROUND_EDGE);
        gc.fillRect(0, Fighter.GROUND_Y, width, 6);
    }

    /** Dibuixa un lluitador segons la seua posició i el seu estat. */
    private void drawFighter(GraphicsContext gc, Fighter fighter, Color color) {
        double x = fighter.getX();
        double y = fighter.getY();
        double width = Fighter.WIDTH;
        double height = Fighter.HEIGHT;
        int direction = fighter.getDirection();

        // Ground shadow, smaller when the fighter is in the air.
        double elevation = Fighter.GROUND_Y - (y + height);
        double shadowWidth = width - 16 - elevation / 12.0;
        if (shadowWidth < 16) {
            shadowWidth = 16;
        }
        gc.setFill(COLOR_SHADOW);
        gc.fillOval(x + (width - shadowWidth) / 2.0, Fighter.GROUND_Y - 8, shadowWidth, 12);

        // Legs.
        gc.setFill(COLOR_LEGS);
        gc.fillRect(x + 14, y + 74, 12, 46);
        gc.fillRect(x + 34, y + 74, 12, 46);

        // Torso.
        gc.setFill(color);
        gc.fillRect(x + 12, y + 28, 36, 46);

        // Back arm.
        gc.setFill(COLOR_SKIN);
        if (direction == 1) {
            gc.fillRect(x + 8, y + 34, 10, 34);
        } else {
            gc.fillRect(x + 42, y + 34, 10, 34);
        }

        // Front arm: stretched while punching, hanging otherwise.
        if (fighter.isPunching()) {
            if (direction == 1) {
                gc.fillRect(x + 48, y + 38, 44, 12);
            } else {
                gc.fillRect(x - 32, y + 38, 44, 12);
            }
        } else {
            if (direction == 1) {
                gc.fillRect(x + 42, y + 34, 10, 34);
            } else {
                gc.fillRect(x + 8, y + 34, 10, 34);
            }
        }

        // Head and headband.
        gc.setFill(COLOR_SKIN);
        gc.fillOval(x + 16, y, 28, 28);
        gc.setFill(color);
        gc.fillRect(x + 16, y + 6, 28, 6);

        // Eye looking in the facing direction.
        gc.setFill(COLOR_DARK);
        if (direction == 1) {
            gc.fillOval(x + 35, y + 15, 5, 5);
        } else {
            gc.fillOval(x + 20, y + 15, 5, 5);
        }

        // Blocking shield in front of the body.
        if (fighter.isBlocking()) {
            gc.setFill(COLOR_SHIELD);
            if (direction == 1) {
                gc.fillRoundRect(x + width, y + 8, 14, height - 22, 10, 10);
            } else {
                gc.fillRoundRect(x - 14, y + 8, 14, height - 22, 10, 10);
            }
        }
    }
    //</editor-fold>
}
