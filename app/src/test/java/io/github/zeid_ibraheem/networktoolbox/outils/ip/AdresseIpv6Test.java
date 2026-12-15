package io.github.zeid_ibraheem.networktoolbox.outils.ip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.math.BigInteger;

import org.junit.Test;

/** Tests du calcul IPv6 (adresses de documentation 2001:db8::/32). */
public class AdresseIpv6Test {

    private static AdresseIpv6 lire(String t) {
        try {
            return AdresseIpv6.lire(t);
        } catch (AdresseIpv4.SaisieException e) {
            throw new AssertionError("refusé : " + t);
        }
    }

    @Test
    public void reseauEtDerniere() {
        AdresseIpv6 a = lire("2001:DB8:abcd:12::1/64");
        assertEquals("2001:db8:abcd:12::", AdresseIpv6.courte(a.reseau()));
        assertEquals("2001:db8:abcd:12:ffff:ffff:ffff:ffff", AdresseIpv6.courte(a.derniere()));
        assertEquals(64, a.bitsHote());
        assertEquals(BigInteger.ONE, a.nbReseaux64());
        assertEquals(new BigInteger("256"), lire("2001:db8:ab00::/56").nbReseaux64());
    }

    @Test
    public void formes() {
        AdresseIpv6 a = lire("2001:0db8:0000:0000:0000:ff00:0042:8329");
        assertEquals("2001:db8::ff00:42:8329", AdresseIpv6.courte(a.adresse()));
        assertEquals("2001:0db8:0000:0000:0000:ff00:0042:8329", AdresseIpv6.complete(a.adresse()));
        // une seule suite de 0 → pas de "::" (RFC 5952)
        assertEquals("2001:db8:0:1:1:1:1:1", AdresseIpv6.courte(lire("2001:db8:0:1:1:1:1:1").adresse()));
        assertEquals("::", AdresseIpv6.courte(BigInteger.ZERO));
        assertEquals("::1", AdresseIpv6.courte(BigInteger.ONE));
        assertEquals("2001:db8::/128", lire("2001:db8::").toString());
    }

    @Test
    public void types() {
        assertEquals(AdresseIpv6.Type.DOCUMENTATION, lire("2001:db8::1").type());
        assertEquals(AdresseIpv6.Type.GLOBALE, lire("2a01:e0a::1").type());
        assertEquals(AdresseIpv6.Type.LIEN_LOCAL, lire("fe80::1").type());
        assertEquals(AdresseIpv6.Type.LOCALE_UNIQUE, lire("fd12:3456::1").type());
        assertEquals(AdresseIpv6.Type.MULTIDIFFUSION, lire("ff02::1").type());
        assertEquals(AdresseIpv6.Type.BOUCLAGE, lire("::1").type());
        assertEquals(AdresseIpv6.Type.NON_SPECIFIEE, lire("::").type());
        assertEquals(AdresseIpv6.Type.IPV4_MAPPEE, lire("::ffff:192.0.2.1").type());
    }

    @Test
    public void saisiesRefusees() {
        String[] fausses = {"2001:db8:::1", "2001:db8::1::2", "1:2:3:4:5:6:7", "12345::", "2001:db8::g", "1:2:3:4:5:6:7:8:9"};
        for (String t : fausses) {
            try {
                AdresseIpv6.lire(t);
                fail("accepté : " + t);
            } catch (AdresseIpv4.SaisieException e) {
                assertEquals(t, AdresseIpv4.Erreur.ADRESSE, e.erreur);
            }
        }
        try {
            AdresseIpv6.lire("2001:db8::/129");
            fail();
        } catch (AdresseIpv4.SaisieException e) {
            assertEquals(AdresseIpv4.Erreur.PREFIXE, e.erreur);
        }
        assertTrue(AdresseIpv6.estUneAdresse("2001:db8::1"));
        assertFalse(AdresseIpv6.estUneAdresse("192.0.2.1"));
    }
}
