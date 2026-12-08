package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import mn.edu.must.sqat.GumballMachine.State;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Мини bounded model checker: гүн 0..5 хүртэлх БҮХ event дарааллыг,
 * эхний бохь 0, 1, 3 тус бүрээр гүйцэтгэж I1-I3 инвариантыг шалгана.
 */
class ExplorerTest {

    enum Ev { INSERT_COIN, EJECT_COIN, TURN_CRANK, REFILL_2 }

    static void apply(GumballMachine m, Ev e) {
        switch (e) {
            case INSERT_COIN -> m.insertCoin();
            case EJECT_COIN  -> m.ejectCoin();
            case TURN_CRANK  -> m.turnCrank();
            case REFILL_2    -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантын нэрсийг буцаана; зөрчилгүй бол null. */
    static String check(GumballMachine m) {
        StringBuilder broken = new StringBuilder();
        if (!(m.getGumballs() >= 0)) {
            broken.append("I1 ");
        }
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) {
            broken.append("I2 ");
        }
        if (m.hasCoin() != (m.getState() == State.READY)) {
            broken.append("I3 ");
        }
        return broken.length() == 0 ? null : broken.toString().trim();
    }

    /** code-ыг үндэс = events.length тооллын системээр задалж, depth урттай дараалал гаргана. */
    static Ev[] decode(long code, int depth, Ev[] events) {
        Ev[] seq = new Ev[depth];
        for (int i = depth - 1; i >= 0; i--) {
            seq[i] = events[(int) (code % events.length)];
            code /= events.length;
        }
        return seq;
    }

    @Test
    void boundedCheck_depth5_invariantsHold() {
        Ev[] events = Ev.values();
        int[] initials = {0, 1, 3};
        int maxDepth = 5;

        long total = 0;
        long violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= maxDepth; depth++) {   // гүнийг өсгөж хайна
            long count = 1;
            for (int i = 0; i < depth; i++) {
                count *= events.length;                     // 4^depth
            }
            for (int initial : initials) {
                for (long code = 0; code < count; code++) {
                    Ev[] seq = decode(code, depth, events);
                    GumballMachine m = new GumballMachine(initial);
                    for (Ev e : seq) {
                        apply(m, e);
                    }
                    total++;
                    String broken = check(m);
                    if (broken != null) {
                        violations++;
                        if (shortest == null) {             // ЭХНИЙХИЙГ хадгална = хамгийн богино
                            shortest = "эхний бохь=" + initial
                                    + ", дараалал=" + java.util.Arrays.toString(seq)
                                    + ", зөрчигдсөн инвариант=" + broken
                                    + " (төлөв=" + m.getState()
                                    + ", gumballs=" + m.getGumballs()
                                    + ", hasCoin=" + m.hasCoin() + ")";
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (гүн 0.." + maxDepth + ") ===");
        System.out.println("Шалгасан дарааллын нийт тоо: " + total);
        System.out.println("Зөрчилтэй дарааллын тоо: " + violations);
        if (shortest != null) {
            System.out.println("ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: " + shortest);
        } else {
            System.out.println("Гүн " + maxDepth + " хүртэл зөрчилгүй.");
        }

        assertEquals(0, violations, "Инвариант зөрчигдсөн. Сөрөг жишээ: " + shortest);
    }
}