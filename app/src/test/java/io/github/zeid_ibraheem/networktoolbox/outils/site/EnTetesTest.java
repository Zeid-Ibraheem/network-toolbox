package io.github.zeid_ibraheem.networktoolbox.outils.site;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

public class EnTetesTest {

    @Test
    public void hsts() {
        assertEquals(31536000L, EnTetes.maxAgeHsts("max-age=31536000; includeSubDomains"));
        assertTrue(EnTetes.hstsBon("max-age=31536000"));
        assertFalse(EnTetes.hstsBon("max-age=3600"));
        assertEquals(-1, EnTetes.maxAgeHsts(null));
        assertEquals(-1, EnTetes.maxAgeHsts("includeSubDomains"));
    }

    @Test
    public void autres() {
        Map<String, String> m = new HashMap<>();
        m.put("x-content-type-options", "nosniff");
        assertEquals("nosniff", EnTetes.valeur(m, "X-Content-Type-Options"));
        assertTrue(EnTetes.nosniff("NoSniff "));
        assertTrue(EnTetes.antiIntegration("SAMEORIGIN", null));
        assertTrue(EnTetes.antiIntegration(null, "default-src 'self'; frame-ancestors 'none'"));
        assertFalse(EnTetes.antiIntegration("ALLOWALL", "default-src 'self'"));
        assertTrue(EnTetes.versionVisible("Apache/2.4.41 (Ubuntu)"));
        assertFalse(EnTetes.versionVisible("nginx"));
        assertFalse(EnTetes.versionVisible("cloudflare"));
    }
}
