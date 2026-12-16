package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Proves unitàries de la lògica de {@link Match}.
 */
public class MatchTest {

    @Test
    public void newMatchStartsWithTwoHealthyFighters() {
        Match match = new Match();

        assertEquals(Fighter.INITIAL_HEALTH, match.getPlayer1().getHealth());
        assertEquals(Fighter.INITIAL_HEALTH, match.getPlayer2().getHealth());
        assertFalse(match.isFinished());
        assertFalse(match.isDraw());
        assertNull(match.getWinner());
    }

    @Test
    public void punchOutOfRangeDealsNoDamage() {
        Match match = new Match();

        match.getPlayer1().punch();
        match.update();

        assertEquals(Fighter.INITIAL_HEALTH, match.getPlayer2().getHealth());
    }

    @Test
    public void punchDealsDamageOnlyOncePerPunch() {
        Match match = new Match();
        Fighter attacker = match.getPlayer1();
        Fighter defender = match.getPlayer2();
        placePlayer1InPunchRange(attacker, defender);

        attacker.punch();
        match.update();
        assertEquals(Fighter.INITIAL_HEALTH - Fighter.PUNCH_DAMAGE, defender.getHealth());

        int guard = 0;
        while (attacker.isPunching() && guard < 1000) {
            match.update();
            guard++;
        }

        assertEquals(Fighter.INITIAL_HEALTH - Fighter.PUNCH_DAMAGE, defender.getHealth());
    }

    @Test
    public void blockedPunchDealsNoDamage() {
        Match match = new Match();
        Fighter attacker = match.getPlayer1();
        Fighter defender = match.getPlayer2();
        placePlayer1InPunchRange(attacker, defender);
        defender.startBlock();

        attacker.punch();
        match.update();

        assertEquals(Fighter.INITIAL_HEALTH, defender.getHealth());
    }

    @Test
    public void matchFinishesWhenOneFighterLosesAllHealth() {
        Match match = new Match();
        Fighter attacker = match.getPlayer1();
        Fighter defender = match.getPlayer2();
        placePlayer1InPunchRange(attacker, defender);

        int guard = 0;
        while (!match.isFinished() && guard < 2000) {
            attacker.punch();
            match.update();
            guard++;
        }

        assertTrue(match.isFinished());
        assertFalse(match.isDraw());
        assertSame(attacker, match.getWinner());
        assertEquals(0, defender.getHealth());
    }

    @Test
    public void matchIsDrawWhenBothFightersFallAtTheSameTime() {
        Match match = new Match();
        Fighter player1 = match.getPlayer1();
        Fighter player2 = match.getPlayer2();
        placePlayer1InPunchRange(player1, player2);

        int guard = 0;
        while (!match.isFinished() && guard < 2000) {
            player1.punch();
            player2.punch();
            match.update();
            guard++;
        }

        assertTrue(match.isFinished());
        assertTrue(match.isDraw());
        assertNull(match.getWinner());
        assertEquals(0, player1.getHealth());
        assertEquals(0, player2.getHealth());
    }

    @Test
    public void restartRestoresTheInitialState() {
        Match match = new Match();
        Fighter attacker = match.getPlayer1();
        placePlayer1InPunchRange(attacker, match.getPlayer2());
        attacker.punch();
        match.update();

        match.restart();

        assertEquals(Fighter.INITIAL_HEALTH, match.getPlayer1().getHealth());
        assertEquals(Fighter.INITIAL_HEALTH, match.getPlayer2().getHealth());
        assertEquals(Match.START_X_PLAYER1, match.getPlayer1().getX());
        assertEquals(Match.START_X_PLAYER2, match.getPlayer2().getX());
        assertFalse(match.isFinished());
        assertFalse(match.isDraw());
        assertNull(match.getWinner());
    }

    /** Mou el jugador 1 fins que el seu cop de puny puga tocar el jugador 2. */
    private void placePlayer1InPunchRange(Fighter player1, Fighter player2) {
        while (player1.getX() + Fighter.WIDTH + Fighter.PUNCH_WIDTH <= player2.getX()) {
            player1.move(1);
        }
    }
}
