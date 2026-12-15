package io.github.zeid_ibraheem.networktoolbox.outils.calculs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

/** Tests des formules, avec des valeurs calculées à la main. */
public class FormulesTest {

    private static final double PRECIS = 1e-6;

    @Test
    public void decibels() {
        assertEquals(1000, Formules.dbVersLineaire(30), PRECIS);
        assertEquals(2, Formules.dbVersLineaire(3.0103), 1e-4);      // +3 dB ≈ ×2
        assertEquals(20, Formules.lineaireVersDb(100), PRECIS);
        assertEquals(1, Formules.dbmVersMw(0), PRECIS);                // 0 dBm = 1 mW
        assertEquals(100, Formules.dbmVersMw(20), PRECIS);
        assertEquals(30, Formules.mwVersDbm(1000), PRECIS);            // 1 W = 30 dBm
        assertEquals(-30, Formules.mwVersDbm(0.001), PRECIS);
    }

    @Test
    public void longueurOndeEtFrequence() {
        assertEquals(0.125, Formules.longueurOnde(2.4e9, 1), PRECIS);       // Wi-Fi 2,4 GHz
        assertEquals(1.0 / 3, Formules.longueurOnde(900e6, 1), PRECIS);
        assertEquals(2.4e9, Formules.frequence(0.125, 1), 1);
        assertEquals(0.125 / 1.5, Formules.longueurOnde(2.4e9, 1.5), PRECIS); // plus court dans un milieu
    }

    @Test
    public void vitesses() {
        assertEquals(9.967e6, Formules.shannon(1e6, 30), 1e3);         // 1 MHz, 30 dB
        assertEquals(2400 * 2, Formules.vitesseBinaire(2400, 4), PRECIS); // 4 symboles = 2 bits
        assertEquals(2400 * 4, Formules.vitesseBinaire(2400, 16), PRECIS);
        assertEquals(6200, Formules.rapiditeMaxNyquist(3100), PRECIS);
        assertEquals(80, Formules.tempsTransfert(100e6, 10e6), PRECIS); // 100 Mo à 10 Mbit/s
    }

    @Test
    public void entropie() {
        assertEquals(1.5, Formules.entropie(new double[]{0.5, 0.25, 0.25}), PRECIS);
        assertEquals(2, Formules.entropie(new double[]{0.25, 0.25, 0.25, 0.25}), PRECIS);
        assertEquals(0, Formules.entropie(new double[]{1, 0}), PRECIS);
        doitRefuser(() -> Formules.entropie(new double[]{0.5, 0.2}));   // somme ≠ 1
        doitRefuser(() -> Formules.entropie(new double[]{1.2, -0.2}));
    }

    @Test
    public void propagation() {
        assertEquals(100.05, Formules.fspl(2.4e9, 1000), 0.01);          // 2,4 GHz à 1 km
        assertEquals(1000, Formules.distancePourPerte(2.4e9, Formules.fspl(2.4e9, 1000)), 1e-3);
        assertEquals(36, Formules.pire(20, 18, 2), PRECIS);
        assertEquals(Math.sqrt(31.25), Formules.rayonFresnel(2.4e9, 500, 500), PRECIS);
        assertEquals(39.39, Formules.gainParabole(1.2, 10e9, 0.55), 0.01);
        assertEquals(1.75, Formules.ouvertureParabole(1.2, 10e9), PRECIS);
        doitRefuser(() -> Formules.fspl(2.4e9, 0));
    }

    @Test
    public void fibre() {
        assertEquals(15.05, Formules.perteSplitter(32, 0), 0.01);       // 10·log(32)
        assertEquals(19.56, Formules.perteSplitter(64, 1.5), 0.01);
        doitRefuser(() -> Formules.perteSplitter(0, 0));
    }

    @Test
    public void bases() {
        assertEquals(255, Formules.lireBase("1111 1111", 2));
        assertEquals(255, Formules.lireBase("0xFF", 16));
        assertEquals(192, Formules.lireBase("192", 10));
        assertEquals("11000000 10101000", Formules.binaireGroupe(0xC0A8));
        assertEquals("00000001", Formules.binaireGroupe(1));
        assertEquals(8, Formules.bits(255));
        assertEquals(1, Formules.bits(0));
        doitRefuser(() -> Formules.lireBase("102", 2));
        doitRefuser(() -> Formules.lireBase("-5", 10));
        doitRefuser(() -> Formules.lireBase("", 16));
    }

    private static void doitRefuser(Runnable r) {
        try {
            r.run();
            fail("aurait dû refuser");
        } catch (IllegalArgumentException attendu) {
            // ok
        }
    }
}
