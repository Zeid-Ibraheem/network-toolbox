package io.github.zeid_ibraheem.networktoolbox.outils.wifi;

/** Wi-Fi : fréquence → bande et canal, signal (dBm) → niveau. Java pur, testé sur PC. */
public final class CanalWifi {

    public enum Niveau { EXCELLENT, BON, MOYEN, FAIBLE }

    private CanalWifi() {
    }

    /** Bande en GHz ("2,4", "5", "6"), ou "" si fréquence inconnue. */
    public static String bande(int mhz) {
        if (mhz >= 2400 && mhz < 2500) return "2,4";
        if (mhz >= 5150 && mhz < 5925) return "5";
        if (mhz >= 5925 && mhz < 7125) return "6";
        return "";
    }

    /** Numéro de canal (norme 802.11), ou -1. Ex. 2412 → 1, 2437 → 6, 5180 → 36, 5955 → 1 (6 GHz). */
    public static int canal(int mhz) {
        if (mhz == 2484) return 14;
        if (mhz >= 2412 && mhz <= 2472) return (mhz - 2407) / 5;
        if (mhz >= 5150 && mhz < 5925) return (mhz - 5000) / 5;
        if (mhz >= 5955 && mhz < 7125) return (mhz - 5950) / 5;
        return -1;
    }

    /** Repères courants : −50 dBm et plus excellent, −60 bon, −70 moyen, en dessous faible. */
    public static Niveau niveau(int rssiDbm) {
        if (rssiDbm >= -50) return Niveau.EXCELLENT;
        if (rssiDbm >= -60) return Niveau.BON;
        if (rssiDbm >= -70) return Niveau.MOYEN;
        return Niveau.FAIBLE;
    }

    /** Android donne "<unknown ssid>" ou le nom entre guillemets : on nettoie. */
    public static String nomReseau(String ssid) {
        if (ssid == null || ssid.isEmpty() || ssid.equals("<unknown ssid>")) return "";
        if (ssid.length() >= 2 && ssid.startsWith("\"") && ssid.endsWith("\"")) return ssid.substring(1, ssid.length() - 1);
        return ssid;
    }
}
