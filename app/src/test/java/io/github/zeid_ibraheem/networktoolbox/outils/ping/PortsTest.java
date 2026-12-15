package io.github.zeid_ibraheem.networktoolbox.outils.ping;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.util.Arrays;

import org.junit.Test;

public class PortsTest {

    private static java.util.List<Integer> lire(String t) {
        try {
            return Ports.lire(t);
        } catch (Ports.ListeException e) {
            throw new AssertionError("refusé : " + t);
        }
    }

    @Test
    public void lireListe() {
        assertEquals(Arrays.asList(22, 80, 443), lire("443, 22 80,22"));
        assertEquals(Arrays.asList(8000, 8001, 8002), lire("8000-8002"));
        assertEquals(12, lire(Ports.COURANTS).size());
    }

    @Test
    public void refus() {
        for (String t : new String[]{"", "0", "70000", "abc", "90-80", "1-100", "1-2-3"}) {
            try {
                Ports.lire(t);
                fail("accepté : " + t);
            } catch (Ports.ListeException e) {
                // attendu
            }
        }
        assertEquals(40, Ports.perte(3, 5));
        assertEquals(0, Ports.perte(5, 5));
    }
}
