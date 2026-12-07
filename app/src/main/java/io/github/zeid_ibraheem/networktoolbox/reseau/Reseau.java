package io.github.zeid_ibraheem.networktoolbox.reseau;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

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
}
