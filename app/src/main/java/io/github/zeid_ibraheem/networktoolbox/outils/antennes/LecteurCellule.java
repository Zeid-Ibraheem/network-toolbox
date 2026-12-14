package io.github.zeid_ibraheem.networktoolbox.outils.antennes;

import android.annotation.SuppressLint;
import android.os.Build;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityNr;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoNr;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthNr;
import android.telephony.TelephonyManager;

import androidx.annotation.RequiresApi;

import java.util.List;

/**
 * Lit l'antenne à laquelle le téléphone est connecté (API TelephonyManager, hors cours).
 * Android exige la permission de localisation : l'écran la demande AVANT d'appeler lire().
 */
public final class LecteurCellule {

    /** Ce qu'on sait de l'antenne. Integer.MAX_VALUE = valeur inconnue. */
    public static final class Cellule {
        public String generation = "?";   // 2G, 3G, 4G, 5G
        public String radio = "";         // pour OpenCelliD : LTE ou NR
        public int mcc = Integer.MAX_VALUE;   // pays (208 = France)
        public int mnc = Integer.MAX_VALUE;   // opérateur
        public long zone = Long.MAX_VALUE;    // TAC (zone de suivi)
        public long id = Long.MAX_VALUE;      // identifiant de la cellule
        public int canal = Integer.MAX_VALUE; // EARFCN (4G) ou NR-ARFCN (5G) : fixe la fréquence
        public int rsrp = Integer.MAX_VALUE;  // puissance reçue, dBm
        public int rsrq = Integer.MAX_VALUE;  // qualité, dB
        public int sinr = Integer.MAX_VALUE;  // signal / (bruit + interférences), dB
        public int dbm = Integer.MAX_VALUE;   // force du signal, pour la 2G/3G
    }

    private LecteurCellule() {
    }

    /** null si aucune antenne (mode avion, pas de SIM, localisation coupée). */
    @SuppressLint("MissingPermission")   // la permission est vérifiée par l'écran juste avant
    public static Cellule lire(TelephonyManager tm) {
        List<CellInfo> infos = tm.getAllCellInfo();
        if (infos == null) return null;
        for (CellInfo info : infos) {
            if (!info.isRegistered()) continue;   // on garde seulement l'antenne utilisée
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && info instanceof CellInfoNr) return lireNr((CellInfoNr) info);
            if (info instanceof CellInfoLte) return lireLte((CellInfoLte) info);
            Cellule c = new Cellule();
            if (info instanceof CellInfoWcdma) {
                c.generation = "3G";
                c.dbm = ((CellInfoWcdma) info).getCellSignalStrength().getDbm();
            } else if (info instanceof CellInfoGsm) {
                c.generation = "2G";
                c.dbm = ((CellInfoGsm) info).getCellSignalStrength().getDbm();
            }
            return c;
        }
        return null;
    }

    private static Cellule lireLte(CellInfoLte info) {
        Cellule c = new Cellule();
        c.generation = "4G";
        c.radio = "LTE";
        CellIdentityLte id = info.getCellIdentity();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            c.mcc = nombre(id.getMccString());
            c.mnc = nombre(id.getMncString());
        } else {
            c.mcc = ancienMcc(id);
            c.mnc = ancienMnc(id);
        }
        c.zone = id.getTac();
        c.id = id.getCi();
        c.canal = id.getEarfcn();
        CellSignalStrengthLte s = info.getCellSignalStrength();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            c.rsrp = s.getRsrp();
            c.rsrq = s.getRsrq();
            c.sinr = s.getRssnr();
        } else {
            c.rsrp = s.getDbm();
        }
        return c;
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private static Cellule lireNr(CellInfoNr info) {
        Cellule c = new Cellule();
        c.generation = "5G";
        c.radio = "NR";
        CellIdentityNr id = (CellIdentityNr) info.getCellIdentity();
        c.mcc = nombre(id.getMccString());
        c.mnc = nombre(id.getMncString());
        c.zone = id.getTac();
        c.id = id.getNci();
        c.canal = id.getNrarfcn();
        CellSignalStrengthNr s = (CellSignalStrengthNr) info.getCellSignalStrength();
        c.rsrp = s.getSsRsrp();
        c.rsrq = s.getSsRsrq();
        c.sinr = s.getSsSinr();
        return c;
    }

    @SuppressWarnings("deprecation")   // remplacé par getMccString() depuis Android 9
    private static int ancienMcc(CellIdentityLte id) {
        return id.getMcc();
    }

    @SuppressWarnings("deprecation")
    private static int ancienMnc(CellIdentityLte id) {
        return id.getMnc();
    }

    /** "208" → 208, null ou vide → inconnu. */
    private static int nombre(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException | NullPointerException e) {
            return Integer.MAX_VALUE;
        }
    }
}
