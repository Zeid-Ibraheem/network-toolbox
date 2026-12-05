package io.github.zeid_ibraheem.networktoolbox.ui;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.network.HttpsClient;

/** Network failures → a plain sentence. */
public final class Messages {

    private Messages() {
    }

    public static int of(HttpsClient.Failure failure) {
        switch (failure) {
            case TIMEOUT:
                return R.string.fail_timeout;
            case HTTP_ERROR:
                return R.string.fail_http;
            case BAD_ANSWER:
                return R.string.fail_bad_answer;
            case NO_NETWORK:
            default:
                return R.string.fail_no_network;
        }
    }
}
