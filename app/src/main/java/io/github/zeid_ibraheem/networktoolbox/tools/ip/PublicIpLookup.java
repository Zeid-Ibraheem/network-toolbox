package io.github.zeid_ibraheem.networktoolbox.tools.ip;

import org.json.JSONObject;

import io.github.zeid_ibraheem.networktoolbox.network.HttpsClient;

/** Asks RIPEstat which public address the phone is seen from. */
public final class PublicIpLookup {

    static final String URL = "https://stat.ripe.net/data/whats-my-ip/data.json";

    public interface Callback {
        /** The phone is seen from an IPv4 address. */
        void onIpv4(String address);

        /** The phone is seen from an IPv6 address, which the calculator does not handle yet. */
        void onIpv6(String address);

        void onFailure(HttpsClient.Failure failure);
    }

    private PublicIpLookup() {
    }

    public static void run(Callback callback) {
        HttpsClient.getJson(URL, new HttpsClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                String ip = readIp(json);
                if (ip == null) callback.onFailure(HttpsClient.Failure.BAD_ANSWER);
                else if (Ipv4Network.isAddress(ip)) callback.onIpv4(ip);
                else callback.onIpv6(ip);
            }

            @Override
            public void onFailure(HttpsClient.Failure failure) {
                callback.onFailure(failure);
            }
        });
    }

    /** {"status": "ok", "data": {"ip": "..."}} → the address, or null if the answer is not usable. */
    static String readIp(JSONObject json) {
        if (!"ok".equals(json.optString("status"))) return null;
        JSONObject data = json.optJSONObject("data");
        if (data == null) return null;
        String ip = data.optString("ip", "").trim();
        if (ip.isEmpty() || ip.length() > 45 || !ip.matches("[0-9A-Fa-f:.]+")) return null;
        return ip;
    }
}
