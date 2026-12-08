package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import mn.edu.must.sqat.GumballMachine.State;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // ---------- Эхлэл ----------

    @Test
    void init_positiveGumballs_goesIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_zeroGumballs_goesSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE ----------

    @Test
    void idle_insertCoin_goesReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_addsGumballsStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- READY ----------

    @Test
    void ready_insertCoin_ignoredStaysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_ejectCoin_goesIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_turnCrank_gumballsGreaterThan1_goesIdle() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(1, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_gumballsEquals1_goesSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_addsGumballsStaysReady() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();
        assertTrue(m.refill(3));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- SOLD_OUT ----------

    @Test
    void soldOut_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_goesIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- refill(n <= 0): бүх төлөвт үл тоомсорлоно ----------

    @Test
    void any_refillNonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---------- Регресс: model checker-ийн сөрөг жишээ ----------

    @Test
    void regression_lastGumballSold_soldOutHasNoCoin() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());   // I3: hasCoin == true <=> state == READY
    }
}