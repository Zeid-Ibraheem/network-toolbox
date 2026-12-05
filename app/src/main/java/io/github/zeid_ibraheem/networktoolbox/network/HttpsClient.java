package io.github.zeid_ibraheem.networktoolbox.network;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

import io.github.zeid_ibraheem.networktoolbox.BuildConfig;

/**
 * The only place that talks to the network. HTTPS only, off the main thread,
 * answers delivered back on the main thread.
 */
public final class HttpsClient {

    /** What went wrong, so screens can show a plain message. */
    public enum Failure { NO_NETWORK, TIMEOUT, HTTP_ERROR, BAD_ANSWER }

    public interface Callback {
        void onSuccess(JSONObject json);

        void onFailure(Failure failure);
    }

    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_BYTES = 1024 * 1024;
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private HttpsClient() {
    }

    /** GET a JSON object. {@code url} must start with https://. */
    public static void getJson(String url, Callback callback) {
        if (!url.startsWith("https://")) throw new IllegalArgumentException("HTTPS only: " + url);
        EXECUTOR.execute(() -> {
            try {
                JSONObject json = new JSONObject(fetch(url));
                MAIN.post(() -> callback.onSuccess(json));
            } catch (Problem p) {
                MAIN.post(() -> callback.onFailure(p.failure));
            } catch (JSONException e) {
                MAIN.post(() -> callback.onFailure(Failure.BAD_ANSWER));
            }
        });
    }

    private static String fetch(String url) throws Problem {
        HttpsURLConnection connection = null;
        try {
            connection = (HttpsURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "network-toolbox/" + BuildConfig.VERSION_NAME);

            int code = connection.getResponseCode();
            if (code != HttpsURLConnection.HTTP_OK) throw new Problem(Failure.HTTP_ERROR);
            try (InputStream in = connection.getInputStream()) {
                return readLimited(in);
            }
        } catch (SocketTimeoutException e) {
            throw new Problem(Failure.TIMEOUT);
        } catch (UnknownHostException | ConnectException | NoRouteToHostException e) {
            throw new Problem(Failure.NO_NETWORK);
        } catch (IOException e) {
            throw new Problem(Failure.NO_NETWORK);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readLimited(InputStream in) throws IOException, Problem {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
            if (out.size() > MAX_BYTES) throw new Problem(Failure.BAD_ANSWER);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static final class Problem extends Exception {
        private static final long serialVersionUID = 1L;
        final Failure failure;

        Problem(Failure failure) {
            super(failure.name());
            this.failure = failure;
        }
    }
}
