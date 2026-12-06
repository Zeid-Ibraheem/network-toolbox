package io.github.zeid_ibraheem.networktoolbox.ui.ip;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.network.HttpsClient;
import io.github.zeid_ibraheem.networktoolbox.storage.History;
import io.github.zeid_ibraheem.networktoolbox.storage.HistoryEntry;
import io.github.zeid_ibraheem.networktoolbox.tools.ip.Ipv4Network;
import io.github.zeid_ibraheem.networktoolbox.tools.ip.OwnerLookup;
import io.github.zeid_ibraheem.networktoolbox.tools.ip.PublicIpLookup;
import io.github.zeid_ibraheem.networktoolbox.ui.Messages;

/** IP calculator: results update as you type, subnet splitting, "My IP" and owner lookup through RIPEstat. */
public class IpActivity extends AppCompatActivity {

    private EditText input;
    private TextView message;
    private TextView results;
    private Button myIp;
    private Button owner;
    private Button save;
    private TextView ownerResults;
    private EditText splitCount;
    private EditText splitHosts;
    private TextView splitResults;

    /** The address being shown, or null when the input is empty or wrong. */
    private Ipv4Network current;
    private Map<String, String> currentRows = new LinkedHashMap<>();
    /** Owner rows, and the address they belong to (they are dropped as soon as the address changes). */
    private Map<String, String> ownerRows = new LinkedHashMap<>();
    private String ownerFor = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ip);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        input = findViewById(R.id.ip_input);
        message = findViewById(R.id.ip_message);
        results = findViewById(R.id.ip_results);
        myIp = findViewById(R.id.ip_my_ip);
        owner = findViewById(R.id.ip_owner);
        save = findViewById(R.id.ip_save);
        ownerResults = findViewById(R.id.ip_owner_results);
        splitCount = findViewById(R.id.ip_split_count);
        splitHosts = findViewById(R.id.ip_split_hosts);
        splitResults = findViewById(R.id.ip_split_results);

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                update();
            }
        });
        myIp.setOnClickListener(v -> lookUpMyIp());
        owner.setOnClickListener(v -> lookUpOwner());
        save.setOnClickListener(v -> saveCurrent());
        findViewById(R.id.ip_split_button).setOnClickListener(v -> split());

        update();
    }

    private void update() {
        String text = input.getText().toString();
        current = null;
        currentRows = new LinkedHashMap<>();
        results.setText("");
        save.setEnabled(false);
        owner.setEnabled(false);

        if (text.trim().isEmpty()) {
            showHelp(getString(R.string.ip_help));
            return;
        }
        try {
            current = Ipv4Network.parse(text);
        } catch (Ipv4Network.InvalidInputException e) {
            showError(getString(errorText(e.error)));
            return;
        }
        currentRows = rows(current);
        results.setText(table(currentRows));
        showHelp(getString(R.string.ip_help));
        save.setEnabled(true);
        owner.setEnabled(current.kind() == Ipv4Network.Kind.PUBLIC);
        if (!ownerFor.equals(Ipv4Network.format(current.address()))) clearOwner();
    }

    private void clearOwner() {
        ownerRows = new LinkedHashMap<>();
        ownerFor = "";
        ownerResults.setText("");
    }

    private void lookUpOwner() {
        if (current == null) return;
        String address = Ipv4Network.format(current.address());
        owner.setEnabled(false);
        OwnerLookup.run(address, new OwnerLookup.Callback() {
            @Override
            public void onOwner(OwnerLookup.Owner found) {
                if (isDestroyed()) return;
                // The user may have typed another address in the meantime.
                if (current == null || !address.equals(Ipv4Network.format(current.address()))) return;
                owner.setEnabled(true);
                Map<String, String> rows = new LinkedHashMap<>();
                if (!found.announced) rows.put(getString(R.string.owner), getString(R.string.owner_not_announced));
                putIfAny(rows, R.string.label_block, found.block);
                putIfAny(rows, R.string.label_asn, found.asn.isEmpty() ? "" : "AS" + found.asn);
                putIfAny(rows, R.string.label_holder, found.holder);
                putIfAny(rows, R.string.label_allocation, found.allocation);
                ownerRows = rows;
                ownerFor = address;
                ownerResults.setTextColor(ContextCompat.getColor(IpActivity.this, R.color.text_primary));
                ownerResults.setText(table(rows));
            }

            @Override
            public void onFailure(HttpsClient.Failure failure) {
                if (isDestroyed()) return;
                owner.setEnabled(current != null && current.kind() == Ipv4Network.Kind.PUBLIC);
                ownerResults.setTextColor(ContextCompat.getColor(IpActivity.this, R.color.problem));
                ownerResults.setText(getString(Messages.of(failure)));
            }
        });
    }

    private void putIfAny(Map<String, String> rows, int label, String value) {
        if (value != null && !value.isEmpty()) rows.put(getString(label), value);
    }

    private Map<String, String> rows(Ipv4Network n) {
        Map<String, String> rows = new LinkedHashMap<>();
        rows.put(getString(R.string.label_address), n.toString());
        rows.put(getString(R.string.label_network), n.networkOnly().toString());
        rows.put(getString(R.string.label_broadcast), Ipv4Network.format(n.broadcast()));
        rows.put(getString(R.string.label_first), Ipv4Network.format(n.firstHost()));
        rows.put(getString(R.string.label_last), Ipv4Network.format(n.lastHost()));
        rows.put(getString(R.string.label_hosts), count(n.hostCount()));
        rows.put(getString(R.string.label_mask), Ipv4Network.format(n.mask()));
        rows.put(getString(R.string.label_wildcard), Ipv4Network.format(n.wildcard()));
        rows.put(getString(R.string.label_kind), getString(kindText(n.kind())));
        return rows;
    }

    /** Label and value on one line, values lined up. */
    private static String table(Map<String, String> rows) {
        int width = 0;
        for (String label : rows.keySet()) width = Math.max(width, label.length());
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> row : rows.entrySet()) {
            StringBuilder label = new StringBuilder(row.getKey());
            while (label.length() < width) label.append(' ');
            text.append(label).append("  ").append(row.getValue()).append('\n');
        }
        return text.toString().trim();
    }

    private void lookUpMyIp() {
        myIp.setEnabled(false);
        PublicIpLookup.run(new PublicIpLookup.Callback() {
            @Override
            public void onIpv4(String address) {
                if (isDestroyed()) return;
                myIp.setEnabled(true);
                input.setText(address);
                input.setSelection(input.length());
            }

            @Override
            public void onIpv6(String address) {
                if (isDestroyed()) return;
                myIp.setEnabled(true);
                showHelp(getString(R.string.ipv6_not_supported, address));
            }

            @Override
            public void onFailure(HttpsClient.Failure failure) {
                if (isDestroyed()) return;
                myIp.setEnabled(true);
                showError(getString(Messages.of(failure)));
            }
        });
    }

    private void saveCurrent() {
        if (current == null) return;
        String summary = getString(R.string.ip_summary, current.networkOnly().toString(), count(current.hostCount()));
        Map<String, String> saved = new LinkedHashMap<>(currentRows);
        if (ownerFor.equals(Ipv4Network.format(current.address()))) saved.putAll(ownerRows);
        new History(this).add(HistoryEntry.create(HistoryEntry.TOOL_IP,
                input.getText().toString().trim(), summary, saved));
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
    }

    private void split() {
        splitResults.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        if (current == null) {
            splitError(getString(R.string.ip_help));
            return;
        }
        int count = readInt(splitCount);
        long hosts = readLong(splitHosts);
        try {
            List<Ipv4Network> subnets = current.split(count, hosts);
            Ipv4Network first = subnets.get(0);
            StringBuilder text = new StringBuilder(getString(R.string.split_header,
                    subnets.size(), first.prefix(), count(first.hostCount())));
            text.append('\n');
            for (Ipv4Network subnet : subnets) {
                text.append('\n').append(subnet.networkOnly())
                        .append("  ").append(Ipv4Network.format(subnet.firstHost()))
                        .append(" – ").append(Ipv4Network.format(subnet.lastHost()));
            }
            splitResults.setText(text.toString());
        } catch (Ipv4Network.SplitException e) {
            switch (e.error) {
                case BAD_COUNT:
                    splitError(getString(R.string.split_bad_count, Ipv4Network.MAX_SPLIT));
                    break;
                case BAD_HOSTS:
                    splitError(getString(R.string.split_bad_hosts));
                    break;
                case NOT_ENOUGH_SPACE:
                default:
                    splitError(getString(R.string.split_no_space));
                    break;
            }
        }
    }

    private void splitError(String text) {
        splitResults.setTextColor(ContextCompat.getColor(this, R.color.problem));
        splitResults.setText(text);
    }

    private void showHelp(String text) {
        message.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        message.setText(text);
    }

    private void showError(String text) {
        message.setTextColor(ContextCompat.getColor(this, R.color.problem));
        message.setText(text);
    }

    private static int readInt(EditText field) {
        long value = readLong(field);
        return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
    }

    /** The number typed in a field, or 0 if empty or not a number. */
    private static long readLong(EditText field) {
        try {
            return Long.parseLong(field.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String count(long value) {
        return NumberFormat.getIntegerInstance().format(value);
    }

    private static int errorText(Ipv4Network.InputError error) {
        switch (error) {
            case BAD_PREFIX:
                return R.string.err_bad_prefix;
            case BAD_MASK:
                return R.string.err_bad_mask;
            case EMPTY:
            case BAD_ADDRESS:
            default:
                return R.string.err_bad_address;
        }
    }

    private static int kindText(Ipv4Network.Kind kind) {
        switch (kind) {
            case PRIVATE:
                return R.string.kind_private;
            case LOOPBACK:
                return R.string.kind_loopback;
            case LINK_LOCAL:
                return R.string.kind_link_local;
            case SHARED:
                return R.string.kind_shared;
            case MULTICAST:
                return R.string.kind_multicast;
            case RESERVED:
                return R.string.kind_reserved;
            case THIS_NETWORK:
                return R.string.kind_this_network;
            case PUBLIC:
            default:
                return R.string.kind_public;
        }
    }
}
