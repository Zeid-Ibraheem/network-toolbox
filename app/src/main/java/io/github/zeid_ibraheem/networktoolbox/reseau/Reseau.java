package io.github.zeid_ibraheem.networktoolbox.reseau;

import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import io.github.zeid_ibraheem.networktoolbox.BuildConfig;

/**
 * Seul endroit qui parle au réseau.
 * Requête HTTP comme dans le cours (p. 44). À appeler HORS du thread principal (p. 45).
 * Permission INTERNET : dans le manifeste (p. 43).
 */
public final class Reseau {

    /** Délai max : connexion et lecture (cours p. 44). */
    private static final int DELAI_MS = 5000;
    /** Réponse max : 1 Mo, au-delà on arrête. */
    private static final int TAILLE_MAX = 1_000_000;

    /** Le serveur a répondu, mais pas avec le code 200. */
    public static final class ErreurServeur extends IOException {
        private static final long serialVersionUID = 1L;

        ErreurServeur(int code) {
            super("code HTTP " + code);
        }
    }

    private Reseau() {
    }

    /** GET → texte de la réponse. HTTPS seulement (le HTTP en clair est bloqué, p. 43). */
    public static String telecharger(String adresse) throws IOException {
        if (!adresse.startsWith("https://")) throw new IOException("HTTPS obligatoire");

        HttpURLConnection c = (HttpURLConnection) new URL(adresse).openConnection();
        c.setConnectTimeout(DELAI_MS);
        c.setReadTimeout(DELAI_MS);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("User-Agent", "network-toolbox/" + BuildConfig.VERSION_NAME);
        try {
            if (c.getResponseCode() != HttpURLConnection.HTTP_OK) throw new ErreurServeur(c.getResponseCode());
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder texte = new StringBuilder();
                String ligne;
                while ((ligne = r.readLine()) != null) {
                    texte.append(ligne);
                    if (texte.length() > TAILLE_MAX) throw new IOException("réponse trop grosse");
                }
                return texte.toString();
            }
        } finally {
            c.disconnect();
        }
    }

    /**
     * Date de fin du certificat HTTPS d'un site (en ms). Si le certificat est expiré ou faux,
     * Android refuse la connexion : on reçoit alors une IOException (SSLHandshakeException).
     */
    public static long finCertificat(String domaine) throws IOException {
        HttpsURLConnection c = (HttpsURLConnection) new URL("https://" + domaine).openConnection();
        c.setConnectTimeout(DELAI_MS);
        c.setReadTimeout(DELAI_MS);
        try {
            c.connect();
            Certificate[] chaine = c.getServerCertificates();   // [0] = certificat du site
            if (chaine.length == 0 || !(chaine[0] instanceof X509Certificate)) throw new IOException("pas de certificat");
            return ((X509Certificate) chaine[0]).getNotAfter().getTime();
        } finally {
            c.disconnect();
        }
    }

    /** Réponse d'un site : code HTTP, adresse finale (après redirections) et en-têtes. */
    public static final class Reponse {
        public int code;
        public String adresse;
        public final Map<String, String> entetes = new LinkedHashMap<>();
    }

    /** GET d'une page web, mais on ne lit que les en-têtes (outil « Site web »). Redirections suivies. */
    public static Reponse entetes(String adresse) throws IOException {
        if (!adresse.startsWith("https://")) throw new IOException("HTTPS obligatoire");
        HttpURLConnection c = (HttpURLConnection) new URL(adresse).openConnection();
        c.setConnectTimeout(DELAI_MS);
        c.setReadTimeout(DELAI_MS);
        c.setRequestProperty("User-Agent", "network-toolbox/" + BuildConfig.VERSION_NAME);
        try {
            Reponse r = new Reponse();
            r.code = c.getResponseCode();
            r.adresse = c.getURL().toString();
            for (Map.Entry<String, List<String>> e : c.getHeaderFields().entrySet()) {
                if (e.getKey() != null) r.entetes.put(e.getKey(), TextUtils.join(", ", e.getValue()));
            }
            return r;
        } finally {
            c.disconnect();
        }
    }

    /** Télécharge sans garder les données, et renvoie le nombre d'octets reçus (test de débit). */
    public static long compterOctets(String adresse) throws IOException {
        if (!adresse.startsWith("https://")) throw new IOException("HTTPS obligatoire");
        HttpURLConnection c = (HttpURLConnection) new URL(adresse).openConnection();
        c.setConnectTimeout(DELAI_MS);
        c.setReadTimeout(DELAI_MS * 4);   // gros fichier : on laisse plus de temps
        try {
            if (c.getResponseCode() != HttpURLConnection.HTTP_OK) throw new ErreurServeur(c.getResponseCode());
            long total = 0;
            byte[] tampon = new byte[16 * 1024];
            try (InputStream in = c.getInputStream()) {
                int n;
                while ((n = in.read(tampon)) != -1) total += n;
            }
            return total;
        } finally {
            c.disconnect();
        }
    }
}
