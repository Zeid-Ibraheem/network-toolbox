package io.github.zeid_ibraheem.networktoolbox.outils.antennes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class QualiteSignalTest {

    @Test
    public void seuils() {
        assertEquals(QualiteSignal.Niveau.EXCELLENT, QualiteSignal.depuisRsrp(-75));
        assertEquals(QualiteSignal.Niveau.EXCELLENT, QualiteSignal.depuisRsrp(-80));
        assertEquals(QualiteSignal.Niveau.BON, QualiteSignal.depuisRsrp(-85));
        assertEquals(QualiteSignal.Niveau.MOYEN, QualiteSignal.depuisRsrp(-100));
        assertEquals(QualiteSignal.Niveau.FAIBLE, QualiteSignal.depuisRsrp(-101));
        assertTrue(!QualiteSignal.valide(Integer.MAX_VALUE));
        assertTrue(QualiteSignal.valide(-95));
    }
}
