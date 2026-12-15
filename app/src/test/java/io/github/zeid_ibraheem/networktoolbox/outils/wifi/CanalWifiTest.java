package io.github.zeid_ibraheem.networktoolbox.outils.wifi;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CanalWifiTest {

    @Test
    public void canauxEtBandes() {
        assertEquals(1, CanalWifi.canal(2412));
        assertEquals(6, CanalWifi.canal(2437));
        assertEquals(13, CanalWifi.canal(2472));
        assertEquals(36, CanalWifi.canal(5180));
        assertEquals(100, CanalWifi.canal(5500));
        assertEquals(1, CanalWifi.canal(5955));
        assertEquals(-1, CanalWifi.canal(900));
        assertEquals("2,4", CanalWifi.bande(2437));
        assertEquals("5", CanalWifi.bande(5180));
        assertEquals("6", CanalWifi.bande(5955));
    }

    @Test
    public void niveauEtNom() {
        assertEquals(CanalWifi.Niveau.EXCELLENT, CanalWifi.niveau(-45));
        assertEquals(CanalWifi.Niveau.BON, CanalWifi.niveau(-60));
        assertEquals(CanalWifi.Niveau.MOYEN, CanalWifi.niveau(-70));
        assertEquals(CanalWifi.Niveau.FAIBLE, CanalWifi.niveau(-71));
        assertEquals("Maison", CanalWifi.nomReseau("\"Maison\""));
        assertEquals("", CanalWifi.nomReseau("<unknown ssid>"));
    }
}
