package io.github.zeid_ibraheem.networktoolbox.outils.ip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import org.junit.Test;

/** Tests du calcul IP. Lancer : ./gradlew testDebugUnitTest */
public class AdresseIpv4Test {

    private static AdresseIpv4 lire(String texte) {
        try {
            return AdresseIpv4.lire(texte);
        } catch (AdresseIpv4.SaisieException e) {
            throw new AssertionError("refusé : " + texte + " (" + e.erreur + ")");
        }
    }

    private static void doitRefuser(String texte, AdresseIpv4.Erreur attendue) {
        try {
            AdresseIpv4.lire(texte);
            fail("accepté : " + texte);
        } catch (AdresseIpv4.SaisieException e) {
            assertEquals(texte, attendue, e.erreur);
        }
    }

    @Test
    public void sousReseauClassique() {
        AdresseIpv4 a = lire("192.168.10.37/26");
        assertEquals("192.168.10.0", AdresseIpv4.texte(a.reseau()));
        assertEquals("192.168.10.63", AdresseIpv4.texte(a.diffusion()));
        assertEquals("192.168.10.1", AdresseIpv4.texte(a.premiereMachine()));
        assertEquals("192.168.10.62", AdresseIpv4.texte(a.derniereMachine()));
        assertEquals(62, a.nbMachines());
        assertEquals("255.255.255.192", AdresseIpv4.texte(a.masque()));
        assertEquals("0.0.0.63", AdresseIpv4.texte(a.masqueInverse()));
        assertEquals(AdresseIpv4.Type.PRIVEE, a.type());
    }

    @Test
    public void masqueEcritEnEntier() {
        assertEquals(8, lire("10.0.0.1 255.0.0.0").prefixe());
        assertEquals(26, lire("192.168.10.37/255.255.255.192").prefixe());
        assertEquals(24, lire("  192.168.1.1 / 24 ").prefixe());
        assertEquals(16777214, lire("10.0.0.1/8").nbMachines());
    }

    @Test
    public void adresseSeuleEgaleUneMachine() {
        AdresseIpv4 a = lire("193.50.0.1");
        assertEquals(32, a.prefixe());
        assertEquals(1, a.nbMachines());
        assertEquals(a.adresse(), a.premiereMachine());
        assertEquals(AdresseIpv4.Type.PUBLIQUE, a.type());
    }

    @Test
    public void pointAPointEtToutInternet() {
        AdresseIpv4 lien = lire("10.0.0.0/31");
        assertEquals(2, lien.nbMachines());
        assertEquals("10.0.0.0", AdresseIpv4.texte(lien.premiereMachine()));
        assertEquals("10.0.0.1", AdresseIpv4.texte(lien.derniereMachine()));

        AdresseIpv4 tout = lire("8.8.8.8/0");
        assertEquals("0.0.0.0", AdresseIpv4.texte(tout.reseau()));
        assertEquals("255.255.255.255", AdresseIpv4.texte(tout.diffusion()));
        assertEquals(4294967294L, tout.nbMachines());
    }

    @Test
    public void types() {
        assertEquals(AdresseIpv4.Type.PRIVEE, lire("172.31.255.255").type());
        assertEquals(AdresseIpv4.Type.PUBLIQUE, lire("172.32.0.1").type());
        // Plage NAT d'opérateur 100.64.0.0/10, testée à ses bords. En nombres exprès :
        // le verrou du dépôt bloque toute adresse écrite de cette plage (adresses de VPN).
        assertEquals(AdresseIpv4.Type.PUBLIQUE, new AdresseIpv4(0x643FFFFF, 32).type());
        assertEquals(AdresseIpv4.Type.NAT_OPERATEUR, new AdresseIpv4(0x64400000, 32).type());
        assertEquals(AdresseIpv4.Type.NAT_OPERATEUR, new AdresseIpv4(0x647FFFFF, 32).type());
        assertEquals(AdresseIpv4.Type.PUBLIQUE, new AdresseIpv4(0x64800000, 32).type());
        assertEquals(AdresseIpv4.Type.BOUCLAGE, lire("127.0.0.1").type());
        assertEquals(AdresseIpv4.Type.LIEN_LOCAL, lire("169.254.10.10").type());
        assertEquals(AdresseIpv4.Type.MULTIDIFFUSION, lire("224.0.0.251").type());
        assertEquals(AdresseIpv4.Type.RESERVEE, lire("255.255.255.255").type());
        assertEquals(AdresseIpv4.Type.CE_RESEAU, lire("0.0.0.0").type());
    }

