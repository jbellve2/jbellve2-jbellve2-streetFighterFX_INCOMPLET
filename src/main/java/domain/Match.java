package domain;

/**
 * Estat complet d'una partida de lluita: els dos lluitadors, els cops
 * encertats, el guanyador i si la partida ja ha acabat o ha quedat en empat.
 */
public class Match {

    //<editor-fold desc="VARIABLES GLOBALS">

    /** Posició inicial del jugador 1 (vora esquerra de l'arena). */
    public static final int START_X_PLAYER1 = 130;

    /** Posició inicial del jugador 2 (vora dreta de l'arena). */
    public static final int START_X_PLAYER2 = 670;

    //</editor-fold>

    //<editor-fold desc="PROPIETATS">

    private Fighter player1;
    private Fighter player2;
    private boolean finished;
    private boolean draw;
    private Fighter winner;

    //</editor-fold>

    //<editor-fold desc="CONSTRUCTORS">


    /** Crea una partida nova amb els dos lluitadors a la posició inicial. */
    public Match() {
        restart();
    }

    //</editor-fold>

    //<editor-fold desc="MÈTODES">


    /** Torna a col·locar els dos lluitadors a la posició inicial i amb tota la salut. */
    public void restart() {
        player1 = new Fighter(START_X_PLAYER1, 1);
        player2 = new Fighter(START_X_PLAYER2, -1);
        finished = false;
        draw = false;
        winner = null;
    }

    /**
     * Avança un fotograma de la partida: actualitza els lluitadors, comprova
     * si algun cop encerta l'adversari i mira si la partida ha acabat.
     */
    public void update() {
        if (finished) {
            return;
        }
        player1.update();
        player2.update();
        checkPunch(player1, player2);
        checkPunch(player2, player1);
        checkEnd();
    }

    public Fighter getPlayer1() {
        return player1;
    }

    public Fighter getPlayer2() {
        return player2;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isDraw() {
        return draw;
    }

    /**
     * Lluitador guanyador, o {@code null} si la partida no ha acabat o és empat.
     *
     * @return el lluitador guanyador o null
     */
    public Fighter getWinner() {
        return winner;
    }

    /** Comprova si el cop actiu de l'atacant toca el cos del defensor. */
    private void checkPunch(Fighter attacker, Fighter defender) {
        if (!attacker.isPunchActive()) {
            return;
        }
        boolean hits = rectanglesOverlap(
                attacker.getPunchX(), attacker.getPunchY(),
                attacker.getPunchWidth(), attacker.getPunchHeight(),
                defender.getX(), defender.getY(),
                Fighter.WIDTH, Fighter.HEIGHT);
        if (hits) {
            defender.takeDamage(Fighter.PUNCH_DAMAGE);
            attacker.markPunchConnected();
        }
    }

    /** Diu si dos rectangles (x, y, amplada, alçada) es superposen. */
    private boolean rectanglesOverlap(int x1, int y1, int width1, int height1,
                                      int x2, int y2, int width2, int height2) {
        boolean overlapX = x1 < x2 + width2 && x1 + width1 > x2;
        boolean overlapY = y1 < y2 + height2 && y1 + height1 > y2;
        return overlapX && overlapY;
    }

    /** Marca la partida com a acabada i decideix el guanyador o l'empat. */
    private void checkEnd() {
        boolean alive1 = player1.isAlive();
        boolean alive2 = player2.isAlive();
        if (alive1 && alive2) {
            return;
        }
        finished = true;
        if (!alive1 && !alive2) {
            draw = true;
            winner = null;
        } else if (alive1) {
            winner = player1;
        } else {
            winner = player2;
        }
    }
    //</editor-fold>

}
