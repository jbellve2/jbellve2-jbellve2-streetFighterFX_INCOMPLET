package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Proves unitàries de la lògica de {@link Fighter}.
 */
public class FighterTest {

    @Test
    public void moveStopsAtArenaBounds() {
        Fighter fighter = new Fighter(0, 1);

        fighter.move(-1);

        assertEquals(0, fighter.getX());
        assertEquals(-1, fighter.getDirection());

        int guard = 0;
        while (fighter.getX() < Fighter.ARENA_WIDTH - Fighter.WIDTH && guard < 1000) {
            fighter.move(1);
            guard++;
        }

        assertEquals(Fighter.ARENA_WIDTH - Fighter.WIDTH, fighter.getX());
        assertEquals(1, fighter.getDirection());
    }

    @Test
    public void jumpLiftsTheFighterAndGravityBringsItBack() {
        Fighter fighter = new Fighter(100, 1);
        int groundY = Fighter.GROUND_Y - Fighter.HEIGHT;
        assertTrue(fighter.isOnGround());
        assertEquals(groundY, fighter.getY());

        fighter.jump();
        assertFalse(fighter.isOnGround());

        fighter.update();
        assertTrue(fighter.getY() < groundY);

        int guard = 0;
        while (!fighter.isOnGround() && guard < 1000) {
            fighter.update();
            guard++;
        }

        assertTrue(fighter.isOnGround());
        assertEquals(groundY, fighter.getY());
    }

    @Test
    public void jumpIsIgnoredWhileBlocking() {
        Fighter fighter = new Fighter(100, 1);
        fighter.startBlock();

        fighter.jump();
        assertTrue(fighter.isOnGround());

        fighter.stopBlock();
        fighter.jump();
        assertFalse(fighter.isOnGround());
    }

    @Test
    public void punchHasCooldownAndOnlyHitsOnce() {
        Fighter fighter = new Fighter(100, 1);

        fighter.punch();
        assertTrue(fighter.isPunching());
        assertTrue(fighter.isPunchActive());

        fighter.markPunchConnected();
        assertFalse(fighter.isPunchActive());

        int guard = 0;
        while (fighter.isPunching() && guard < 1000) {
            fighter.update();
            guard++;
        }
        assertFalse(fighter.isPunching());

        fighter.punch();
        assertFalse(fighter.isPunching());

        guard = 0;
        while (guard < Fighter.PUNCH_COOLDOWN) {
            fighter.update();
            guard++;
        }

        fighter.punch();
        assertTrue(fighter.isPunching());
        assertTrue(fighter.isPunchActive());
    }

    @Test
    public void punchHitboxIsAlwaysInFront() {
        Fighter fighter = new Fighter(200, 1);
        assertEquals(200 + Fighter.WIDTH, fighter.getPunchX());
        assertEquals(fighter.getY() + Fighter.PUNCH_OFFSET_Y, fighter.getPunchY());

        fighter.move(-1);
        assertEquals(195 - Fighter.PUNCH_WIDTH, fighter.getPunchX());
    }

    @Test
    public void blockPreventsDamageAndMovement() {
        Fighter fighter = new Fighter(200, 1);

        fighter.takeDamage(10);
        assertEquals(90, fighter.getHealth());

        fighter.startBlock();
        fighter.takeDamage(10);
        assertEquals(90, fighter.getHealth());

        int xBefore = fighter.getX();
        fighter.move(1);
        assertEquals(xBefore, fighter.getX());

        fighter.stopBlock();
        fighter.takeDamage(10);
        assertEquals(80, fighter.getHealth());
        fighter.move(1);
        assertEquals(xBefore + Fighter.SPEED, fighter.getX());
    }

    @Test
    public void healthNeverGoesBelowZero() {
        Fighter fighter = new Fighter(100, 1);

        fighter.takeDamage(999);

        assertEquals(0, fighter.getHealth());
        assertFalse(fighter.isAlive());
    }

    @Test
    public void punchIsIgnoredWhileBlocking() {
        Fighter fighter = new Fighter(100, 1);
        fighter.startBlock();

        fighter.punch();

        assertFalse(fighter.isPunching());
    }
}
