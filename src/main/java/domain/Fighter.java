package domain;

/**
 * Representa un dels dos lluitadors del joc.
 *
 * Guarda la posició, la salut, la direcció a la qual mira i l'estat del salt,
 * del cop de puny i del bloqueig. La classe és Java pur (sense JavaFX) perquè
 * la lògica es puga provar amb tests unitaris sense obrir cap finestra.
 */
public class Fighter {

    //<editor-fold desc="VARIABLES GLOBALS">
    /** Amplada de l'arena: les coordenades X van de 0 fins a aquest valor. */
    public static final int ARENA_WIDTH = 860;

    /** Línia del terra: allí descansen els peus del lluitador. */
    public static final int GROUND_Y = 350;

    /** Mides del cos del lluitador. */
    public static final int WIDTH = 60;
    public static final int HEIGHT = 120;

    /** Velocitat horitzontal en píxels per fotograma. */
    public static final int SPEED = 5;

    /** Impuls inicial del salt cap amunt (negatiu perquè l'eix Y creix cap avall). */
    public static final int JUMP_STRENGTH = 20;

    /** Acceleració de la gravetat en píxels per fotograma al quadrat. */
    public static final int GRAVITY = 1;

    /** Salut inicial i dany de cada cop de puny. */
    public static final int INITIAL_HEALTH = 100;
    public static final int PUNCH_DAMAGE = 10;

    /** Fotogrames que dura el cop i fotogrames d'espera abans de poder repetir-lo. */
    public static final int PUNCH_DURATION = 12;
    public static final int PUNCH_COOLDOWN = 28;

    /** Mides i desplaçament vertical de la zona de colp (hitbox) del davant. */
    public static final int PUNCH_WIDTH = 42;
    public static final int PUNCH_HEIGHT = 24;
    public static final int PUNCH_OFFSET_Y = 34;
    //</editor-fold>

    //<editor-fold desc="PROPIETATS">
    private int x;
    private int y;
    private int direction;
    private int verticalSpeed;
    private boolean onGround;
    private int health;
    private int punchTimer;
    private int cooldownTimer;
    private boolean punchConnected;
    private boolean blocking;
    //</editor-fold>

    //<editor-fold desc="CONSTRUCTOR">

    /**
     * Crea un lluitador dempeus, mirant cap a la direcció indicada.
     *
     * @param x posició inicial (vora esquerra del cos)
     * @param direction 1 si mira cap a la dreta, -1 si mira cap a l'esquerra
     */
    public Fighter(int x, int direction) {

            // mètode a desenvolupar

    }
    //</editor-fold>

    //<editor-fold desc="MÈTODES">
    /**
     * Mou el lluitador horitzontalment dins dels límits de l'arena.
     *
     * @param sense -1 cap a l'esquerra, 1 cap a la dreta
     */
    public void move(int sense) {
        if (blocking) {
            return;
        }
        if (sense < 0) {
            direction = -1;
            x = x - SPEED;
        } else if (sense > 0) {
            direction = 1;
            x = x + SPEED;
        }
        if (x < 0) {
            x = 0;
        }
        if (x + WIDTH > ARENA_WIDTH) {
            x = ARENA_WIDTH - WIDTH;
        }
    }

    /** Inicia un salt si el lluitador és a terra i no està bloquejant. */
    public void jump() {
        if (!onGround || blocking) {
            return;
        }
        onGround = false;
        verticalSpeed = -JUMP_STRENGTH;
    }

    /**
     * Inicia un cop de puny si no està bloquejant i el refredament ha acabat.
     * Cada cop només pot encertar una vegada.
     */
    public void punch() {
        if (blocking || cooldownTimer > 0) {
            return;
        }
        punchTimer = PUNCH_DURATION;
        cooldownTimer = PUNCH_COOLDOWN;
        punchConnected = false;
    }

    /** Aixeca la guàrdia per bloquejar els cops. */
    public void startBlock() {
        blocking = true;
    }

    /** Baixa la guàrdia. */
    public void stopBlock() {
        blocking = false;
    }

    /**
     * Resta salut al lluitador, tret que estiga bloquejant.
     *
     * @param damage punts de salut que es restaran
     */
    public void takeDamage(int damage) {


        // mètode a desenvolupar



    }

    /** Marca que el cop actual ja ha encertat i no pot tornar a fer mal. */
    public void markPunchConnected() {
        punchConnected = true;
    }

    /**
     * Indica si hi ha un cop en marxa que encara no ha encertat.
     *
     * @return cert si el cop pot fer mal
     */
    public boolean isPunchActive() {
        return punchTimer > 0 && !punchConnected;
    }

    /**
     * Actualitza els temporitzadors del cop i aplica la gravetat del salt.
     * S'ha de cridar una vegada per fotograma.
     */
    public void update() {
        if (punchTimer > 0) {
            punchTimer = punchTimer - 1;
        }
        if (cooldownTimer > 0) {
            cooldownTimer = cooldownTimer - 1;
        }
        if (!onGround) {
            verticalSpeed = verticalSpeed + GRAVITY;
            y = y + verticalSpeed;
            if (y + HEIGHT >= GROUND_Y) {
                y = GROUND_Y - HEIGHT;
                verticalSpeed = 0;
                onGround = true;
            }
        }
    }

    /**
     * Indica si el lluitador encara té salut.
     *
     * @return cert si la salut és més gran que zero
     */
    public boolean isAlive() {
        return health > 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getDirection() {
        return direction;
    }

    public int getHealth() {
        return health;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isBlocking() {
        return blocking;
    }

    public boolean isPunching() {
        return punchTimer > 0;
    }

    /** Coordenada X de la zona del cop, sempre al davant del lluitador. */
    public int getPunchX() {
        if (direction == 1) {
            return x + WIDTH;
        }
        return x - PUNCH_WIDTH;
    }

    /** Coordenada Y de la zona del cop, a l'altura del pit. */
    public int getPunchY() {
        return y + PUNCH_OFFSET_Y;
    }

    public int getPunchWidth() {
        return PUNCH_WIDTH;
    }

    public int getPunchHeight() {
        return PUNCH_HEIGHT;
    }

    //</editor-fold>

}
