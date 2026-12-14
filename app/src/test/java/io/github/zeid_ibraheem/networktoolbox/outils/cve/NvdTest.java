package io.github.zeid_ibraheem.networktoolbox.outils.cve;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NvdTest {

    @Test
    public void gravite() {
        assertEquals(Nvd.Gravite.INCONNUE, Nvd.gravite(-1));
        assertEquals(Nvd.Gravite.AUCUNE, Nvd.gravite(0));
        assertEquals(Nvd.Gravite.FAIBLE, Nvd.gravite(3.9));
        assertEquals(Nvd.Gravite.MOYENNE, Nvd.gravite(4));
        assertEquals(Nvd.Gravite.HAUTE, Nvd.gravite(8.9));
        assertEquals(Nvd.Gravite.CRITIQUE, Nvd.gravite(10));
    }

    @Test
    public void dernieresFailles() {
        assertEquals(0, Nvd.debutDesDernieres(5));
        assertEquals(80, Nvd.debutDesDernieres(100));
        assertTrue(Nvd.url("Cisco IOS XE", 80, 20).endsWith("keywordSearch=Cisco%20IOS%20XE&startIndex=80&resultsPerPage=20"));
    }
}
