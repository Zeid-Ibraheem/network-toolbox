package io.github.zeid_ibraheem.networktoolbox.outils.domaine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AnalyseDnsTest {

    @Test
    public void nettoyageDuNom() {
        assertEquals("exemple.fr", AnalyseDns.nettoyerNom("  https://Exemple.fr/page?x=1 "));
        assertEquals("univ-lorraine.fr", AnalyseDns.nettoyerNom("univ-lorraine.fr."));
        assertEquals("mail.sous.exemple.com", AnalyseDns.nettoyerNom("mail.sous.exemple.com"));
        assertEquals(null, AnalyseDns.nettoyerNom("pas un domaine"));
        assertEquals(null, AnalyseDns.nettoyerNom("exemple"));
        assertEquals(null, AnalyseDns.nettoyerNom("-exemple.fr"));
        assertEquals(null, AnalyseDns.nettoyerNom(""));
    }

    @Test
    public void txtEnMorceaux() {
        assertEquals("v=spf1 include:_spf.google.com ~all", AnalyseDns.texteTxt("\"v=spf1 include:_spf.google.com\" \" ~all\""));
        assertTrue(AnalyseDns.estSpf("v=spf1 -all"));
        assertTrue(AnalyseDns.estDmarc("v=DMARC1; p=reject"));
    }

    @Test
    public void dmarc() {
        assertEquals("reject", AnalyseDns.politiqueDmarc("v=DMARC1; p=reject; rua=mailto:a@b.fr"));
        assertEquals("none", AnalyseDns.politiqueDmarc("v=DMARC1;p=none"));
        assertEquals(null, AnalyseDns.politiqueDmarc("v=DMARC1; rua=mailto:a@b.fr"));
        assertEquals(AnalyseDns.Etat.BON, AnalyseDns.etatDmarc("quarantine"));
        assertEquals(AnalyseDns.Etat.ATTENTION, AnalyseDns.etatDmarc("none"));
        assertEquals(AnalyseDns.Etat.PROBLEME, AnalyseDns.etatDmarc(null));
    }

    @Test
    public void certificat() {
        long jour = 24L * 3600 * 1000;
        assertEquals(10, AnalyseDns.joursRestants(10 * jour + 5, 0));
        assertEquals(-1, AnalyseDns.joursRestants(0, 5));            // expiré depuis peu
        assertEquals(AnalyseDns.Etat.BON, AnalyseDns.etatCertificat(90));
        assertEquals(AnalyseDns.Etat.ATTENTION, AnalyseDns.etatCertificat(30));
        assertEquals(AnalyseDns.Etat.PROBLEME, AnalyseDns.etatCertificat(-1));
    }
}
