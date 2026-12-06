package io.github.zeid_ibraheem.networktoolbox.tools.ip;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.zeid_ibraheem.networktoolbox.network.HttpsClient;

/** Asks RIPEstat who announces a public IPv4 address on the Internet. */
public final class OwnerLookup {

    static final String URL = "https://stat.ripe.net/data/prefix-overview/data.json?resource=";

    /** What RIPEstat says about an address. Any field can be empty. */
    public static final class Owner {
        public final boolean announced;
        /** Announced block, e.g. 193.48.0.0/14. */
        public final String block;
        /** Network number, e.g. "2200". */
        public final String asn;
        /** Who holds that network, e.g. "FR-RENATER - Renater". */
        public final String holder;
        /** The registry allocation the block belongs to. */
        public final String allocation;

        Owner(boolean announced, String block, String asn, String holder, String allocation) {
            this.announced = announced;
            this.block = block;
            this.asn = asn;
            this.holder = holder;
            this.allocation = allocation;
        }
    }

    public interface Callback {
        void onOwner(Owner owner);

        void onFailure(HttpsClient.Failure failure);
    }

    private OwnerLookup() {
    }

    /** {@code address} must be a valid dotted IPv4 address, checked by the caller. */
    public static void run(String address, Callback callback) {
        if (!Ipv4Network.isAddress(address)) throw new IllegalArgumentException("not an IPv4 address");
        HttpsClient.getJson(URL + address, new HttpsClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                Owner owner = read(json);
                if (owner == null) callback.onFailure(HttpsClient.Failure.BAD_ANSWER);
                else callback.onOwner(owner);
            }

            @Override
            public void onFailure(HttpsClient.Failure failure) {
                callback.onFailure(failure);
            }
        });
    }

    static Owner read(JSONObject json) {
        if (!"ok".equals(json.optString("status"))) return null;
        JSONObject data = json.optJSONObject("data");
        if (data == null) return null;

        String asn = "";
        String holder = "";
        JSONArray asns = data.optJSONArray("asns");
        if (asns != null && asns.length() > 0) {
            JSONObject first = asns.optJSONObject(0);
            if (first != null) {
                asn = clean(first.optString("asn", ""));
                holder = clean(first.optString("holder", ""));
            }
        }
        JSONObject block = data.optJSONObject("block");
        String allocation = block == null ? "" : clean(block.optString("desc", ""));
        return new Owner(data.optBoolean("announced", false), clean(data.optString("resource", "")),
                asn, holder, allocation);
    }

    /** Keeps answers short and printable before they reach the screen. */
    private static String clean(String text) {
        String t = text.replaceAll("[\\p{Cntrl}]", " ").trim();
        return t.length() > 120 ? t.substring(0, 120) : t;
    }
}
