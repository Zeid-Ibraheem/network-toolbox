package io.github.zeid_ibraheem.networktoolbox.outils.vitesse;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MesuresTest {

    @Test
    public void vitesse() {
        assertEquals(80, Mesures.mbitParSeconde(10_000_000, 1_000_000_000L), 1e-9);   // 10 Mo en 1 s
        assertEquals(8, Mesures.mbitParSeconde(1_000_000, 1_000_000_000L), 1e-9);
    }

    @Test
    public void latenceEtGigue() {
        double[] t = {20, 30, 20, 40};
        assertEquals(27.5, Mesures.moyenne(t), 1e-9);
        assertEquals(20, Mesures.minimum(t), 1e-9);
        assertEquals((10 + 10 + 20) / 3.0, Mesures.gigue(t), 1e-9);
        assertEquals(0, Mesures.gigue(new double[]{15}), 1e-9);
    }
}