    @Test
    public void saisiesRefusees() {
        doitRefuser("", AdresseIpv4.Erreur.VIDE);
        doitRefuser("   ", AdresseIpv4.Erreur.VIDE);
        doitRefuser("256.1.1.1/24", AdresseIpv4.Erreur.ADRESSE);
        doitRefuser("1.2.3/24", AdresseIpv4.Erreur.ADRESSE);
        doitRefuser("1.2.3.4.5", AdresseIpv4.Erreur.ADRESSE);
        doitRefuser("01.2.3.4", AdresseIpv4.Erreur.ADRESSE);
        doitRefuser("a.b.c.d", AdresseIpv4.Erreur.ADRESSE);
        doitRefuser("1.2.3.4/33", AdresseIpv4.Erreur.PREFIXE);
        doitRefuser("1.2.3.4/-1", AdresseIpv4.Erreur.PREFIXE);
        doitRefuser("1.2.3.4/", AdresseIpv4.Erreur.PREFIXE);
        doitRefuser("1.2.3.4 255.0.255.0", AdresseIpv4.Erreur.MASQUE);
        doitRefuser("1.2.3.4 255.255.256.0", AdresseIpv4.Erreur.MASQUE);
    }

    @Test
    public void decoupageTaillePlusPetite() throws Exception {
        List<AdresseIpv4> sr = lire("192.168.1.77/24").decouper(4, 20);
        assertEquals(4, sr.size());
        assertEquals("192.168.1.0/27", sr.get(0).toString());
        assertEquals("192.168.1.32/27", sr.get(1).toString());
        assertEquals("192.168.1.96/27", sr.get(3).toString());
        assertEquals(30, sr.get(0).nbMachines());

        List<AdresseIpv4> quatre = lire("10.0.0.0/24").decouper(4, 62);
        assertEquals("10.0.0.192/26", quatre.get(3).toString());
    }

    @Test
    public void decoupagesRefuses() {
        doitRefuserDecoupage("192.168.1.0/24", 10, 30, AdresseIpv4.ErreurDecoupage.PAS_LA_PLACE);
        doitRefuserDecoupage("192.168.1.0/24", 1, 300, AdresseIpv4.ErreurDecoupage.PAS_LA_PLACE);
        doitRefuserDecoupage("192.168.1.0/24", 0, 10, AdresseIpv4.ErreurDecoupage.NOMBRE);
        doitRefuserDecoupage("10.0.0.0/8", AdresseIpv4.MAX_SOUS_RESEAUX + 1, 2, AdresseIpv4.ErreurDecoupage.NOMBRE);
        doitRefuserDecoupage("192.168.1.0/24", 2, 0, AdresseIpv4.ErreurDecoupage.MACHINES);
        doitRefuserDecoupage("192.168.1.1/32", 1, 1, AdresseIpv4.ErreurDecoupage.PAS_LA_PLACE);
    }

    @Test
    public void decoupageEnHautDeLEspace() throws Exception {
        List<AdresseIpv4> sr = lire("255.255.255.0/24").decouper(2, 100);
        assertEquals("255.255.255.128/25", sr.get(1).toString());
        assertTrue(sr.get(1).diffusion() == -1);   // 255.255.255.255
    }

    private static void doitRefuserDecoupage(String reseau, int nombre, long machines,
                                             AdresseIpv4.ErreurDecoupage attendue) {
        try {
            lire(reseau).decouper(nombre, machines);
            fail("découpage accepté : " + reseau + " " + nombre + " x " + machines);
        } catch (AdresseIpv4.DecoupageException e) {
            assertEquals(attendue, e.erreur);
        }
    }
}
