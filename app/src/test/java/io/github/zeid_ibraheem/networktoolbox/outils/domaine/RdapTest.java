package io.github.zeid_ibraheem.networktoolbox.outils.domaine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.json.JSONException;
import org.junit.Test;

/** Réponse RDAP réduite, même structure que celle d'un vrai registre. */
public class RdapTest {

    private static final String JSON = "{\"objectClassName\":\"domain\",\"ldhName\":\"exemple.fr\","
            + "\"events\":[{\"eventAction\":\"registration\",\"eventDate\":\"2001-05-21T00:00:00Z\"},"
            + "{\"eventAction\":\"expiration\",\"eventDate\":\"2027-05-21T10:30:00.123Z\"}],"
            + "\"entities\":[{\"roles\":[\"technical\"],\"handle\":\"TECH-1\"},"
            + "{\"roles\":[\"registrar\"],\"handle\":\"R-42\",\"vcardArray\":[\"vcard\",[[\"version\",{},\"text\",\"4.0\"],"
            + "[\"fn\",{},\"text\",\"Registraire Exemple SAS\"]]]}]}";

    @Test
    public void lireDomaine() throws JSONException {
        Rdap.Infos i = Rdap.lire(JSON);
        assertEquals("Registraire Exemple SAS", i.registraire);
        assertEquals(990403200000L, i.creation);      // 21/05/2001 à 0 h UTC
        assertEquals(1810857600000L, i.expiration);   // 21/05/2027 à 0 h UTC
    }

    @Test
    public void pasUnDomaine() {
        try {
            Rdap.lire("{\"objectClassName\":\"entity\"}");
            fail("accepté");
        } catch (JSONException e) {
            // attendu
        }
    }

    @Test
    public void dateIllisible() {
        assertEquals(-1, Rdap.date("hier"));
    }
}
